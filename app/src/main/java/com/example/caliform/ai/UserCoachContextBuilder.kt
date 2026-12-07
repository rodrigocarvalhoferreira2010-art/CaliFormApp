package com.example.caliform.ai

import com.example.caliform.data.CaliformAiBrain
import com.example.caliform.data.CalisthenicsData
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.Equipment
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile

/**
 * Contexto estritamente isolado da IA Coach.
 * Contem EXCLUSIVAMENTE dados individuais da conta do proprio atleta e o catalogo interno fechado
 * de 5 aparelhos e exercicios do CaliForm.
 * PROIBIDO incluir: outros utilizadores, ranking global, metricas administrativas,
 * sessoes agregadas (analytics_sessions) ou relatorios (reports_summaries).
 */
data class IsolatedUserCoachContext(
    val athleteUid: String,
    val athleteName: String,
    val trainingLevel: String,
    val personalGoal: String,
    val physicalLimitation: String,
    val habitualEquipmentLabels: List<String>,
    val ownTotalWorkouts: Int,
    val ownTotalMinutes: Int,
    val ownCurrentStreakDays: Int,
    val ownRecentSessionsSummary: List<String>,
    val recentChatTurns: List<String>,
    val allowedCatalogExerciseIds: List<String>,
    val officialEquipmentCatalog: List<String>,
    val language: AppLanguage
)

object UserCoachContextBuilder {

    private const val MAX_HISTORY_RECORDS = 5
    private const val MAX_CHAT_TURNS = 4

    val OFFICIAL_PARK_CATALOG: List<String> = listOf(
        "Barra Baixa (1.75m)",
        "Barra Alta (2.25m)",
        "Barras Paralelas (1.00m)",
        "Banco Inclinado de Abdominais",
        "Solo"
    )

    private val URL_OR_EXTERNAL_REGEX = Regex(
        pattern = "(https?://|www\\.|\\bwikipedia\\b|\\byoutube\\b|\\bgoogle search\\b|\\bpesquisa na internet\\b|\\bbuscar en internet\\b|\\brecherche web\\b|\\bпошук в інтернеті\\b|\\bпоиск в интернете\\b|\\bweather\\b|\\bprevisão do tempo\\b|\\bmétéo\\b|\\bclima\\b|\\bпогода\\b|\\bcripto\\b|\\bcrypto\\b|\\bbitcoin\\b|\\bstock market\\b|\\bpolítica\\b|\\bpolitics\\b|\\bfutebol\\b|\\bfootball\\b|\\bsoccer\\b|\\breceita de bolo\\b|\\bnews\\b|\\bnotícias\\b)",
        option = RegexOption.IGNORE_CASE
    )

    private val ADMIN_OR_OTHER_USER_TERMS = listOf(
        "relatório", "relatorio", "relatórios", "relatorios",
        "report", "reports", "analytics", "dau", "wau", "mau",
        "faturação", "faturacao", "receita", "revenue",
        "auditoria", "audit log", "admin_logs", "analytics_sessions", "reports_summaries",
        "todos os utilizadores", "todos os alunos", "outros utilizadores", "outros atletas",
        "outro utilizador", "outro aluno", "quantos utilizadores", "quantos alunos",
        "all users", "all athletes", "other users", "other athletes", "how many users",
        "tous les utilisateurs", "autres utilisateurs", "rapport admin", "rapports",
        "todos los usuarios", "otros usuarios", "reporte", "informe admin",
        "всі користувачі", "інші користувачі", "звіт", "звіти", "аналітика",
        "все пользователи", "другие пользователи", "отчет", "отчёт", "отчеты", "аналитика",
        "média diária da app", "media diaria da app", "tempo de app aberto", "horário de pico",
        "horario de pico", "peak hour", "peak day", "peak month", "company metrics",
        "dados da empresa", "métricas globais", "metricas globais",
        "ranking global", "quem está em primeiro", "quem esta em primeiro",
        "who is first", "leaderboard points of"
    )

    fun isOutOfScopeOrAdminQuery(prompt: String): Boolean {
        val clean = prompt.trim()
        if (clean.isEmpty()) return false
        val lower = clean.lowercase()
        if (URL_OR_EXTERNAL_REGEX.containsMatchIn(lower)) return true
        return ADMIN_OR_OTHER_USER_TERMS.any { term -> lower.contains(term) }
    }

    fun localizedOutOfScopeRefusal(language: AppLanguage): String {
        return when (language.code.substringBefore('-').lowercase()) {
            "en" -> "I am the CaliForm Training Coach and I operate strictly within your own account data and our 5 park equipment stations. I do not have access to external websites, administrative reports, global rankings, or other athletes' data. Ask me about your next calisthenics workout, recovery, or park exercises."
            "es" -> "Soy el Entrenador de CaliForm y opero exclusivamente con los datos de tu cuenta y nuestros 5 equipos de parque. No tengo acceso a sitios externos, informes administrativos, clasificaciones globales ni datos de otros atletas. Pregúntame sobre tu próximo entreno, recuperación o ejercicios."
            "fr" -> "Je suis le Coach CaliForm et je travaille uniquement avec les données de votre compte et nos 5 équipements du parc. Je n'ai pas accès aux sites externes, aux rapports administratifs, aux classements globaux ni aux données d'autres athlètes. Demandez-moi un entraînement ou des conseils techniques."
            "uk", "ua" -> "Я тренер CaliForm і працюю виключно з даними вашого акаунта та нашими 5 тренажерами парку. Я не маю доступу до зовнішніх сайтів, адміністративних звітів, глобального рейтингу чи даних інших атлетів. Запитайте про ваше тренування або техніку вправ."
            "ru" -> "Я тренер CaliForm и работаю исключительно с данными вашего аккаунта и нашими 5 снарядами парка. У меня нет доступа к внешним сайтам, административным отчетам, глобальному рейтингу или данным других атлетов. Спросите меня о вашей тренировке или технике упражнений."
            else -> "Sou o Treinador CaliForm e trabalho exclusivamente com os dados da tua conta e com os 5 aparelhos oficiais do parque. Não tenho acesso a pesquisas externas, relatórios administrativos, classificações globais nem dados de outros atletas. Pede-me um treino, adaptação de lesão ou dúvida técnica sobre os exercícios do parque."
        }
    }

