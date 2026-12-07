package com.example.caliform.ai

import com.example.caliform.data.CaliformRepository
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.AgeDistributionBucket
import com.example.caliform.model.AnalyticsSessionRecord
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.GenderDistributionBucket
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.HourlyActivityBucket
import com.example.caliform.model.LevelDistributionBucket
import com.example.caliform.model.PeriodSeriesRow
import com.example.caliform.model.PeriodTimeBucket
import com.example.caliform.model.ReportUserStatusItem
import com.example.caliform.model.RoleEntryDetailRow
import com.example.caliform.model.RoleReportData
import com.example.caliform.model.StudentEntryDetailRow
import com.example.caliform.model.UserActivityProfileSummary
import com.example.caliform.model.UserDetailTableRow
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.model.UserProfile
import com.example.caliform.model.UserReportPeriodFilter
import com.example.caliform.model.UserTablePeriodFilter
import com.example.caliform.model.UserWorkoutStatsSummary
import com.example.caliform.model.WeekdayWorkoutBar
import com.example.caliform.model.WeeklyPlanDemotivationBucket
import com.example.caliform.model.WeeklyPlanOption
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Construtor estritamente administrativo de agregados e contexto estruturado para Relatórios.
 * REGRA MESTRA DE SEPARAÇÃO DE PAPÉIS:
 * - Os KPIs de alunos e a IA Analista operam exclusivamente sobre contas ALUNO.
 * - As sub-abas ADM, PROF e ALUNO mantêm dados, entradas e utilizadores estritamente separados sem mistura.
 */
object AdminReportsContextBuilder {

