package com.example.caliform.ai

import android.util.Log
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.DayPeriod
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
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * IA 2 — Analista de Relatorios Administrativos CaliForm (100% isolada e exclusiva para Administradores).
 * - Requer verificacao estrita isAdmin == true (caso contrario lanca SecurityException("ADMIN_REQUIRED")).
 * - Zero conhecimento externo: temperature = 0.0f, sem Google Search Grounding, sem URLs.
 * - Proibido sugerir treinos, planos de exercicios ou acoes de Coach ("Propor Treino", "Sugerir Treino", "Aceitar Missao").
 * - Opera apenas sobre alunos (ADM e Professor excluidos) e reporta horas exatas (HH:mm).
 */
object AdminReportsAiService {

    private const val TAG = "AdminReportsAiService"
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

    private val EXTERNAL_WEB_OR_NON_REPORT_REGEX = Regex(
        pattern = "(https?://|www\\.|\\bwikipedia\\b|\\byoutube\\b|\\bgoogle search\\b|\\bweather\\b|\\bprevisão do tempo\\b|\\bmétéo\\b|\\bbitcoin\\b|\\bcripto\\b|\\bstock market\\b|\\bpolítica\\b|\\bfutebol\\b|\\bsoccer\\b|\\breceita de\\b)",
        option = RegexOption.IGNORE_CASE
    )

    private val FORBIDDEN_COACH_OUTPUT_REGEX = Regex(
        pattern = "(propor\\s+treino|sugerir\\s+treino|aceitar\\s+miss[aã]o|gerar\\s+treino|sugest[aã]o\\s+de\\s+treino|\\[WORKOUT_PROPOSAL\\]|\\[MISSION_CARD\\])",
        option = RegexOption.IGNORE_CASE
    )

    private val REPORTS_SYSTEM_INSTRUCTION = content {
        text(
            """
            You are the CaliForm Administrative Reports Analyst.
            STRICT ISOLATION, ROLE SEGREGATION AND DATA PRECISION RULES:
            1. Answer EXCLUSIVELY using the exact numbers, student-only analytics tables, and exact timestamps (dd/MM/yyyy HH:mm) provided in STRUCTURED_ANALYTICS_SUMMARY.
            2. Remember: ONLY students (Aluno) are counted; ADM and Professor accounts are strictly excluded from all counts and reports.
            3. NEVER act as a Workout Coach. NEVER generate or propose workouts, exercises, training plans, "Propor Treino", "Sugerir Treino", "Aceitar Missão", or "Gerar Treino".
            4. NEVER access internet search, URLs, external benchmarks, industry guesses, or invented numbers.
            5. Present responses with exact numbers, exact entry hours (HH:mm), period codes (M/T/FT/N), level distribution (I/M/A), and clean plain-text tables.
            6. NEVER use emojis anywhere in your response.
            """.trimIndent()
        )
    }