    fun build(
        currentUser: UserProfile,
        historyList: List<HistoryRecord>,
        chatHistory: List<ChatMessage>,
        language: AppLanguage
    ): IsolatedUserCoachContext {
        // Mesmo que currentUser.isAdmin == true, a IA Coach NUNCA recebe dados de admin ou globais
        val allowedEquipment = CaliformAiBrain.allowedEquipmentFromUser(currentUser)
            .map { equipmentDisplayPt(it) }
            .ifEmpty { OFFICIAL_PARK_CATALOG }

        val allowedIds = CalisthenicsData.exercises
            .filter { ex ->
                ex.equipmentNeeded.any { eq ->
                    CaliformAiBrain.allowedEquipmentFromUser(currentUser).contains(eq)
                } && CaliformAiBrain.isExerciseSafeForLimitation(ex, currentUser.limitacaoFisica)
            }
            .ifEmpty { CalisthenicsData.exercises }
            .map { it.id }

        val ownSessions = historyList.take(MAX_HISTORY_RECORDS).map { record ->
            "${record.workoutTitle} | ${record.durationMinutes}m | ${record.difficulty.name} | ${record.dateFormatted}"
        }

        val recentTurns = chatHistory.takeLast(MAX_CHAT_TURNS).map { msg ->
            val role = if (msg.isFromAi) "COACH" else "ATHLETE"
            "$role: ${msg.text.replace('\n', ' ').take(120)}"
        }

        return IsolatedUserCoachContext(
            athleteUid = currentUser.id.ifBlank { "local_athlete" },
            athleteName = currentUser.name.ifBlank { "Atleta" },
            trainingLevel = currentUser.nivelBase.ifBlank { currentUser.studentLevel },
            personalGoal = currentUser.targetGoal,
            physicalLimitation = currentUser.limitacaoFisica.trim(),
            habitualEquipmentLabels = allowedEquipment,
            ownTotalWorkouts = currentUser.totalWorkoutsCompleted,
            ownTotalMinutes = currentUser.totalMinutesTrained,
            ownCurrentStreakDays = currentUser.currentStreakDays,
            ownRecentSessionsSummary = ownSessions,
            recentChatTurns = recentTurns,
            allowedCatalogExerciseIds = allowedIds,
            officialEquipmentCatalog = OFFICIAL_PARK_CATALOG,
            language = language
        )
    }

    fun formatPrompt(userMessage: String, ctx: IsolatedUserCoachContext): String {
        val langLabel = "${ctx.language.nativeName} (${ctx.language.code})"
        val injury = ctx.physicalLimitation.ifBlank { "none" }
        val sessionsBlock = if (ctx.ownRecentSessionsSummary.isEmpty()) {
            "none"
        } else {
            ctx.ownRecentSessionsSummary.joinToString("; ")
        }
        val turnsBlock = if (ctx.recentChatTurns.isEmpty()) {
            "none"
        } else {
            ctx.recentChatTurns.joinToString(" | ")
        }
        val equipBlock = ctx.habitualEquipmentLabels.joinToString(", ")
        val idsBlock = ctx.allowedCatalogExerciseIds.joinToString(",")

        return """
            LANGUAGE: $langLabel (ALL output text + JSON title/description MUST be in $langLabel; ZERO emojis).
            ATHLETE_OWN_PROFILE (ONLY source of personal data):
            - Name: ${ctx.athleteName}
            - Level: ${ctx.trainingLevel}
            - Goal: ${ctx.personalGoal}
            - Injury/Limitation: $injury
            - Own Stats: workouts=${ctx.ownTotalWorkouts}, minutes=${ctx.ownTotalMinutes}, streakDays=${ctx.ownCurrentStreakDays}
            - Own Recent Sessions: $sessionsBlock
            - Allowed Park Equipment ONLY: [$equipBlock]
            - Allowed Internal Exercise IDs ONLY: [$idsBlock]
            - Recent Own Turns: $turnsBlock
            OUTPUT_FORMAT:
            <TEXTO_DO_TREINADOR>max 3 concise sentences in $langLabel with zero emojis</TEXTO_DO_TREINADOR>
            <MISSAO_JSON>{"title":"Title","description":"Short description","difficulty":"BEGINNER|INTERMEDIATE|ADVANCED","durationMinutes":15,"exerciseIds":["pushup_solo"]}</MISSAO_JSON>
            ATHLETE_MESSAGE: "$userMessage"
        """.trimIndent()
    }

    private fun equipmentDisplayPt(eq: Equipment): String = when (eq) {
        Equipment.BARRA_175 -> "Barra Baixa (1.75m)"
        Equipment.BARRA_225 -> "Barra Alta (2.25m)"
        Equipment.PARALELAS_1M -> "Barras Paralelas (1.00m)"
        Equipment.BANCO_ABDOMINAIS -> "Banco Inclinado de Abdominais"
        Equipment.SOLO -> "Solo"
    }
}