    fun buildSnapshot(
        allUsers: List<UserProfile>,
        sessions: List<AnalyticsSessionRecord>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getTimeZone("Europe/Lisbon")
    ): AdminReportsSnapshot {
        val admUsers = allUsers.filter { it.appRole == AppUserRole.ADM }
        val profUsers = allUsers.filter { it.appRole == AppUserRole.PROFESSOR }
        val studentUsers = allUsers.filter { it.appRole == AppUserRole.ALUNO }
        val studentUids = studentUsers.map { it.id }.toSet()
        val studentsByUid = studentUsers.associateBy { it.id }

        // Excluir estritamente sessões de contas ADM e Professor dos agregados de Alunos / IA
        val studentSessions = sessions.filter { it.uid in studentUids }
        val excludedNonStudentUsersCount = (allUsers.size - studentUsers.size).coerceAtLeast(0)
        val excludedNonStudentSessionsCount = (sessions.size - studentSessions.size).coerceAtLeast(0)

        val todayCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US).apply { this.timeZone = timeZone }
        val yearFmt = SimpleDateFormat("yyyy", Locale.US).apply { this.timeZone = timeZone }
        val hhmmFmt = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        val dateTimeFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).apply { this.timeZone = timeZone }

        val todayKey = dayFmt.format(Date(todayCal.timeInMillis))
        val currentMonthKey = monthFmt.format(Date(todayCal.timeInMillis))
        val currentYearKey = yearFmt.format(Date(todayCal.timeInMillis))
        val sevenDaysAgoMillis = nowMillis - 7L * 24L * 60L * 60L * 1000L

        val todayEntries = studentSessions.count { it.dateKey == todayKey }
        val weekSessions = studentSessions.filter { it.startedAtMillis >= sevenDaysAgoMillis }
        val weekEntries = weekSessions.size
        val monthEntries = studentSessions.count { it.monthKey == currentMonthKey }
        val yearEntries = studentSessions.count { it.yearKey == currentYearKey }

        val totalAppOpenMinutes = studentSessions.sumOf { it.appOpenMinutes.coerceAtLeast(0) }
        val totalWorkoutMinutes = studentSessions.sumOf { it.workoutMinutes.coerceAtLeast(0) }
        val totalWorkoutsInSessions = studentSessions.sumOf { it.workoutsCompleted.coerceAtLeast(0) }

        val distinctDays = studentSessions.map { it.dateKey }.filter { it.isNotBlank() }.distinct().size.coerceAtLeast(1)
        val distinctWeeks = studentSessions.map { session ->
            weekKeyFor(session.startedAtMillis, timeZone)
        }.distinct().size.coerceAtLeast(1)
        val distinctYears = studentSessions.map { it.yearKey }.filter { it.isNotBlank() }.distinct().size.coerceAtLeast(1)

        val avgDailyEntries = if (studentSessions.isEmpty()) 0.0 else studentSessions.size.toDouble() / distinctDays.toDouble()
        val avgWeeklyEntries = if (studentSessions.isEmpty()) 0.0 else studentSessions.size.toDouble() / distinctWeeks.toDouble()
        val avgYearlyEntries = if (studentSessions.isEmpty()) 0.0 else studentSessions.size.toDouble() / distinctYears.toDouble()
        val avgAppOpenPerSession = if (studentSessions.isEmpty()) 0.0 else totalAppOpenMinutes.toDouble() / studentSessions.size.toDouble()
        val avgWorkoutPerSession = if (studentSessions.isEmpty()) 0.0 else totalWorkoutMinutes.toDouble() / studentSessions.size.toDouble()

        val periodBuckets = DayPeriod.entries.map { period ->
            val matching = studentSessions.filter { it.periodOfDay == period }
            PeriodTimeBucket(
                period = period,
                entries = matching.size,
                appOpenMinutes = matching.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
                workoutMinutes = matching.sumOf { it.workoutMinutes.coerceAtLeast(0) }
            )
        }.sortedByDescending { it.entries }

        val peakPeriod = periodBuckets.firstOrNull { it.entries > 0 }?.period

        val dayCounts = studentSessions.filter { it.dateKey.isNotBlank() }.groupingBy { it.dateKey }.eachCount()
        val peakDay = dayCounts.maxWithOrNull(compareBy<Map.Entry<String, Int>> { it.value }.thenBy { it.key })

        val monthCounts = studentSessions.filter { it.monthKey.isNotBlank() }.groupingBy { it.monthKey }.eachCount()
        val peakMonth = monthCounts.maxWithOrNull(compareBy<Map.Entry<String, Int>> { it.value }.thenBy { it.key })

        val levelDistribution = buildLevelDistribution(studentUsers)
        val genderDistribution = buildGenderDistribution(studentUsers)
        val ageDistribution = buildAgeDistribution(studentUsers)
        val weeklyPlanDistribution = buildWeeklyPlanDistribution(studentUsers, weekSessions)
        val hourlyDistribution = buildHourlyDistribution(studentSessions, timeZone)

        val dailySeries = buildSeriesRows(
            sessions = studentSessions,
            keyExtractor = { it.dateKey.ifBlank { dayFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 24
        )
        val weeklySeries = buildSeriesRows(
            sessions = studentSessions,
            keyExtractor = { weekKeyFor(it.startedAtMillis, timeZone) },
            hhmmFmt = hhmmFmt,
            maxRows = 16
        )
        val monthlySeries = buildSeriesRows(
            sessions = studentSessions,
            keyExtractor = { it.monthKey.ifBlank { monthFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 12
        )
        val yearlySeries = buildSeriesRows(
            sessions = studentSessions,
            keyExtractor = { it.yearKey.ifBlank { yearFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 8
        )

        val recentStudentEntries = studentSessions
            .sortedByDescending { it.startedAtMillis }
            .take(30)
            .map { session ->
                val student = studentsByUid[session.uid]
                val dateObj = Date(session.startedAtMillis)
                StudentEntryDetailRow(
                    sessionId = session.sessionId,
                    studentUid = session.uid,
                    studentName = student?.name?.ifBlank { session.uid.take(8) } ?: session.uid.take(8),
                    studentLevel = resolveStudentLevelCode(student),
                    dateKey = session.dateKey.ifBlank { dayFmt.format(dateObj) },
                    exactTimeHHmm = hhmmFmt.format(dateObj),
                    exactDateTimeFormatted = dateTimeFmt.format(dateObj),
                    period = session.periodOfDay,
                    appOpenMinutes = session.appOpenMinutes.coerceAtLeast(0),
                    workoutMinutes = session.workoutMinutes.coerceAtLeast(0),
                    workoutsCompleted = session.workoutsCompleted.coerceAtLeast(0),
                    startedAtMillis = session.startedAtMillis
                )
            }

        val openMinutesByUid = studentSessions.groupBy { it.uid }.mapValues { (_, list) ->
            list.sumOf { it.appOpenMinutes.coerceAtLeast(0) }
        }
        val workoutMinutesByUid = studentSessions.groupBy { it.uid }.mapValues { (_, list) ->
            list.sumOf { it.workoutMinutes.coerceAtLeast(0) }
        }
        val workoutsByUid = studentSessions.groupBy { it.uid }.mapValues { (_, list) ->
            list.sumOf { it.workoutsCompleted.coerceAtLeast(0) }
        }

        val summaries = studentUsers.map { user ->
            val sessionWorkouts = workoutsByUid[user.id] ?: 0
            val sessionWorkoutMins = workoutMinutesByUid[user.id] ?: 0
            UserActivityProfileSummary(
                uid = user.id,
                name = user.name.ifBlank { user.id.take(8) },
                level = user.nivelBase.ifBlank { user.studentLevel },
                totalWorkouts = maxOf(user.totalWorkoutsCompleted, sessionWorkouts),
                workoutMinutes = maxOf(user.totalMinutesTrained, sessionWorkoutMins),
                appOpenMinutes = openMinutesByUid[user.id] ?: 0
            )
        }

        val mostActive = summaries.sortedWith(
            compareByDescending<UserActivityProfileSummary> { it.workoutMinutes }
                .thenByDescending { it.totalWorkouts }
                .thenByDescending { it.appOpenMinutes }
        ).take(5)

        val leastActive = summaries.sortedWith(
            compareBy<UserActivityProfileSummary> { it.workoutMinutes }
                .thenBy { it.totalWorkouts }
                .thenBy { it.appOpenMinutes }
        ).take(5)

        val activeUidsLast7Days = weekSessions.map { it.uid }.toSet().size

        // Secções estritamente separadas por papel (ADM, PROF, ALUNO)
        val admReport = buildRoleReportData(
            role = AppUserRole.ADM,
            roleUsers = admUsers,
            allSessions = sessions,
            timeZone = timeZone
        )
        val profReport = buildRoleReportData(
            role = AppUserRole.PROFESSOR,
            roleUsers = profUsers,
            allSessions = sessions,
            timeZone = timeZone
        )
        val alunoReport = buildRoleReportData(
            role = AppUserRole.ALUNO,
            roleUsers = studentUsers,
            allSessions = sessions,
            timeZone = timeZone
        )

        return AdminReportsSnapshot(
            totalRegisteredUsers = studentUsers.size,
            totalStudentsCount = studentUsers.size,
            excludedNonStudentUsersCount = excludedNonStudentUsersCount,
            excludedNonStudentSessionsCount = excludedNonStudentSessionsCount,
            activeUsersLast7Days = activeUidsLast7Days,
            totalSessions = studentSessions.size,
            todayEntries = todayEntries,
            weekEntries = weekEntries,
            monthEntries = monthEntries,
            yearEntries = yearEntries,
            totalAppOpenMinutes = totalAppOpenMinutes,
            totalWorkoutMinutes = totalWorkoutMinutes,
            totalWorkoutsInSessions = totalWorkoutsInSessions,
            avgDailyEntries = avgDailyEntries,
            avgWeeklyEntries = avgWeeklyEntries,
            avgYearlyEntries = avgYearlyEntries,
            avgAppOpenMinutesPerSession = avgAppOpenPerSession,
            avgWorkoutMinutesPerSession = avgWorkoutPerSession,
            periodBreakdown = periodBuckets,
            levelDistribution = levelDistribution,
            genderDistribution = genderDistribution,
            ageDistribution = ageDistribution,
            weeklyPlanDistribution = weeklyPlanDistribution,
            hourlyDistribution = hourlyDistribution,
            dailySeries = dailySeries,
            weeklySeries = weeklySeries,
            monthlySeries = monthlySeries,
            yearlySeries = yearlySeries,
            recentStudentEntries = recentStudentEntries,
            peakPeriodOfDay = peakPeriod,
            peakDayKey = peakDay?.key.orEmpty(),
            peakDayEntries = peakDay?.value ?: 0,
            peakMonthKey = peakMonth?.key.orEmpty(),
            peakMonthEntries = peakMonth?.value ?: 0,
            mostActiveProfiles = mostActive,
            leastActiveProfiles = leastActive,
            admReport = admReport,
            profReport = profReport,
            alunoReport = alunoReport,
            generatedAtMillis = nowMillis
        )
    }

    fun buildRoleReportData(
        role: AppUserRole,
        roleUsers: List<UserProfile>,
        allSessions: List<AnalyticsSessionRecord>,
        timeZone: TimeZone = TimeZone.getTimeZone("Europe/Lisbon")
    ): RoleReportData {
        val usersByUid = roleUsers.associateBy { it.id }
        val roleSessions = allSessions.filter { it.uid in usersByUid.keys }

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US).apply { this.timeZone = timeZone }
        val yearFmt = SimpleDateFormat("yyyy", Locale.US).apply { this.timeZone = timeZone }
        val hhmmFmt = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        val dateTimeFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).apply { this.timeZone = timeZone }

        val hourly = buildHourlyDistribution(roleSessions, timeZone)
        val daily = buildSeriesRows(
            sessions = roleSessions,
            keyExtractor = { it.dateKey.ifBlank { dayFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 24
        )
        val weekly = buildSeriesRows(
            sessions = roleSessions,
            keyExtractor = { weekKeyFor(it.startedAtMillis, timeZone) },
            hhmmFmt = hhmmFmt,
            maxRows = 16
        )
        val monthly = buildSeriesRows(
            sessions = roleSessions,
            keyExtractor = { it.monthKey.ifBlank { monthFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 12
        )
        val yearly = buildSeriesRows(
            sessions = roleSessions,
            keyExtractor = { it.yearKey.ifBlank { yearFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 8
        )

        val mappedEntries = roleSessions
            .sortedByDescending { it.startedAtMillis }
            .map { session ->
                val user = usersByUid[session.uid]
                val dateObj = Date(session.startedAtMillis)
                RoleEntryDetailRow(
                    sessionId = session.sessionId,
                    uid = session.uid,
                    userName = user?.name?.ifBlank { session.uid.take(8) } ?: session.uid.take(8),
                    role = role,
                    userLevel = if (role == AppUserRole.ALUNO) resolveStudentLevelCode(user) else role.name,
                    dateKey = session.dateKey.ifBlank { dayFmt.format(dateObj) },
                    exactTimeHHmm = hhmmFmt.format(dateObj),
                    exactDateTimeFormatted = dateTimeFmt.format(dateObj),
                    period = session.periodOfDay,
                    appOpenMinutes = session.appOpenMinutes.coerceAtLeast(0),
                    workoutMinutes = session.workoutMinutes.coerceAtLeast(0),
                    workoutsCompleted = session.workoutsCompleted.coerceAtLeast(0),
                    startedAtMillis = session.startedAtMillis
                )
            }

        val textSorted = mappedEntries.sortedWith(
            compareBy<RoleEntryDetailRow> { it.userName.lowercase(Locale.ROOT) }
                .thenByDescending { it.startedAtMillis }
        )

        val sessionsByUid = roleSessions.groupBy { it.uid }
        val usersStatus = roleUsers
            .map { user ->
                val list = sessionsByUid[user.id].orEmpty()
                val latest = list.maxOfOrNull { it.startedAtMillis } ?: 0L
                ReportUserStatusItem(
                    uid = user.id,
                    name = user.name.ifBlank { user.id.take(8) },
                    role = role,
                    studentLevel = user.nivelBase.ifBlank { user.studentLevel },
                    hasEntered = list.isNotEmpty(),
                    totalEntries = list.size,
                    totalAppOpenMinutes = list.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
                    totalWorkoutMinutes = list.sumOf { it.workoutMinutes.coerceAtLeast(0) },
                    lastEntryFormatted = if (latest > 0L) dateTimeFmt.format(Date(latest)) else "",
                    lastEntryMillis = latest
                )
            }
            .sortedWith(
                compareByDescending<ReportUserStatusItem> { it.hasEntered }
                    .thenBy { it.name.lowercase(Locale.ROOT) }
            )

        val enteredCount = usersStatus.count { it.hasEntered }
        val notEnteredCount = (usersStatus.size - enteredCount).coerceAtLeast(0)

        return RoleReportData(
            role = role,
            totalUsersCount = roleUsers.size,
            enteredUsersCount = enteredCount,
            notEnteredUsersCount = notEnteredCount,
            totalEntriesCount = roleSessions.size,
            totalAppOpenMinutes = roleSessions.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
            totalWorkoutMinutes = roleSessions.sumOf { it.workoutMinutes.coerceAtLeast(0) },
            hourlyDistribution = hourly,
            dailySeries = daily,
            weeklySeries = weekly,
            monthlySeries = monthly,
            yearlySeries = yearly,
            entryLogs = mappedEntries,
            textSortedEntries = textSorted,
            usersStatus = usersStatus
        )
    }

    fun buildUserDetailedReport(
        user: UserProfile,
        allSessions: List<AnalyticsSessionRecord>,
        workoutHistory: List<HistoryRecord>,
        allUsers: List<UserProfile> = emptyList(),
        anonymousAthleteLabel: String = "Atleta Anónimo",
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getTimeZone("Europe/Lisbon")
    ): UserDetailedReport {
        val userSessions = allSessions
            .filter { it.uid == user.id }
            .sortedBy { it.startedAtMillis }
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US).apply { this.timeZone = timeZone }
        val yearFmt = SimpleDateFormat("yyyy", Locale.US).apply { this.timeZone = timeZone }
        val mmOnlyFmt = SimpleDateFormat("MM", Locale.US).apply { this.timeZone = timeZone }
        val hhmmFmt = SimpleDateFormat("HH:mm", Locale.US).apply { this.timeZone = timeZone }
        val dateTimeFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).apply { this.timeZone = timeZone }

        val hourly = buildHourlyDistribution(userSessions, timeZone)
        val dailySeries = buildSeriesRows(
            sessions = userSessions,
            keyExtractor = { it.dateKey.ifBlank { dayFmt.format(Date(it.startedAtMillis)) } },
            hhmmFmt = hhmmFmt,
            maxRows = 24
        )
        val entryLogs = userSessions
            .sortedByDescending { it.startedAtMillis }
            .map { session ->
                val dateObj = Date(session.startedAtMillis)
                RoleEntryDetailRow(
                    sessionId = session.sessionId,
                    uid = user.id,
                    userName = user.name.ifBlank { user.id.take(8) },
                    role = user.appRole,
                    userLevel = if (user.appRole == AppUserRole.ALUNO) resolveStudentLevelCode(user) else user.appRole.name,
                    dateKey = session.dateKey.ifBlank { dayFmt.format(dateObj) },
                    exactTimeHHmm = hhmmFmt.format(dateObj),
                    exactDateTimeFormatted = dateTimeFmt.format(dateObj),
                    period = session.periodOfDay,
                    appOpenMinutes = session.appOpenMinutes.coerceAtLeast(0),
                    workoutMinutes = session.workoutMinutes.coerceAtLeast(0),
                    workoutsCompleted = session.workoutsCompleted.coerceAtLeast(0),
                    startedAtMillis = session.startedAtMillis
                )
            }

        val sortedHistory = workoutHistory.sortedByDescending { it.timestampMillis }
        val stats = if (sortedHistory.isEmpty()) {
            UserWorkoutStatsSummary()
        } else {
            val durations = sortedHistory.map { it.durationMinutes.coerceAtLeast(0) }
            val points = sortedHistory.map { it.pointsEarned.coerceAtLeast(0) }
            val activeDays = sortedHistory
                .map { dayFmt.format(Date(it.timestampMillis)) }
                .distinct()
                .size
                .coerceAtLeast(1)
            UserWorkoutStatsSummary(
                totalWorkouts = sortedHistory.size,
                maxDurationMinutes = durations.maxOrNull() ?: 0,
                minDurationMinutes = durations.minOrNull() ?: 0,
                avgDurationMinutes = durations.average(),
                maxPoints = points.maxOrNull() ?: 0,
                minPoints = points.minOrNull() ?: 0,
                avgPoints = points.average(),
                totalDurationMinutes = durations.sum(),
                totalPoints = points.sum(),
                activeDaysCount = activeDays,
                avgWorkoutsPerActiveDay = sortedHistory.size.toDouble() / activeDays.toDouble()
            )
        }

        // Posição no ranking semanal (apenas alunos/não-ADM)
        val rankPosition = if (user.appRole == AppUserRole.ADM || allUsers.isEmpty()) {
            null
        } else {
            CaliformRepository.buildLeaderboard(
                users = allUsers,
                currentUid = user.id,
                anonymousAthleteLabel = anonymousAthleteLabel
            ).firstOrNull { it.uid == user.id }?.rank
        }

        // Distribuição de treinos por período (Diário, Semana, Mês, Anual)
        val todayKey = dayFmt.format(Date(nowMillis))
        val sevenDaysAgoMillis = nowMillis - 7L * 24L * 60L * 60L * 1000L
        val currentMonthKey = monthFmt.format(Date(nowMillis))
        val currentYearKey = yearFmt.format(Date(nowMillis))

        val levelDistributionByPeriod = mutableMapOf<UserReportPeriodFilter, List<LevelDistributionBucket>>()
        val workoutsCountByPeriod = mutableMapOf<UserReportPeriodFilter, Int>()
        UserReportPeriodFilter.entries.forEach { periodFilter ->
            val filtered = sortedHistory.filter { rec ->
                val d = Date(rec.timestampMillis)
                when (periodFilter) {
                    UserReportPeriodFilter.DAILY -> dayFmt.format(d) == todayKey
                    UserReportPeriodFilter.WEEKLY -> rec.timestampMillis >= sevenDaysAgoMillis
                    UserReportPeriodFilter.MONTHLY -> monthFmt.format(d) == currentMonthKey
                    UserReportPeriodFilter.ANNUAL -> yearFmt.format(d) == currentYearKey
                }
            }
            workoutsCountByPeriod[periodFilter] = filtered.size
            levelDistributionByPeriod[periodFilter] = buildWorkoutDifficultyBuckets(filtered)
        }

        // Anos e meses disponíveis para filtros de barras S T Q Q S S D
        val yearsSet = (
            sortedHistory.map { yearFmt.format(Date(it.timestampMillis)) } +
                userSessions.map { it.yearKey.ifBlank { yearFmt.format(Date(it.startedAtMillis)) } }
            ).filter { it.isNotBlank() }.distinct().sortedDescending()
        val monthsSet = (
            sortedHistory.map { mmOnlyFmt.format(Date(it.timestampMillis)) } +
                userSessions.map { s ->
                    val mk = s.monthKey.ifBlank { monthFmt.format(Date(s.startedAtMillis)) }
                    mk.substringAfter('-', mk)
                }
            ).filter { it.isNotBlank() }.distinct().sorted()

        val weekdayBarsByFilter = mutableMapOf<String, List<WeekdayWorkoutBar>>()
        val yearCandidates = listOf("ALL") + yearsSet
        val monthCandidates = listOf("ALL") + monthsSet
        yearCandidates.forEach { y ->
            monthCandidates.forEach { m ->
                weekdayBarsByFilter["$y|$m"] = buildWeekdayWorkoutBars(
                    history = sortedHistory,
                    sessions = userSessions,
                    yearFilter = y,
                    monthFilter = m,
                    yearFmt = yearFmt,
                    mmOnlyFmt = mmOnlyFmt,
                    timeZone = timeZone
                )
            }
        }

        val detailTableByPeriod = mapOf(
            UserTablePeriodFilter.WEEKLY to buildWeeklyDetailTable(sortedHistory, userSessions, timeZone),
            UserTablePeriodFilter.MONTHLY to buildGroupedDetailTable(
                history = sortedHistory,
                sessions = userSessions,
                historyKey = { monthFmt.format(Date(it.timestampMillis)) },
                sessionKey = { it.monthKey.ifBlank { monthFmt.format(Date(it.startedAtMillis)) } }
            ),
            UserTablePeriodFilter.ANNUAL to buildGroupedDetailTable(
                history = sortedHistory,
                sessions = userSessions,
                historyKey = { yearFmt.format(Date(it.timestampMillis)) },
                sessionKey = { it.yearKey.ifBlank { yearFmt.format(Date(it.startedAtMillis)) } }
            )
        )

        return UserDetailedReport(
            user = user,
            rankPosition = rankPosition,
            hasEntered = userSessions.isNotEmpty(),
            totalEntries = userSessions.size,
            totalAppOpenMinutes = userSessions.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
            totalWorkoutMinutes = userSessions.sumOf { it.workoutMinutes.coerceAtLeast(0) },
            hourlyDistribution = hourly,
            dailySeries = dailySeries,
            entryLogs = entryLogs,
            workoutHistory = sortedHistory,
            workoutStats = stats,
            levelDistributionByPeriod = levelDistributionByPeriod,
            workoutsCountByPeriod = workoutsCountByPeriod,
            availableYears = yearsSet,
            availableMonths = monthsSet,
            weekdayBarsByFilter = weekdayBarsByFilter,
            detailTableByPeriod = detailTableByPeriod
        )
    }

    private fun buildWorkoutDifficultyBuckets(records: List<HistoryRecord>): List<LevelDistributionBucket> {
        val total = records.size
        val counts = records.groupingBy { it.difficulty }.eachCount()
        val ordered = listOf(
            "I" to DifficultyLevel.BEGINNER,
            "M" to DifficultyLevel.INTERMEDIATE,
            "A" to DifficultyLevel.ADVANCED
        )
        return ordered.map { (code, diff) ->
            val count = counts[diff] ?: 0
            val pct = if (total == 0) 0f else (count * 100f) / total.toFloat()
            LevelDistributionBucket(
                levelCode = code,
                difficulty = diff,
                count = count,
                percentage = pct
            )
        }
    }

    private fun mondayZeroDayIndex(timestampMillis: Long, timeZone: TimeZone): Int {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    private fun buildWeekdayWorkoutBars(
        history: List<HistoryRecord>,
        sessions: List<AnalyticsSessionRecord>,
        yearFilter: String,
        monthFilter: String,
        yearFmt: SimpleDateFormat,
        mmOnlyFmt: SimpleDateFormat,
        timeZone: TimeZone
    ): List<WeekdayWorkoutBar> {
        val labels = listOf("S", "T", "Q", "Q", "S", "S", "D")
        val filteredHistory = history.filter { rec ->
            val d = Date(rec.timestampMillis)
            val yMatch = yearFilter == "ALL" || yearFmt.format(d) == yearFilter
            val mMatch = monthFilter == "ALL" || mmOnlyFmt.format(d) == monthFilter
            yMatch && mMatch
        }
        val filteredSessions = sessions.filter { ses ->
            val d = Date(ses.startedAtMillis)
            val yVal = ses.yearKey.ifBlank { yearFmt.format(d) }
            val mVal = ses.monthKey.substringAfter('-', "").ifBlank { mmOnlyFmt.format(d) }
            val yMatch = yearFilter == "ALL" || yVal == yearFilter
            val mMatch = monthFilter == "ALL" || mVal == monthFilter
            yMatch && mMatch
        }

        val histByDay = filteredHistory.groupBy { mondayZeroDayIndex(it.timestampMillis, timeZone) }
        val sesByDay = filteredSessions.groupBy { mondayZeroDayIndex(it.startedAtMillis, timeZone) }

        return (0..6).map { dayIdx ->
            val dayHistory = histByDay[dayIdx].orEmpty()
            val daySessions = sesByDay[dayIdx].orEmpty()
            val histMinutes = dayHistory.sumOf { it.durationMinutes.coerceAtLeast(0) }
            val sessionWorkoutMinutes = daySessions.sumOf { it.workoutMinutes.coerceAtLeast(0) }
            val resolvedMinutes = if (dayHistory.isNotEmpty()) histMinutes else sessionWorkoutMinutes
            val resolvedCount = if (dayHistory.isNotEmpty()) dayHistory.size else daySessions.sumOf { it.workoutsCompleted.coerceAtLeast(0) }
            WeekdayWorkoutBar(
                dayIndexMon0 = dayIdx,
                shortLabel = labels[dayIdx],
                totalMinutes = resolvedMinutes,
                workoutCount = resolvedCount,
                entriesCount = daySessions.size,
                appOpenMinutes = daySessions.sumOf { it.appOpenMinutes.coerceAtLeast(0) }
            )
        }
    }

    private fun buildWeeklyDetailTable(
        history: List<HistoryRecord>,
        sessions: List<AnalyticsSessionRecord>,
        timeZone: TimeZone
    ): List<UserDetailTableRow> {
        val labels = listOf("S", "T", "Q", "Q", "S", "S", "D")
        val histByDay = history.groupBy { mondayZeroDayIndex(it.timestampMillis, timeZone) }
        val sesByDay = sessions.groupBy { mondayZeroDayIndex(it.startedAtMillis, timeZone) }
        return (0..6).map { dayIdx ->
            val dayHist = histByDay[dayIdx].orEmpty()
            val daySes = sesByDay[dayIdx].orEmpty()
            UserDetailTableRow(
                periodLabel = labels[dayIdx],
                workoutsCount = dayHist.size,
                workoutMinutes = if (dayHist.isNotEmpty()) {
                    dayHist.sumOf { it.durationMinutes.coerceAtLeast(0) }
                } else {
                    daySes.sumOf { it.workoutMinutes.coerceAtLeast(0) }
                },
                beginnerCount = dayHist.count { it.difficulty == DifficultyLevel.BEGINNER },
                intermediateCount = dayHist.count { it.difficulty == DifficultyLevel.INTERMEDIATE },
                advancedCount = dayHist.count { it.difficulty == DifficultyLevel.ADVANCED },
                entriesCount = daySes.size,
                pointsEarned = dayHist.sumOf { it.pointsEarned.coerceAtLeast(0) },
                appOpenMinutes = daySes.sumOf { it.appOpenMinutes.coerceAtLeast(0) }
            )
        }
    }

    private fun buildGroupedDetailTable(
        history: List<HistoryRecord>,
        sessions: List<AnalyticsSessionRecord>,
        historyKey: (HistoryRecord) -> String,
        sessionKey: (AnalyticsSessionRecord) -> String
    ): List<UserDetailTableRow> {
        val histGrouped = history.groupBy(historyKey)
        val sesGrouped = sessions.groupBy(sessionKey)
        val keys = (histGrouped.keys + sesGrouped.keys)
            .filter { it.isNotBlank() }
            .distinct()
            .sortedDescending()
        return keys.map { key ->
            val hList = histGrouped[key].orEmpty()
            val sList = sesGrouped[key].orEmpty()
            UserDetailTableRow(
                periodLabel = key,
                workoutsCount = hList.size,
                workoutMinutes = if (hList.isNotEmpty()) {
                    hList.sumOf { it.durationMinutes.coerceAtLeast(0) }
                } else {
                    sList.sumOf { it.workoutMinutes.coerceAtLeast(0) }
                },
                beginnerCount = hList.count { it.difficulty == DifficultyLevel.BEGINNER },
                intermediateCount = hList.count { it.difficulty == DifficultyLevel.INTERMEDIATE },
                advancedCount = hList.count { it.difficulty == DifficultyLevel.ADVANCED },
                entriesCount = sList.size,
                pointsEarned = hList.sumOf { it.pointsEarned.coerceAtLeast(0) },
                appOpenMinutes = sList.sumOf { it.appOpenMinutes.coerceAtLeast(0) }
            )
        }
    }

    private fun weekKeyFor(timestampMillis: Long, timeZone: TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = timestampMillis
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val weekStr = cal.get(Calendar.WEEK_OF_YEAR).toString().padStart(2, '0')
        return "${cal.weekYear}-W$weekStr"
    }

    fun resolveStudentDifficulty(user: UserProfile?): DifficultyLevel {
        if (user == null) return DifficultyLevel.BEGINNER
        val combined = "${user.nivelBase} ${user.studentLevel}".lowercase(Locale.ROOT)
        return when {
            "avan" in combined || "advanc" in combined || "просун" in combined || "продвин" in combined ->
                DifficultyLevel.ADVANCED
            "interm" in combined || "méd" in combined || "medio" in combined || "серед" in combined || "средн" in combined ->
                DifficultyLevel.INTERMEDIATE
            else -> DifficultyLevel.BEGINNER
        }
    }

    private fun resolveStudentLevelCode(user: UserProfile?): String = when (resolveStudentDifficulty(user)) {
        DifficultyLevel.BEGINNER -> "I"
        DifficultyLevel.INTERMEDIATE -> "M"
        DifficultyLevel.ADVANCED -> "A"
    }

    private fun buildLevelDistribution(studentUsers: List<UserProfile>): List<LevelDistributionBucket> {
        val total = studentUsers.size
        val counts = studentUsers.groupingBy { resolveStudentDifficulty(it) }.eachCount()
        val ordered = listOf(
            "I" to DifficultyLevel.BEGINNER,
            "M" to DifficultyLevel.INTERMEDIATE,
            "A" to DifficultyLevel.ADVANCED
        )
        return ordered.map { (code, diff) ->
            val count = counts[diff] ?: 0
            val pct = if (total == 0) 0f else (count * 100f) / total.toFloat()
            LevelDistributionBucket(
                levelCode = code,
                difficulty = diff,
                count = count,
                percentage = pct
            )
        }
    }

    private fun buildGenderDistribution(studentUsers: List<UserProfile>): List<GenderDistributionBucket> {
        val total = studentUsers.size
        val mapped = studentUsers.groupingBy { user ->
            when (user.genero.trim().lowercase(Locale.ROOT)) {
                "masculino", "male", "hombre", "homme", "чоловіча", "мужской" -> "MASCULINO"
                "feminino", "female", "mujer", "femme", "жіноча", "женский" -> "FEMININO"
                "outro", "other", "otro", "autre", "інше", "другой" -> "OUTRO"
                else -> "NAO_DEFINIDO"
            }
        }.eachCount()
        val order = listOf("MASCULINO", "FEMININO", "OUTRO", "NAO_DEFINIDO")
        return order.map { code ->
            val count = mapped[code] ?: 0
            val pct = if (total == 0) 0f else (count * 100f) / total.toFloat()
            GenderDistributionBucket(
                genderCode = code,
                count = count,
                percentage = pct
            )
        }
    }

    private fun buildAgeDistribution(studentUsers: List<UserProfile>): List<AgeDistributionBucket> {
        val withAge = studentUsers.filter { it.idade > 0 }
        val total = withAge.size
        val ranges = listOf("<16", "16-18", "19-25", "26-35", "36+")
        val grouped = withAge.groupingBy { user ->
            when {
                user.idade < 16 -> "<16"
                user.idade <= 18 -> "16-18"
                user.idade <= 25 -> "19-25"
                user.idade <= 35 -> "26-35"
                else -> "36+"
            }
        }.eachCount()
        return ranges.map { label ->
            val count = grouped[label] ?: 0
            val pct = if (total == 0) 0f else (count * 100f) / total.toFloat()
            AgeDistributionBucket(
                rangeLabel = label,
                count = count,
                percentage = pct
            )
        }
    }

    private fun buildWeeklyPlanDistribution(
        studentUsers: List<UserProfile>,
        weekSessions: List<AnalyticsSessionRecord>
    ): List<WeeklyPlanDemotivationBucket> {
        val weekWorkoutsByUid = weekSessions
            .groupBy { it.uid }
            .mapValues { (_, list) -> list.sumOf { it.workoutsCompleted.coerceAtLeast(0) } }

        return WeeklyPlanOption.entries.map { option ->
            val inPlan = studentUsers.filter { WeeklyPlanOption.fromRawOrNull(it.planoSemanal) == option }
            val adhering = inPlan.count { u ->
                (weekWorkoutsByUid[u.id] ?: 0) >= option.targetWorkoutsPerWeek
            }
            val demotivated = (inPlan.size - adhering).coerceAtLeast(0)
            WeeklyPlanDemotivationBucket(
                planCode = option.code,
                targetPerWeek = option.targetWorkoutsPerWeek,
                totalUsersInPlan = inPlan.size,
                adheringUsersCount = adhering,
                demotivatedUsersCount = demotivated
            )
        }
    }

    private fun buildHourlyDistribution(
        sessions: List<AnalyticsSessionRecord>,
        timeZone: TimeZone
    ): List<HourlyActivityBucket> {
        val grouped = sessions.groupBy { session ->
            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = session.startedAtMillis }
            cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
        }
        return (0..23).map { hour ->
            val list = grouped[hour].orEmpty()
            HourlyActivityBucket(
                hour = hour,
                hourLabel = String.format(Locale.US, "%02d:00", hour),
                entries = list.size,
                appOpenMinutes = list.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
                workoutMinutes = list.sumOf { it.workoutMinutes.coerceAtLeast(0) }
            )
        }
    }

    /**
     * Garante ordenação cronológica estrita (do mais antigo para o mais recente) sem trocas nem inversões de eixo.
     */
    private fun buildSeriesRows(
        sessions: List<AnalyticsSessionRecord>,
        keyExtractor: (AnalyticsSessionRecord) -> String,
        hhmmFmt: SimpleDateFormat,
        maxRows: Int
    ): List<PeriodSeriesRow> {
        if (sessions.isEmpty()) return emptyList()
        return sessions
            .groupBy(keyExtractor)
            .entries
            .map { (key, list) ->
                val minMillis = list.minOf { it.startedAtMillis }
                val latestOrPeak = list.maxWithOrNull(
                    compareBy<AnalyticsSessionRecord> { it.workoutMinutes }
                        .thenBy { it.startedAtMillis }
                )
                PeriodSeriesRow(
                    keyLabel = key,
                    entries = list.size,
                    appOpenMinutes = list.sumOf { it.appOpenMinutes.coerceAtLeast(0) },
                    workoutMinutes = list.sumOf { it.workoutMinutes.coerceAtLeast(0) },
                    exactPeakTimeLabel = latestOrPeak?.let { hhmmFmt.format(Date(it.startedAtMillis)) }.orEmpty(),
                    sortOrderMillis = minMillis
                )
            }
            .sortedWith(
                compareBy<PeriodSeriesRow> { it.sortOrderMillis }
                    .thenBy { it.keyLabel }
            )
            .takeLast(maxRows)
    }

    fun formatStructuredReportBlock(
        snapshot: AdminReportsSnapshot,
        language: AppLanguage
    ): String {
        fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v)
        val levelsTable = snapshot.levelDistribution.joinToString("\n") { b ->
            "| ${b.levelCode} (${b.difficulty.displayName}) | students=${b.count} | pct=${fmt2(b.percentage.toDouble())}% |"
        }
        val periodsTable = snapshot.periodBreakdown.joinToString("\n") { b ->
            "| ${b.period.shortCode} (${b.period.firestoreValue}) | entries=${b.entries} | appOpenMin=${b.appOpenMinutes} | workoutMin=${b.workoutMinutes} |"
        }
        val activeHoursTable = snapshot.hourlyDistribution.filter { it.entries > 0 }.let { nonZero ->
            if (nonZero.isEmpty()) "| NONE | 0 | 0 | 0 |"
            else nonZero.joinToString("\n") { h ->
                "| ${h.hourLabel} | entries=${h.entries} | appOpenMin=${h.appOpenMinutes} | workoutMin=${h.workoutMinutes} |"
            }
        }
        val dailyTable = if (snapshot.dailySeries.isEmpty()) {
            "| NONE | 0 | 0 | 0 |"
        } else {
            snapshot.dailySeries.joinToString("\n") { row ->
                "| ${row.keyLabel} | entries=${row.entries} | appOpenMin=${row.appOpenMinutes} | workoutMin=${row.workoutMinutes} | peakHHmm=${row.exactPeakTimeLabel} |"
            }
        }
        val recentEntriesTable = if (snapshot.recentStudentEntries.isEmpty()) {
            "| NONE |"
        } else {
            snapshot.recentStudentEntries.take(20).joinToString("\n") { r ->
                "| ${r.exactDateTimeFormatted} (${r.exactTimeHHmm}) | ${r.studentName} | level=${r.studentLevel} | period=${r.period.shortCode} | appOpenMin=${r.appOpenMinutes} | workoutMin=${r.workoutMinutes} |"
            }
        }
        val mostActiveRows = if (snapshot.mostActiveProfiles.isEmpty()) {
            "| NONE | 0 | 0 | 0 |"
        } else {
            snapshot.mostActiveProfiles.joinToString("\n") { p ->
                "| ${p.name} (${p.level}) | workouts=${p.totalWorkouts} | workoutMin=${p.workoutMinutes} | appOpenMin=${p.appOpenMinutes} |"
            }
        }
        val leastActiveRows = if (snapshot.leastActiveProfiles.isEmpty()) {
            "| NONE | 0 | 0 | 0 |"
        } else {
            snapshot.leastActiveProfiles.joinToString("\n") { p ->
                "| ${p.name} (${p.level}) | workouts=${p.totalWorkouts} | workoutMin=${p.workoutMinutes} | appOpenMin=${p.appOpenMinutes} |"
            }
        }

        val genderTable = snapshot.genderDistribution.joinToString("\n") { g ->
            "| ${g.genderCode} | students=${g.count} | pct=${fmt2(g.percentage.toDouble())}% |"
        }
        val ageTable = snapshot.ageDistribution.joinToString("\n") { a ->
            "| ${a.rangeLabel} | students=${a.count} | pct=${fmt2(a.percentage.toDouble())}% |"
        }
        val weeklyPlanTable = snapshot.weeklyPlanDistribution.joinToString("\n") { p ->
            "| ${p.planCode} | total=${p.totalUsersInPlan} | adhering=${p.adheringUsersCount} | demotivated=${p.demotivatedUsersCount} |"
        }

        return """
            REPORT_LANGUAGE: ${language.nativeName} (${language.code})
            STUDENT_ONLY_SCOPE: Only ALUNO accounts included; ADM and Professor excluded (excludedUsers=${snapshot.excludedNonStudentUsersCount}, excludedSessions=${snapshot.excludedNonStudentSessionsCount}).
            STRUCTURED_ANALYTICS_SUMMARY (ONLY AUTHORIZED DATA SOURCE):
            totalStudentsCount=${snapshot.totalStudentsCount}
            activeStudentsLast7Days=${snapshot.activeUsersLast7Days}
            totalStudentSessionsRecorded=${snapshot.totalSessions}
            entriesToday=${snapshot.todayEntries}
            entriesLast7Days=${snapshot.weekEntries}
            entriesCurrentMonth=${snapshot.monthEntries}
            entriesCurrentYear=${snapshot.yearEntries}
            avgDailyEntries=${fmt2(snapshot.avgDailyEntries)}
            avgWeeklyEntries=${fmt2(snapshot.avgWeeklyEntries)}
            avgYearlyEntries=${fmt2(snapshot.avgYearlyEntries)}
            totalAppOpenMinutes=${snapshot.totalAppOpenMinutes}
            totalWorkoutMinutes=${snapshot.totalWorkoutMinutes}
            totalWorkoutsCompletedInSessions=${snapshot.totalWorkoutsInSessions}
            avgAppOpenMinutesPerSession=${fmt2(snapshot.avgAppOpenMinutesPerSession)}
            avgWorkoutMinutesPerSession=${fmt2(snapshot.avgWorkoutMinutesPerSession)}
            peakPeriodOfDay=${snapshot.peakPeriodOfDay?.let { "${it.shortCode}:${it.firestoreValue}" } ?: "NONE"}
            peakDay=${snapshot.peakDayKey.ifBlank { "NONE" }} (entries=${snapshot.peakDayEntries})
            peakMonth=${snapshot.peakMonthKey.ifBlank { "NONE" }} (entries=${snapshot.peakMonthEntries})

            STUDENT_LEVEL_DISTRIBUTION (I/M/A):
            $levelsTable

            STUDENT_GENDER_DISTRIBUTION:
            $genderTable

            STUDENT_AGE_DISTRIBUTION:
            $ageTable

            WEEKLY_PLAN_AND_DEMOTIVATION (1t/s..5t/s):
            $weeklyPlanTable

            TIME_OF_DAY_BREAKDOWN (M/T/FT/N):
            $periodsTable

            HOURLY_ACTIVITY_DISTRIBUTION:
            $activeHoursTable

            DAILY_EVOLUTION_SERIES:
            $dailyTable

            RECENT_EXACT_STUDENT_ENTRIES:
            $recentEntriesTable

            MOST_ACTIVE_STUDENT_PROFILES:
            $mostActiveRows

            LEAST_ACTIVE_STUDENT_PROFILES:
            $leastActiveRows
        """.trimIndent()
    }
}
