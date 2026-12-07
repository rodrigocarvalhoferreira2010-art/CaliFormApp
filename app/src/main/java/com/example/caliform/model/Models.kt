package com.example.caliform.model

enum class DifficultyLevel(val displayName: String, val colorHex: Long) {
    BEGINNER("Iniciante", 0xFFFF7A00),       // Orange for readable contrast
    INTERMEDIATE("Intermédio", 0xFFFF5252),  // Light Red
    ADVANCED("Avançado", 0xFFFF0505)         // Pure Red #FF0505
}

enum class BodyArea(val displayName: String, val iconDescription: String) {
    UPPER_BODY("Superiores", "Peito, costas e braços"),
    CORE("Core e Abdominais", "Abdómen, oblíquos e lombar"),
    LOWER_BODY("Inferiores", "Pernas e glúteos"),
    FULL_BODY_SKILLS("Habilidades", "Muscle-up e força")
}

enum class DurationCategory(val label: String, val approxMinutes: Int) {
    FIVE_MIN("Treino 5 min", 5),
    FIFTEEN_MIN("Treino 15 min", 15),
    THIRTY_MIN("Treino 30 min", 30),
    SIXTY_MIN("Treino 1h", 60),
    TWO_HOURS("Treino 2h", 120)
}

enum class Equipment(val displayName: String, val shortName: String, val icon: String, val description: String) {
    BARRA_175(
        displayName = "Barra Baixa (1.75m)",
        shortName = "Barra 1.75m",
        icon = "⎯",
        description = "Remadas e flexões inclinadas"
    ),
    BARRA_225(
        displayName = "Barra Alta (2.25m)",
        shortName = "Barra 2.25m",
        icon = "⎺",
        description = "Elevações, suspensão e muscle-ups"
    ),
    PARALELAS_1M(
        displayName = "Barras Paralelas (1m)",
        shortName = "Paralelas 1m",
        icon = "║║",
        description = "Fundos, L-sit e apoios"
    ),
    BANCO_ABDOMINAIS(
        displayName = "Banco de Abdominais",
        shortName = "Banco Abdominais",
        icon = "◿",
        description = "Abdominais no banco inclinado"
    ),
    SOLO(
        displayName = "Solo / Peso Corporal",
        shortName = "Solo",
        icon = "▭",
        description = "Flexões, pranchas e agachamentos"
    )
}

data class Exercise(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: DifficultyLevel,
    val bodyArea: BodyArea,
    val targetRepsOrHold: String,
    val equipmentNeeded: List<Equipment>,
    val primaryMuscles: List<String>,
    val secondaryMuscles: List<String>,
    val setupSteps: List<String>,
    val executionSteps: List<String>,
    val formCues: List<String>,
    val commonMistakes: List<String>,
    val breathingTip: String,
    val progressionStep: String,
    val previousProgression: String? = null,
    val nextProgression: String? = null,
    val visualType: String // e.g. "pushup", "pullup", "dip", "squat", "plank", "lsit", "handstand", "muscleup"
)

data class Workout(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationCategory: DurationCategory,
    val durationMinutes: Int,
    val difficulty: DifficultyLevel,
    val bodyArea: BodyArea,
    val equipmentNeeded: List<Equipment>,
    val description: String,
    val exerciseIds: List<String>,
    val rounds: Int = 3,
    val workSecPerExercise: Int = 40,
    val restSecBetweenExercises: Int = 20,
    val calorieBurnEstimate: Int = 120,
    val isAiGenerated: Boolean = false,
    val isRecoveryWorkout: Boolean = false
)

