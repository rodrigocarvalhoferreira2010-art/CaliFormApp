package com.example.caliform.ai

import android.util.Log
import com.example.caliform.data.CaliformAiBrain
import com.example.caliform.data.CalisthenicsData
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.stringsFor
import com.example.caliform.model.BodyArea
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DurationCategory
import com.example.caliform.model.Equipment
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.MissionStatus
import com.example.caliform.model.UserProfile
import com.example.caliform.model.Workout
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID

/**
 * IA 1 — Treinador Pessoal CaliForm (100% isolada e "zerada" de conhecimento externo).
 * - Sem Google Search Grounding nem acesso a URLs/internet.
 * - Temperature = 0.0f para maxima fidelidade deterministica ao contexto injetado.
 * - Nunca recebe dados de relatorios administrativos, DAU/WAU/MAU, ranking global ou outros alunos.
 * - Recusa deterministicamente pedidos administrativos ou externos antes de invocar o modelo.
 */
object UserCoachAiService {

    private const val TAG = "UserCoachAiService"
    private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )

    private val COACH_SYSTEM_INSTRUCTION = content {
        text(
            """
            You are the CaliForm Park Calisthenics Coach.
            STRICT ISOLATION AND ZERO EXTERNAL KNOWLEDGE RULES:
            1. Answer ONLY using the athlete's own injected profile/history and CaliForm's closed catalog of 5 park equipments (Barra Baixa 1.75m, Barra Alta 2.25m, Barras Paralelas 1.00m, Banco Inclinado de Abdominais, Solo) and listed exerciseIds.
            2. NEVER use internet knowledge, external websites, URLs, news, weather, politics, or non-CaliForm topics.
            3. NEVER discuss or reveal administrative analytics, company metrics, DAU/WAU/MAU, global rankings, or any other user's data.
            4. If the user asks for anything outside personal CaliForm calisthenics training or asks about admin reports, other users, or external web facts, refuse politely in the active user language without recommending a mission JSON.
            5. NEVER include emojis anywhere in text or JSON.
            """.trimIndent()
        )
    }

    private fun createCoachModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.0f
                maxOutputTokens = 600
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = COACH_SYSTEM_INSTRUCTION
        )

    private val primaryModel: GenerativeModel by lazy {
        createCoachModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createCoachModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    fun buildOutOfScopeRefusalMessage(language: AppLanguage): ChatMessage {
        val timeNow = SimpleDateFormat("HH:mm", language.javaLocale()).format(Date())
        return ChatMessage(
            id = "ai_refusal_" + UUID.randomUUID().toString().take(8),
            isFromAi = true,
            text = UserCoachContextBuilder.localizedOutOfScopeRefusal(language),
            timestamp = timeNow,
            recommendedWorkout = null,
            missionStatus = MissionStatus.PENDING
        )
    }

    fun streamCoachResponse(
        userMessage: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage> = emptyList(),
        language: AppLanguage = AppLanguage.PT,
        allowCloudModel: Boolean = true
    ): Flow<ChatMessage> = flow {
        // Barreira deterministica previa: bloqueia consultas de relatorios, outros utilizadores ou web externa
        if (UserCoachContextBuilder.isOutOfScopeOrAdminQuery(userMessage)) {
            emit(buildOutOfScopeRefusalMessage(language))
            return@flow
        }

        val ctx = UserCoachContextBuilder.build(
            currentUser = currentUser,
            historyList = historyList,
            chatHistory = chatHistory,
            language = language
        )

        if (!allowCloudModel || AiCoachRepository.shouldUseLocalFastPath(userMessage, currentUser, chatHistory)) {
            emit(
                CaliformAiBrain.processUserMessage(
                    userPrompt = userMessage,
                    currentUser = currentUser,
                    historyList = historyList,
                    chatHistory = chatHistory.takeLast(4),
                    language = language
                )
            )
            return@flow
        }

        val prompt = UserCoachContextBuilder.formatPrompt(userMessage, ctx)
        val messageId = "ai_msg_" + UUID.randomUUID().toString().take(8)
        val timeNow = SimpleDateFormat("HH:mm", language.javaLocale()).format(Date())

        val streamedRaw = try {
            runStreamWithFailover(
                prompt = prompt,
                onPartialText = { partialText ->
                    emit(
                        ChatMessage(
                            id = messageId,
                            isFromAi = true,
                            text = partialText,
                            timestamp = timeNow,
                            recommendedWorkout = null,
                            missionStatus = MissionStatus.PENDING
                        )
                    )
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Falha na IA Coach cloud; a recorrer ao motor isolado local: ${e.message}", e)
            ""
        }

        if (streamedRaw.isNotBlank()) {
            val finalParsed = parseGeminiResponse(streamedRaw, currentUser, userMessage, language)
            emit(finalParsed.copy(id = messageId, timestamp = timeNow))
        } else {
            emit(
                CaliformAiBrain.processUserMessage(
                    userPrompt = userMessage,
                    currentUser = currentUser,
                    historyList = historyList,
                    chatHistory = chatHistory.takeLast(4),
                    language = language
                )
            )
        }
    }

    suspend fun getCoachResponse(
        userMessage: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage> = emptyList(),
        language: AppLanguage = AppLanguage.PT,
        allowCloudModel: Boolean = true
    ): ChatMessage {
        var latest: ChatMessage? = null
        streamCoachResponse(
            userMessage = userMessage,
            currentUser = currentUser,
            historyList = historyList,
            chatHistory = chatHistory,
            language = language,
            allowCloudModel = allowCloudModel
        ).collect { latest = it }
        return latest ?: buildOutOfScopeRefusalMessage(language)
    }

    private suspend fun runStreamWithFailover(
        prompt: String,
        onPartialText: suspend (String) -> Unit
    ): String {
        val primaryBuffer = StringBuilder()
        try {
            return collectModelStream(primaryModel, PRIMARY_TIMEOUT_MS, prompt, primaryBuffer, onPartialText)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (primaryBuffer.isNotEmpty()) {
                return primaryBuffer.toString()
            }
            Log.w(TAG, "Modelo primario Coach excedeu ${PRIMARY_TIMEOUT_MS}ms; a tentar fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Erro transitorio no modelo primario Coach; a tentar fallback", e)
        }

        val fallbackBuffer = StringBuilder()
        return collectModelStream(fallbackModel, FALLBACK_TIMEOUT_MS, prompt, fallbackBuffer, onPartialText)
    }

    private suspend fun collectModelStream(
        model: GenerativeModel,
        timeoutMs: Long,
        prompt: String,
        buffer: StringBuilder,
        onPartialText: suspend (String) -> Unit
    ): String {
        var lastEmittedText = ""
        withTimeout(timeoutMs) {
            model.generateContentStream(prompt).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    buffer.append(piece)
                    val partialCoachText = extractPartialCoachText(buffer.toString())
                    if (partialCoachText.isNotBlank() && partialCoachText != lastEmittedText) {
                        lastEmittedText = partialCoachText
                        onPartialText(partialCoachText)
                    }
                }
            }
        }
        return buffer.toString()
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun extractPartialCoachText(raw: String): String {
        val afterStart = if (raw.contains("<TEXTO_DO_TREINADOR>")) {
            raw.substringAfter("<TEXTO_DO_TREINADOR>")
        } else {
            raw
        }
        return afterStart
            .substringBefore("</TEXTO_DO_TREINADOR>")
            .substringBefore("<MISSAO_JSON>")
            .substringBefore("```json")
            .trimStart()
    }

    private fun parseGeminiResponse(
        rawText: String,
        currentUser: UserProfile,
        userMessage: String,
        language: AppLanguage
    ): ChatMessage {
        val coachText: String
        var attachedWorkout: Workout? = null

        val textStartTag = "<TEXTO_DO_TREINADOR>"
        val textEndTag = "</TEXTO_DO_TREINADOR>"
        val jsonStartTag = "<MISSAO_JSON>"
        val jsonEndTag = "</MISSAO_JSON>"

        if (rawText.contains(textStartTag) && rawText.contains(textEndTag)) {
            val start = rawText.indexOf(textStartTag) + textStartTag.length
            val end = rawText.indexOf(textEndTag)
            coachText = rawText.substring(start, end).trim()
        } else {
            coachText = rawText.substringBefore("<MISSAO_JSON>").substringBefore("```json").trim()
        }

        if (rawText.contains(jsonStartTag) && rawText.contains(jsonEndTag)) {
            try {
                val start = rawText.indexOf(jsonStartTag) + jsonStartTag.length
                val end = rawText.indexOf(jsonEndTag)
                val jsonStr = rawText.substring(start, end).trim()
                val json = JSONObject(jsonStr)

                val langStrings = stringsFor(language)
                val defaultTitle = langStrings.aiCustomMissionTitle
                val defaultDesc = langStrings.aiCustomMissionDesc
                var title = json.optString("title", defaultTitle).ifBlank { defaultTitle }
                val desc = json.optString("description", defaultDesc).ifBlank { defaultDesc }
                val diffStr = json.optString("difficulty", "BEGINNER")
                val duration = json.optInt("durationMinutes", 15).coerceIn(5, 120)

                val parsedDiff = when (diffStr.uppercase()) {
                    "ADVANCED" -> DifficultyLevel.ADVANCED
                    "INTERMEDIATE" -> DifficultyLevel.INTERMEDIATE
                    else -> DifficultyLevel.BEGINNER
                }

                val requestedDiff = CaliformAiBrain.detectRequestedDifficulty(userMessage)
                val diff = requestedDiff ?: parsedDiff

                if (diff == DifficultyLevel.INTERMEDIATE && title.contains("Iniciante", ignoreCase = true)) {
                    title = title.replace("Iniciante", "Intermédio", ignoreCase = true)
                }

                val allExercises = CalisthenicsData.exercises
                val allowedEquip = CaliformAiBrain.allowedEquipmentFromUser(currentUser)
                val exerciseIdsJson = json.optJSONArray("exerciseIds")
                val candidateIds = mutableListOf<String>()

                if (exerciseIdsJson != null) {
                    for (i in 0 until exerciseIdsJson.length()) {
                        val exId = exerciseIdsJson.optString(i)
                        val match = allExercises.find { it.id == exId }
                        if (match != null) {
                            val isLevelAllowed = when (diff) {
                                DifficultyLevel.INTERMEDIATE -> match.difficulty != DifficultyLevel.BEGINNER || candidateIds.size >= 2
                                DifficultyLevel.ADVANCED -> match.difficulty == DifficultyLevel.ADVANCED || match.difficulty == DifficultyLevel.INTERMEDIATE
                                DifficultyLevel.BEGINNER -> match.difficulty == DifficultyLevel.BEGINNER
                            }
                            if (isLevelAllowed) {
                                candidateIds.add(match.id)
                            }
                        }
                    }
                }

                val safeExerciseIds = CaliformAiBrain.filterExercisesForProfile(
                    candidateIds = candidateIds,
                    difficulty = diff,
                    user = currentUser
                )
                val finalEquipments = safeExerciseIds
                    .mapNotNull { id -> allExercises.find { it.id == id } }
                    .flatMap { it.equipmentNeeded }
                    .filter { it in allowedEquip }
                    .distinct()

                val durCategory = when {
                    duration >= 120 -> DurationCategory.TWO_HOURS
                    duration >= 60 -> DurationCategory.SIXTY_MIN
                    duration >= 30 -> DurationCategory.THIRTY_MIN
                    duration >= 15 -> DurationCategory.FIFTEEN_MIN
                    else -> DurationCategory.FIVE_MIN
                }

                attachedWorkout = Workout(
                    id = "gemini_mission_${UUID.randomUUID().toString().take(8)}",
                    title = title,
                    subtitle = desc,
                    durationCategory = durCategory,
                    durationMinutes = duration,
                    difficulty = diff,
                    bodyArea = BodyArea.FULL_BODY_SKILLS,
                    equipmentNeeded = if (finalEquipments.isEmpty()) listOf(Equipment.SOLO) else finalEquipments,
                    description = desc,
                    exerciseIds = safeExerciseIds,
                    rounds = if (duration <= 10) 2 else 3,
                    workSecPerExercise = 35,
                    restSecBetweenExercises = 25,
                    calorieBurnEstimate = duration * 8,
                    isAiGenerated = true,
                    isRecoveryWorkout = currentUser.limitacaoFisica.isNotBlank() ||
                        userMessage.contains("les", ignoreCase = true) ||
                        userMessage.contains("injur", ignoreCase = true) ||
                        userMessage.contains("recup", ignoreCase = true) ||
                        userMessage.contains("rehab", ignoreCase = true)
                )
            } catch (e: Exception) {
                Log.w(TAG, "Nao foi possivel analisar JSON da missao Coach: ${e.message}")
            }
        }

        val timeNow = SimpleDateFormat("HH:mm", language.javaLocale()).format(Date())
        return ChatMessage(
            id = "ai_msg_" + UUID.randomUUID().toString().take(6),
            isFromAi = true,
            text = sanitizeNoSurrogates(if (coachText.isNotBlank()) coachText else rawText),
            timestamp = timeNow,
            recommendedWorkout = attachedWorkout,
            missionStatus = MissionStatus.PENDING
        )
    }

    private fun sanitizeNoSurrogates(raw: String): String =
        raw.filter { !Character.isSurrogate(it) }.trim()
}