    private fun createReportsModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.0f
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = REPORTS_SYSTEM_INSTRUCTION
        )

    private val primaryModel: GenerativeModel by lazy {
        createReportsModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createReportsModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    fun isExternalOrNonReportQuery(question: String): Boolean {
        val clean = question.trim()
        if (clean.isEmpty()) return false
        return EXTERNAL_WEB_OR_NON_REPORT_REGEX.containsMatchIn(clean)
    }

    fun sanitizeReportOutput(raw: String): String {
        val noSurrogates = sanitizeNoSurrogates(raw)
        if (noSurrogates.isBlank()) return ""
        return noSurrogates
            .lines()
            .filterNot { line -> FORBIDDEN_COACH_OUTPUT_REGEX.containsMatchIn(line) }
            .joinToString("\n")
            .trim()
    }

    suspend fun askReportQuestion(
        isAdmin: Boolean,
        question: String,
        snapshot: AdminReportsSnapshot,
        language: AppLanguage,
        allowCloudModel: Boolean = true
    ): AdminReportMessage {
        if (!isAdmin) {
            throw SecurityException("ADMIN_REQUIRED")
        }

        val timeNow = SimpleDateFormat("HH:mm", language.javaLocale()).format(Date())
        val msgId = "adm_ai_" + UUID.randomUUID().toString().take(8)

        if (isExternalOrNonReportQuery(question)) {
            return AdminReportMessage(
                id = msgId,
                isFromAi = true,
                text = localizedExternalRefusal(language),
                timestamp = timeNow
            )
        }

        if (!allowCloudModel) {
            return AdminReportMessage(
                id = msgId,
                isFromAi = true,
                text = buildDeterministicReportResponse(question, snapshot, language),
                timestamp = timeNow
            )
        }

        val structuredBlock = AdminReportsContextBuilder.formatStructuredReportBlock(snapshot, language)
        val prompt = """
            $structuredBlock

            ADMIN_QUESTION: "$question"
            INSTRUCTION: Answer strictly in ${language.nativeName} (${language.code}) using exact student-only numbers, exact entry hours (HH:mm), and clean plain-text tables from STRUCTURED_ANALYTICS_SUMMARY. Do NOT suggest workouts or include "Propor Treino". Zero emojis.
        """.trimIndent()

        val cloudText = try {
            runWithFailover { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        buffer.append(piece)
                    }
                }
                buffer.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Falha na IA Administrativa cloud; a gerar tabela deterministica exata: ${e.message}", e)
            ""
        }

        val cleanText = sanitizeReportOutput(cloudText)
            .ifBlank { buildDeterministicReportResponse(question, snapshot, language) }

        return AdminReportMessage(
            id = msgId,
            isFromAi = true,
            text = cleanText,
            timestamp = timeNow
        )
    }

    private suspend fun <T> runWithFailover(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Modelo primario Relatorios excedeu ${PRIMARY_TIMEOUT_MS}ms; a tentar fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Erro transitorio no modelo primario Relatorios; a tentar fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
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

    fun buildDeterministicReportResponse(
        question: String,
        snapshot: AdminReportsSnapshot,
        language: AppLanguage
    ): String {
        val q = question.lowercase()
        val langCode = language.code.substringBefore('-').lowercase()
        fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v)

        val asksPeriod = q.contains("manh") || q.contains("tard") || q.contains("noit") || q.contains("fim") ||
            q.contains("pico") || q.contains("peak") || q.contains("period") ||
            q.contains("morning") || q.contains("afternoon") || q.contains("night")
        val asksHours = q.contains("hora") || q.contains("hour") || q.contains("hh:mm") ||
            q.contains("entrada") || q.contains("entry") || q.contains("entries") ||
            q.contains("exat") || q.contains("exact") || q.contains("quando") || q.contains("when")
        val asksLevels = q.contains("nive") || q.contains("níve") || q.contains("level") ||
            q.contains("inici") || q.contains("interm") || q.contains("avan")
        val asksProfiles = q.contains("ativ") || q.contains("active") || q.contains("perfil") ||
            q.contains("profile") || q.contains("inativ") || q.contains("least") || q.contains("top")
        val asksTimeSplit = q.contains("abert") || q.contains("open") || q.contains("treino") ||
            q.contains("workout") || q.contains("min") || q.contains("dura")

        val showAll = !asksPeriod && !asksHours && !asksLevels && !asksProfiles && !asksTimeSplit
        val sb = StringBuilder()

        when (langCode) {
            "en" -> {
                sb.appendLine("CALIFORM ADMIN REPORT (STUDENTS ONLY)")
                sb.appendLine("Metric | Value")
                sb.appendLine("Registered Students | ${snapshot.totalStudentsCount} (excluded ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Active Students (7d) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Entries Today / Week / Month / Year | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Avg Daily / Weekly / Yearly Entries | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
            "es" -> {
                sb.appendLine("INFORME ADMIN CALIFORM (SOLO ALUMNOS)")
                sb.appendLine("Métrica | Valor")
                sb.appendLine("Alumnos Registrados | ${snapshot.totalStudentsCount} (excluidos ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Alumnos Activos (7 días) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Entradas Hoy / Semana / Mes / Año | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Media Diaria / Semanal / Anual | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
            "fr" -> {
                sb.appendLine("RAPPORT ADMIN CALIFORM (ÉLÈVES UNIQUEMENT)")
                sb.appendLine("Indicateur | Valeur")
                sb.appendLine("Élèves Inscrits | ${snapshot.totalStudentsCount} (exclus ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Élèves Actifs (7 jours) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Entrées Jour / Semaine / Mois / An | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Moyenne Jour / Semaine / An | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
            "uk", "ua" -> {
                sb.appendLine("ЗВІТ АДМІНІСТРАТОРА CALIFORM (ЛИШЕ УЧНІ)")
                sb.appendLine("Показник | Значення")
                sb.appendLine("Зареєстровані учні | ${snapshot.totalStudentsCount} (виключено ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Активні учні (7 днів) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Входи Сьогодні / Тиждень / Місяць / Рік | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Середня за День / Тиждень / Рік | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
            "ru" -> {
                sb.appendLine("ОТЧЕТ АДМИНИСТРАТОРА CALIFORM (ТОЛЬКО УЧЕНИКИ)")
                sb.appendLine("Показатель | Значение")
                sb.appendLine("Зарегистрировано учеников | ${snapshot.totalStudentsCount} (исключено ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Активные ученики (7 дней) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Входы Сегодня / Неделя / Месяц / Год | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Среднее за День / Неделю / Год | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
            else -> {
                sb.appendLine("RELATÓRIO ADMIN CALIFORM (APENAS ALUNOS)")
                sb.appendLine("Indicador | Valor")
                sb.appendLine("Alunos Registados | ${snapshot.totalStudentsCount} (excluídos ADM/Prof: ${snapshot.excludedNonStudentUsersCount})")
                sb.appendLine("Alunos Ativos (7 dias) | ${snapshot.activeUsersLast7Days}")
                sb.appendLine("Entradas Hoje / Semana / Mês / Ano | ${snapshot.todayEntries} / ${snapshot.weekEntries} / ${snapshot.monthEntries} / ${snapshot.yearEntries}")
                sb.appendLine("Média Diária / Semanal / Anual | ${fmt2(snapshot.avgDailyEntries)} / ${fmt2(snapshot.avgWeeklyEntries)} / ${fmt2(snapshot.avgYearlyEntries)}")
            }
        }

        if (asksTimeSplit || showAll) {
            sb.appendLine("Tempo App Aberta (total / média sessão) | ${snapshot.totalAppOpenMinutes} min / ${fmt2(snapshot.avgAppOpenMinutesPerSession)} min")
            sb.appendLine("Tempo de Treino (total / média sessão) | ${snapshot.totalWorkoutMinutes} min / ${fmt2(snapshot.avgWorkoutMinutesPerSession)} min")
        }

        if (asksLevels || showAll) {
            sb.appendLine("NÍVEIS DE ALUNOS (I / M / A):")
            snapshot.levelDistribution.forEach { b ->
                sb.appendLine("  ${b.levelCode} (${b.difficulty.displayName}) | ${b.count} (${fmt2(b.percentage.toDouble())}%)")
            }
        }

        if (asksPeriod || showAll) {
            val peakLabel = snapshot.peakPeriodOfDay?.let { periodName(it, language) } ?: "N/A"
            sb.appendLine("Pico Período / Dia / Mês | $peakLabel / ${snapshot.peakDayKey.ifBlank { "N/A" }} (${snapshot.peakDayEntries}) / ${snapshot.peakMonthKey.ifBlank { "N/A" }} (${snapshot.peakMonthEntries})")
            snapshot.periodBreakdown.forEach { b ->
                sb.appendLine("  ${periodName(b.period, language)} | entradas=${b.entries} | app=${b.appOpenMinutes}m | treino=${b.workoutMinutes}m")
            }
        }

        if (asksHours || showAll) {
            val activeHours = snapshot.hourlyDistribution.filter { it.entries > 0 }
            if (activeHours.isNotEmpty()) {
                sb.appendLine("HORAS DE ATIVIDADE (00h-23h):")
                activeHours.forEach { h ->
                    sb.appendLine("  ${h.hourLabel} | entradas=${h.entries} | app=${h.appOpenMinutes}m | treino=${h.workoutMinutes}m")
                }
            }
            if (snapshot.recentStudentEntries.isNotEmpty()) {
                sb.appendLine("REGISTOS COM HORA EXATA (dd/MM/yyyy HH:mm):")
                snapshot.recentStudentEntries.take(8).forEach { entry ->
                    sb.appendLine("  ${entry.exactDateTimeFormatted} | ${entry.studentName} | ${entry.period.shortCode} | app=${entry.appOpenMinutes}m | treino=${entry.workoutMinutes}m")
                }
            }
        }

        if (asksProfiles || showAll) {
            if (snapshot.mostActiveProfiles.isNotEmpty()) {
                sb.appendLine("ALUNOS MAIS ATIVOS:")
                snapshot.mostActiveProfiles.forEach { p ->
                    sb.appendLine("  ${p.name} | treinos=${p.totalWorkouts} | treino=${p.workoutMinutes}m | app=${p.appOpenMinutes}m")
                }
            }
            if (snapshot.leastActiveProfiles.isNotEmpty()) {
                sb.appendLine("ALUNOS MENOS ATIVOS:")
                snapshot.leastActiveProfiles.forEach { p ->
                    sb.appendLine("  ${p.name} | treinos=${p.totalWorkouts} | treino=${p.workoutMinutes}m | app=${p.appOpenMinutes}m")
                }
            }
        }

        return sanitizeReportOutput(sb.toString())
    }

    fun periodName(period: DayPeriod, language: AppLanguage): String {
        val code = language.code.substringBefore('-').lowercase()
        return when (period) {
            DayPeriod.MANHA -> when (code) {
                "en" -> "Morning (M 06-12)"
                "es" -> "Mañana (M 06-12)"
                "fr" -> "Matin (M 06-12)"
                "uk", "ua" -> "Ранок (M 06-12)"
                "ru" -> "Утро (M 06-12)"
                else -> "Manhã (M 06-12)"
            }
            DayPeriod.TARDE -> when (code) {
                "en" -> "Afternoon (T 12-17)"
                "es" -> "Tarde (T 12-17)"
                "fr" -> "Après-midi (T 12-17)"
                "uk", "ua" -> "День (T 12-17)"
                "ru" -> "День (T 12-17)"
                else -> "Tarde (T 12-17)"
            }
            DayPeriod.FIM_DE_TARDE -> when (code) {
                "en" -> "Late Afternoon (FT 17-20)"
                "es" -> "Atardecer (FT 17-20)"
                "fr" -> "Fin d'après-midi (FT 17-20)"
                "uk", "ua" -> "Надвечір'я (FT 17-20)"
                "ru" -> "Ранний вечер (FT 17-20)"
                else -> "Fim de Tarde (FT 17-20)"
            }
            DayPeriod.NOITE -> when (code) {
                "en" -> "Night (N 20-06)"
                "es" -> "Noche (N 20-06)"
                "fr" -> "Nuit (N 20-06)"
                "uk", "ua" -> "Ніч (N 20-06)"
                "ru" -> "Ночь (N 20-06)"
                else -> "Noite (N 20-06)"
            }
        }
    }

    private fun localizedExternalRefusal(language: AppLanguage): String {
        return when (language.code.substringBefore('-').lowercase()) {
            "en" -> "As the CaliForm Reports Analyst, I operate exclusively on the internal student analytics data loaded for your admin session. I cannot access external websites or external knowledge."
            "es" -> "Como Analista de Informes de CaliForm, opero exclusivamente sobre las métricas internas de alumnos cargadas en tu sesión de administrador. No tengo acceso a sitios externos."
            "fr" -> "En tant qu'Analyste des Rapports CaliForm, je travaille uniquement sur les statistiques internes des élèves chargées pour votre session administrateur. Je n'ai pas accès aux sites externes."
            "uk", "ua" -> "Як аналітик звітів CaliForm, я працюю виключно із внутрішньою статистикою учнів адміністратора і не маю доступу до зовнішніх сайтів."
            "ru" -> "Как аналитик отчетов CaliForm, я работаю исключительно с внутренней статистикой учеников администратора и не имею доступа к внешним сайтам."
            else -> "Como Analista de Relatórios CaliForm, opero exclusivamente sobre os dados reais agregados dos alunos carregados na sessão administrativa. Não tenho acesso a fontes externas nem à internet."
        }
    }

    private fun sanitizeNoSurrogates(raw: String): String =
        raw.filter { !Character.isSurrogate(it) }.trim()
}