enum class AthleteClass(
    val displayName: String,
    val shortLabel: String,
    val requiredPcForNext: Int?,
    val colorHex: Long,
    val accentHex: Long
) {
    BRONZE("Bronze", "Bronze", 20, 0xFFCD7F32, 0xFFE6A15C),
    PRATA("Prata", "Prata", 40, 0xFFCBD5E1, 0xFFF1F5F9),
    OURO("Ouro", "Ouro", 80, 0xFFFBBF24, 0xFFFDE68A),
    PLATINA("Platina", "Platina", 120, 0xFF22D3EE, 0xFFA5F3FC),
    ESMERALDA("Esmeralda", "Esmeralda", 200, 0xFF10B981, 0xFF6EE7B7),
    DIAMANTE("Diamante", "Diamante", null, 0xFFA855F7, 0xFFE9D5FF);

    fun nextClass(): AthleteClass? = when (this) {
        BRONZE -> PRATA
        PRATA -> OURO
        OURO -> PLATINA
        PLATINA -> ESMERALDA
        ESMERALDA -> DIAMANTE
        DIAMANTE -> null
    }

    companion object {
        fun fromRaw(raw: String?): AthleteClass {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BRONZE
        }
    }
}

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val studentLevel: String,
    val avatarInitial: String,
    val targetGoal: String,
    val fotoBase64: String = "",
    val fotoUrl: String = "",
    val currentStreakDays: Int = 0,
    val totalWorkoutsCompleted: Int = 0,
    val totalMinutesTrained: Int = 0,
    val rankingPoints: Int = 0,
    val weeklyPoints: Int = 0,
    val athleteClass: AthleteClass = AthleteClass.BRONZE,
    val classPoints: Int = 0,
    val goldMedals: Int = 0,
    val silverMedals: Int = 0,
    val bronzeMedals: Int = 0,
    val missoesIaConcluidas: Int = 0,
    val treinosIniciante: Int = 0,
    val treinosIntermedio: Int = 0,
    val treinosAvancado: Int = 0,
    val missoesSeguidasSemRecusar: Int = 0,
    val treinosRecuperacaoConcluidos: Int = 0,
    val maiorSessaoMinutos: Int = 0,
    val totalAmigos: Int = 0,
    val mensagensEnviadas: Int = 0,
    val melhorPosicaoRanking: Int = 0,
    val posicoesRankingAlcancadas: List<Int> = emptyList(),
    val idioma: String = "pt-PT",
    val tema: String = "dark",
    val descansoPadraoSegundos: Int = 60,
    val somCronometro: Boolean = true,
    val vibracaoCronometro: Boolean = true,
    val manterEcraLigado: Boolean = true,
    val aparelhosHabituais: List<String> = listOf(
        "Barra Baixa (1.75m)",
        "Barra Alta (2.25m)",
        "Barras Paralelas (1.00m)",
        "Banco Inclinado de Abdominais",
        "Solo"
    ),
    val nivelBase: String = "Iniciante",
    val limitacaoFisica: String = "",
    val rankingAnonimo: Boolean = false,
    val notifMensagens: Boolean = true,
    val notifMotivacao: Boolean = true,
    val notifAtualizacoes: Boolean = true,
    val zonaHoraria: String = "",
    val localizacaoTexto: String = "",
    val notifHora: Int = 18,
    val notifMinuto: Int = 30,
    val masteredExerciseIds: Set<String> = emptySet(),
    val role: String = "user",
    val isAdmin: Boolean = false,
    val banido: Boolean = false,
    val banMotivo: String = "",
    val banAtMillis: Long = 0L,
    val conquistasManuais: List<String> = emptyList(),
    val primeiroNome: String = "",
    val ultimoNome: String = "",
    val genero: String = "",
    val dataNascimento: String = "",
    val idade: Int = 0,
    val planoSemanal: String = "",
    val miniFichaConcluida: Boolean = true
) {
    val appRole: AppUserRole
        get() = AppUserRole.fromRaw(role, isAdmin)

    val isStudentAccount: Boolean
        get() = appRole == AppUserRole.ALUNO
}

enum class WeeklyPlanOption(val code: String, val targetWorkoutsPerWeek: Int) {
    ONE_PER_WEEK("1t/s", 1),
    TWO_PER_WEEK("2t/s", 2),
    THREE_PER_WEEK("3t/s", 3),
    FOUR_PER_WEEK("4t/s", 4),
    FIVE_PER_WEEK("5t/s", 5);

    companion object {
        fun fromRawOrNull(raw: String?): WeeklyPlanOption? {
            if (raw.isNullOrBlank()) return null
            val normalized = raw.trim().lowercase()
            return entries.firstOrNull {
                it.code.equals(normalized, ignoreCase = true) ||
                    it.targetWorkoutsPerWeek.toString() == normalized
            }
        }
    }
}

enum class AppUserRole(val firestoreValue: String) {
    ALUNO("user"),
    PROFESSOR("professor"),
    ADM("admin");

    companion object {
        fun fromRaw(rawRole: String?, isAdmin: Boolean = false): AppUserRole {
            if (isAdmin) return ADM
            return when (rawRole?.trim()?.lowercase()) {
                "admin", "adm" -> ADM
                "professor", "teacher", "prof" -> PROFESSOR
                else -> ALUNO
            }
        }
    }
}

