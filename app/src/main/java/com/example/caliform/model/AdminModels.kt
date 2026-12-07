package com.example.caliform.model

enum class AdminUserFilter {
    ALL,
    ACTIVE,
    BANNED,
    STUDENTS,
    PROFESSORS,
    ADMINS
}

enum class AdminTab {
    REPORTS,
    AUTHORIZATION,
    USERS,
    ADMINS,
    INCIDENTS,
    SYSTEM,
    LOGS
}

data class AuthorizedAccount(
    val emailKey: String,
    val email: String,
    val presetRole: AppUserRole = AppUserRole.ALUNO,
    val active: Boolean = true,
    val addedByUid: String = "",
    val addedByEmail: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

enum class DayPeriod(
    val firestoreValue: String,
    val shortCode: String
) {
    MANHA("MANHA", "M"),
    TARDE("TARDE", "T"),
    FIM_DE_TARDE("FIM_DE_TARDE", "FT"),
    NOITE("NOITE", "N");

    companion object {
        fun fromHour(hourOfDay: Int): DayPeriod = when (hourOfDay) {
            in 6..11 -> MANHA
            in 12..16 -> TARDE
            in 17..19 -> FIM_DE_TARDE
            else -> NOITE
        }

        fun fromRaw(raw: String?): DayPeriod = when (raw?.trim()?.uppercase()) {
            "MANHA", "M" -> MANHA
            "TARDE", "T" -> TARDE
            "FIM_DE_TARDE", "FT", "FIMDETARDE" -> FIM_DE_TARDE
            "NOITE", "N", "MADRUGADA" -> NOITE
            else -> TARDE
        }
    }
}

enum class ReportGranularity {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

data class LevelDistributionBucket(
    val levelCode: String, // "I", "M", "A"
    val difficulty: DifficultyLevel,
    val count: Int,
    val percentage: Float
)

data class HourlyActivityBucket(
    val hour: Int,
    val hourLabel: String,
    val entries: Int,
    val appOpenMinutes: Int,
    val workoutMinutes: Int
)

enum class ReportRoleTab {
    ADM,
    PROF,
    ALUNO
}

data class PeriodSeriesRow(
    val keyLabel: String,
    val entries: Int,
    val appOpenMinutes: Int,
    val workoutMinutes: Int,
    val exactPeakTimeLabel: String,
    val sortOrderMillis: Long = 0L
)

data class RoleEntryDetailRow(
    val sessionId: String,
    val uid: String,
    val userName: String,
    val role: AppUserRole,
    val userLevel: String,
    val dateKey: String,
    val exactTimeHHmm: String,
    val exactDateTimeFormatted: String,
    val period: DayPeriod,
    val appOpenMinutes: Int,
    val workoutMinutes: Int,
    val workoutsCompleted: Int,
    val startedAtMillis: Long
)

data class ReportUserStatusItem(
    val uid: String,
    val name: String,
    val role: AppUserRole,
    val studentLevel: String,
    val hasEntered: Boolean,
    val totalEntries: Int,
    val totalAppOpenMinutes: Int,
    val totalWorkoutMinutes: Int,
    val lastEntryFormatted: String,
    val lastEntryMillis: Long
)

data class RoleReportData(
    val role: AppUserRole,
    val totalUsersCount: Int = 0,
    val enteredUsersCount: Int = 0,
    val notEnteredUsersCount: Int = 0,
    val totalEntriesCount: Int = 0,
    val totalAppOpenMinutes: Int = 0,
    val totalWorkoutMinutes: Int = 0,
    val hourlyDistribution: List<HourlyActivityBucket> = emptyList(),
    val dailySeries: List<PeriodSeriesRow> = emptyList(),
    val weeklySeries: List<PeriodSeriesRow> = emptyList(),
    val monthlySeries: List<PeriodSeriesRow> = emptyList(),
    val yearlySeries: List<PeriodSeriesRow> = emptyList(),
    val entryLogs: List<RoleEntryDetailRow> = emptyList(),
    val textSortedEntries: List<RoleEntryDetailRow> = emptyList(),
    val usersStatus: List<ReportUserStatusItem> = emptyList()
)

data class UserWorkoutStatsSummary(
    val totalWorkouts: Int = 0,
    val maxDurationMinutes: Int = 0,
    val minDurationMinutes: Int = 0,
    val avgDurationMinutes: Double = 0.0,
    val maxPoints: Int = 0,
    val minPoints: Int = 0,
    val avgPoints: Double = 0.0,
    val totalDurationMinutes: Int = 0,
    val totalPoints: Int = 0,
    val activeDaysCount: Int = 0,
    val avgWorkoutsPerActiveDay: Double = 0.0
)

enum class UserReportPeriodFilter {
    DAILY,
    WEEKLY,
    MONTHLY,
    ANNUAL
}

enum class UserTablePeriodFilter {
    WEEKLY,
    MONTHLY,
    ANNUAL
}

data class WeekdayWorkoutBar(
    val dayIndexMon0: Int, // 0=S, 1=T, 2=Q, 3=Q, 4=S, 5=S, 6=D
    val shortLabel: String,
    val totalMinutes: Int,
    val workoutCount: Int,
    val entriesCount: Int,
    val appOpenMinutes: Int
)

data class UserDetailTableRow(
    val periodLabel: String,
    val workoutsCount: Int,
    val workoutMinutes: Int,
    val beginnerCount: Int,
    val intermediateCount: Int,
    val advancedCount: Int,
    val entriesCount: Int,
    val pointsEarned: Int,
    val appOpenMinutes: Int
)

data class GenderDistributionBucket(
    val genderCode: String, // "MASCULINO", "FEMININO", "OUTRO", "NAO_DEFINIDO"
    val count: Int,
    val percentage: Float
)

data class AgeDistributionBucket(
    val rangeLabel: String, // "<16", "16-18", "19-25", "26-35", "36+"
    val count: Int,
    val percentage: Float
)

data class WeeklyPlanDemotivationBucket(
    val planCode: String, // "1t/s" .. "5t/s"
    val targetPerWeek: Int,
    val totalUsersInPlan: Int,
    val adheringUsersCount: Int,
    val demotivatedUsersCount: Int
)

data class UserDetailedReport(
    val user: UserProfile,
    val rankPosition: Int? = null,
    val hasEntered: Boolean,
    val totalEntries: Int,
    val totalAppOpenMinutes: Int,
    val totalWorkoutMinutes: Int,
    val hourlyDistribution: List<HourlyActivityBucket>,
    val dailySeries: List<PeriodSeriesRow>,
    val entryLogs: List<RoleEntryDetailRow>,
    val workoutHistory: List<HistoryRecord>,
    val workoutStats: UserWorkoutStatsSummary,
    val levelDistributionByPeriod: Map<UserReportPeriodFilter, List<LevelDistributionBucket>> = emptyMap(),
    val workoutsCountByPeriod: Map<UserReportPeriodFilter, Int> = emptyMap(),
    val availableYears: List<String> = emptyList(),
    val availableMonths: List<String> = emptyList(),
    val weekdayBarsByFilter: Map<String, List<WeekdayWorkoutBar>> = emptyMap(),
    val detailTableByPeriod: Map<UserTablePeriodFilter, List<UserDetailTableRow>> = emptyMap()
)

data class StudentEntryDetailRow(
    val sessionId: String,
    val studentUid: String,
    val studentName: String,
    val studentLevel: String,
    val dateKey: String,
    val exactTimeHHmm: String,
    val exactDateTimeFormatted: String,
    val period: DayPeriod,
    val appOpenMinutes: Int,
    val workoutMinutes: Int,
    val workoutsCompleted: Int,
    val startedAtMillis: Long
)

data class AnalyticsSessionRecord(
    val sessionId: String,
    val uid: String,
    val dateKey: String,
    val monthKey: String,
    val yearKey: String,
    val periodOfDay: DayPeriod,
    val appOpenMinutes: Int,
    val workoutMinutes: Int,
    val workoutsCompleted: Int,
    val startedAtMillis: Long
)

data class PeriodTimeBucket(
    val period: DayPeriod,
    val entries: Int,
    val appOpenMinutes: Int,
    val workoutMinutes: Int
)

data class UserActivityProfileSummary(
    val uid: String,
    val name: String,
    val level: String,
    val totalWorkouts: Int,
    val workoutMinutes: Int,
    val appOpenMinutes: Int
)

data class AdminReportsSnapshot(
    val totalRegisteredUsers: Int = 0,
    val totalStudentsCount: Int = 0,
    val excludedNonStudentUsersCount: Int = 0,
    val excludedNonStudentSessionsCount: Int = 0,
    val activeUsersLast7Days: Int = 0,
    val totalSessions: Int = 0,
    val todayEntries: Int = 0,
    val weekEntries: Int = 0,
    val monthEntries: Int = 0,
    val yearEntries: Int = 0,
    val totalAppOpenMinutes: Int = 0,
    val totalWorkoutMinutes: Int = 0,
    val totalWorkoutsInSessions: Int = 0,
    val avgDailyEntries: Double = 0.0,
    val avgWeeklyEntries: Double = 0.0,
    val avgYearlyEntries: Double = 0.0,
    val avgAppOpenMinutesPerSession: Double = 0.0,
    val avgWorkoutMinutesPerSession: Double = 0.0,
    val periodBreakdown: List<PeriodTimeBucket> = emptyList(),
    val levelDistribution: List<LevelDistributionBucket> = emptyList(),
    val genderDistribution: List<GenderDistributionBucket> = emptyList(),
    val ageDistribution: List<AgeDistributionBucket> = emptyList(),
    val weeklyPlanDistribution: List<WeeklyPlanDemotivationBucket> = emptyList(),
    val hourlyDistribution: List<HourlyActivityBucket> = emptyList(),
    val dailySeries: List<PeriodSeriesRow> = emptyList(),
    val weeklySeries: List<PeriodSeriesRow> = emptyList(),
    val monthlySeries: List<PeriodSeriesRow> = emptyList(),
    val yearlySeries: List<PeriodSeriesRow> = emptyList(),
    val recentStudentEntries: List<StudentEntryDetailRow> = emptyList(),
    val peakPeriodOfDay: DayPeriod? = null,
    val peakDayKey: String = "",
    val peakDayEntries: Int = 0,
    val peakMonthKey: String = "",
    val peakMonthEntries: Int = 0,
    val mostActiveProfiles: List<UserActivityProfileSummary> = emptyList(),
    val leastActiveProfiles: List<UserActivityProfileSummary> = emptyList(),
    val admReport: RoleReportData = RoleReportData(role = AppUserRole.ADM),
    val profReport: RoleReportData = RoleReportData(role = AppUserRole.PROFESSOR),
    val alunoReport: RoleReportData = RoleReportData(role = AppUserRole.ALUNO),
    val generatedAtMillis: Long = 0L
)

data class AdminReportMessage(
    val id: String,
    val isFromAi: Boolean,
    val text: String,
    val timestamp: String
)

data class AdminMember(
    val uid: String,
    val email: String,
    val nome: String,
    val addedByUid: String = "",
    val addedByEmail: String = "",
    val addedAtMillis: Long = 0L
)

data class SystemControlState(
    val chatsBloqueados: Boolean = false,
    val chatsBloqueioMotivo: String = "",
    val avisoDestaqueAtivo: Boolean = false,
    val avisoDestaqueTitulo: String = "",
    val avisoDestaqueTexto: String = "",
    val modoManutencao: Boolean = false,
    val manutencaoMensagem: String = "",
    val updatedByUid: String = "",
    val updatedAtMillis: Long = 0L
)

data class GlobalBroadcast(
    val id: String,
    val title: String,
    val message: String,
    val senderUid: String,
    val senderName: String,
    val timestampMillis: Long
)

data class AdminAuditLog(
    val id: String,
    val adminUid: String,
    val adminName: String,
    val actionType: String,
    val targetSummary: String,
    val details: String,
    val timestampMillis: Long
)

data class AdminChatThreadSummary(
    val chatId: String,
    val participantUids: List<String>,
    val participantNames: List<String>,
    val messages: List<DirectChatMessage> = emptyList()
)

enum class DenunciaType(val firestoreValue: String) {
    BUG("BUG"),
    USER("USER");

    companion object {
        fun fromRaw(raw: String?): DenunciaType = when (raw?.trim()?.uppercase()) {
            "USER" -> USER
            else -> BUG
        }
    }
}

enum class DenunciaStatus(val firestoreValue: String) {
    OPEN("OPEN"),
    IN_REVIEW("IN_REVIEW"),
    RESOLVED("RESOLVED"),
    DISMISSED("DISMISSED");

    companion object {
        fun fromRaw(raw: String?): DenunciaStatus = when (raw?.trim()?.uppercase()) {
            "IN_REVIEW" -> IN_REVIEW
            "RESOLVED" -> RESOLVED
            "DISMISSED" -> DISMISSED
            else -> OPEN
        }
    }
}

enum class DenunciaFilter {
    ALL,
    BUGS,
    USERS,
    OPEN,
    RESOLVED
}

data class DenunciaRecord(
    val id: String,
    val type: DenunciaType,
    val status: DenunciaStatus,
    val reporterUid: String,
    val reporterName: String,
    val targetUid: String = "",
    val targetName: String = "",
    val title: String,
    val description: String,
    val adminNotes: String = "",
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
