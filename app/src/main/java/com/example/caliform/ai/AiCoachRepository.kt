package com.example.caliform.ai

import com.example.caliform.data.CaliformAiBrain
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio isolado da IA Coach:
 * - Valida estritamente pedidos fora do âmbito (relatorios admin, outros alunos, internet/URLs)
 *   atraves de UserCoachContextBuilder e UserCoachAiService antes de qualquer resposta.
 * - Usa via rapida local (< 50ms) para pedidos diretos de treino, nivel ou aparelho do parque,
 *   e Gemini isolado (temperature = 0.0f, zero grounding externo) para dialogo tecnico.
 */
object AiCoachRepository {

    private const val MAX_HISTORY_TURNS = 4

    private val COMPLEX_REASONING_MARKERS = listOf(
        "porquê", "porque", "por que", "como funciona", "explica", "explicar", "técnica",
        "tecnica", "biomec", "diferença", "diferenca", "plano semanal", "semana",
        "why", "how does", "explain", "technique", "difference", "weekly plan",
        "pourquoi", "comment", "explique", "différence",
        "por qué", "explica", "diferencia",
        "чому", "як працює", "поясни", "різниця",
        "почему", "как работает", "объясни", "разница"
    )

    private val INJURY_KEYWORDS = listOf(
        "les", "injur", "blessur", "dor", "dores", "pain", "douleur", "dolor",
        "rehab", "reabilit", "recup", "mago", "machuc", "ombro", "joelho",
        "punho", "lombar", "травм", "біль", "болить", "плеч", "колін",
        "боль", "болит", "колен", "спин", "поясниц"
    )

    private val DIRECT_FAST_PATH_MARKERS = listOf(
        "15", "30", "45", "60", "90", "120", "5 min", "10 min", "1h", "2h",
        "1.75", "2.25", "1m", "barra", "bar", "barre", "paralel", "parallel",
        "banco", "bench", "banc", "solo", "floor", "sol", "suelo",
        "iniciante", "interméd", "intermed", "avançad", "avancad",
        "beginner", "intermediate", "advanced", "débutant", "principiante",
        "початк", "середн", "просунут", "начинающ", "средн", "продвинут",
        "турнік", "перекладин", "брус", "лавк", "земл", "турник", "брусь", "скам",
        "muscle", "l-sit", "lsit", "dragon", "ontem", "yesterday", "hier", "ayer", "вчора", "вчера",
        "cansad", "tired", "fatigu", "recomeç", "restart", "volta", "peito", "braços", "chest", "arms"
    )

    fun shouldUseLocalFastPath(
        userMessage: String,
        currentUser: UserProfile,
        chatHistory: List<ChatMessage>
    ): Boolean {
        val trimmed = userMessage.trim()
        if (trimmed.isEmpty()) return true
        val lower = trimmed.lowercase()

        if (UserCoachContextBuilder.isOutOfScopeOrAdminQuery(trimmed)) return false
        if (currentUser.limitacaoFisica.isNotBlank()) return false
        if (INJURY_KEYWORDS.any { lower.contains(it) }) return false

        if (trimmed.length > 140) return false
        if (COMPLEX_REASONING_MARKERS.any { lower.contains(it) }) return false
        if (trimmed.endsWith("?") && chatHistory.size >= 2 &&
            CaliformAiBrain.detectRequestedDifficulty(lower) == null &&
            DIRECT_FAST_PATH_MARKERS.none { lower.contains(it) }
        ) {
            return false
        }

        return DIRECT_FAST_PATH_MARKERS.any { lower.contains(it) } ||
            CaliformAiBrain.detectRequestedDifficulty(lower) != null
    }

    fun streamCoachResponse(
        userMessage: String,
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage> = emptyList(),
        language: AppLanguage = AppLanguage.PT
    ): Flow<ChatMessage> {
        return UserCoachAiService.streamCoachResponse(
            userMessage = userMessage,
            currentUser = currentUser,
            historyList = historyList,
            chatHistory = chatHistory.takeLast(MAX_HISTORY_TURNS),
            language = language,
            allowCloudModel = true
        )
    }
}