data class FirestoreUserDto(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val uid: String = "",
    val nome: String = "",
    val studentLevel: String = "Nível 1 • Aluno Iniciante",
    val avatarInitial: String = "A",
    val targetGoal: String = "Dominar as bases do parque de calistenia",
    val fotoBase64: String = "",
    val fotoUrl: String = "",
    val pontuacao: Long = 0L,
    val pontuacaoSemanal: Long = 0L,
    val classeAtual: String = AthleteClass.BRONZE.name,
    val pontosClasse: Long = 0L,
    val medalhasOuro: Long = 0L,
    val medalhasPrata: Long = 0L,
    val medalhasBronze: Long = 0L,
    val currentStreakDays: Long = 0L,
    val totalWorkoutsCompleted: Long = 0L,
    val totalMinutesTrained: Long = 0L,
    val missoesIaConcluidas: Long = 0L,
    val treinosIniciante: Long = 0L,
    val treinosIntermedio: Long = 0L,
    val treinosAvancado: Long = 0L,
    val missoesSeguidasSemRecusar: Long = 0L,
    val treinosRecuperacaoConcluidos: Long = 0L,
    val maiorSessaoMinutos: Long = 0L,
    val totalAmigos: Long = 0L,
    val mensagensEnviadas: Long = 0L,
    val melhorPosicaoRanking: Long = 0L,
    val posicoesRankingAlcancadas: List<Long> = emptyList(),
    val idioma: String = "pt-PT",
    val tema: String = "dark",
    val descansoPadraoSegundos: Long = 60L,
    val somCronometro: Boolean = true,
    val vibracaoCronometro: Boolean = true,
    val manterEcraLigado: Boolean = true,
    val aparelhosHabituais: List<String> = listOf(
        "Barra Baixa (1.75m)",
        "Barra Alta (2.25m)",
        "Barras Paralelas (1.00m)",
        "Banco Inclinado de Abdominais",
        "Solo"
    ),
    val nivelBase: String = "Iniciante",
    val limitacaoFisica: String = "",
    val rankingAnonimo: Boolean = false,
    val notifMensagens: Boolean = true,
    val notifMotivacao: Boolean = true,
    val notifAtualizacoes: Boolean = true,
    val zonaHoraria: String = "",
    val localizacaoTexto: String = "",
    val notifHora: Long = 18L,
    val notifMinuto: Long = 30L,
    val masteredExerciseIds: List<String> = emptyList(),
    val role: String = "user",
    val isAdmin: Boolean = false,
    val banido: Boolean = false,
    val banMotivo: String = "",
    val banAtMillis: Long = 0L,
    val conquistasManuais: List<String> = emptyList(),
    val primeiroNome: String = "",
    val ultimoNome: String = "",
    val genero: String = "",
    val dataNascimento: String = "",
    val idade: Long = 0L,
    val planoSemanal: String = "",
    val miniFichaConcluida: Boolean = false,
    @com.google.firebase.firestore.ServerTimestamp val createdAt: com.google.firebase.Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: com.google.firebase.Timestamp? = null
)

data class FirestoreHistoryDto(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val workoutTitle: String = "",
    val dateFormatted: String = "",
    val durationMinutes: Long = 0L,
    val completedExerciseNames: List<String> = emptyList(),
    val difficulty: String = DifficultyLevel.BEGINNER.name,
    val ratingStars: Long = 5L,
    val notes: String = "",
    val pointsEarned: Long = 0L,
    val timestampMillis: Long = 0L,
    @com.google.firebase.firestore.ServerTimestamp val createdAt: com.google.firebase.Timestamp? = null
)

data class StudentRank(
    val uid: String = "",
    val rank: Int,
    val name: String,
    val avatarInitial: String,
    val fotoBase64: String = "",
    val fotoUrl: String = "",
    val studentLevel: String,
    val points: Int,
    val workoutsCompleted: Int,
    val athleteClass: AthleteClass = AthleteClass.BRONZE,
    val goldMedals: Int = 0,
    val silverMedals: Int = 0,
    val bronzeMedals: Int = 0,
    val isCurrentUser: Boolean = false,
    val isAnonymousMasked: Boolean = false
)

enum class FriendshipStatus(val rawValue: String) {
    PENDING_SENT("pending_sent"),
    PENDING_RECEIVED("pending_received"),
    ACCEPTED("accepted");

    companion object {
        fun fromRaw(raw: String?): FriendshipStatus = when (raw) {
            "pending_sent" -> PENDING_SENT
            "pending_received" -> PENDING_RECEIVED
            else -> ACCEPTED
        }
    }
}

data class FriendContact(
    val friendUid: String,
    val friendName: String,
    val friendFotoBase64: String = "",
    val friendFotoUrl: String = "",
    val status: FriendshipStatus = FriendshipStatus.ACCEPTED,
    val lastMessage: String = "",
    val lastMessageTimestampMillis: Long = 0L,
    val unreadCount: Int = 0
)

data class EmailSearchResult(
    val uid: String,
    val nome: String,
    val email: String
)

data class DirectChatMessage(
    val id: String,
    val senderUid: String,
    val recipientUid: String,
    val text: String,
    val timestampMillis: Long,
    val edited: Boolean = false,
    val editedAtMillis: Long = 0L
)

data class SeasonState(
    val currentWeekId: String = "",
    val lastClosedWeekId: String = "",
    val lastWinners: List<String> = emptyList()
)

enum class MissionStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}

data class ChatMessage(
    val id: String,
    val isFromAi: Boolean,
    val text: String,
    val timestamp: String,
    val recommendedWorkout: Workout? = null,
    val missionStatus: MissionStatus = MissionStatus.PENDING
)

data class HistoryRecord(
    val id: String,
    val workoutTitle: String,
    val dateFormatted: String,
    val durationMinutes: Int,
    val completedExerciseNames: List<String>,
    val difficulty: DifficultyLevel,
    val ratingStars: Int = 5,
    val notes: String = "",
    val pointsEarned: Int = 150,
    val timestampMillis: Long = System.currentTimeMillis()
)

