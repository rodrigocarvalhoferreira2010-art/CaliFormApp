package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.ReportGranularity
import com.example.caliform.model.ReportRoleTab
import com.example.caliform.model.ReportUserStatusItem
import com.example.caliform.model.RoleReportData
import com.example.caliform.model.UserActivityProfileSummary
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.ui.components.AdminChartPalette
import com.example.caliform.ui.components.AdminChartSlice
import com.example.caliform.ui.components.AdminChronologicalLineChartCard
import com.example.caliform.ui.components.AdminDonutChartCard
import com.example.caliform.ui.components.AdminEvolutionLineChartCard
import com.example.caliform.ui.components.AdminHourlyBarChartCard
import com.example.caliform.ui.components.AdminReportLegendCard
import com.example.caliform.ui.components.AdminTextSortedEntriesCard
import com.example.caliform.ui.components.AdminUserReportProfileDialog
import com.example.caliform.ui.components.periodShortLabel
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import java.util.Locale

@Composable
internal fun AdminReportsTab(
    snapshot: AdminReportsSnapshot,
    reportMessages: List<AdminReportMessage>,
    isReportAiTyping: Boolean,
    onRefreshReports: () -> Unit,
    onAskReportsAi: (String) -> Unit,
    onResetReportsAi: () -> Unit,
    onLoadUserDetailedReport: suspend (String) -> Result<UserDetailedReport>
) {
    val strings = LocalAppStrings.current
    var selectedRoleTab by remember { mutableStateOf(ReportRoleTab.ALUNO) }
    var questionInput by remember { mutableStateOf("") }
    var studentSearchQuery by remember { mutableStateOf("") }
    var selectedProfileUid by remember { mutableStateOf<String?>(null) }

    fun fmt2(value: Double): String = String.format(Locale.US, "%.2f", value)

    val scopeBadgeText = strings.adminReportsStudentsScopeFmt
        .replace("{students}", snapshot.totalStudentsCount.toString())
        .replace("{excluded}", snapshot.excludedNonStudentUsersCount.toString())

    val levelOrange = CaliThemeOrange
    val levelAmber = AdminChartPalette.AmberGold
    val levelRed = CaliThemeRed
    val periodBrightRed = CaliBrightRed
    val periodSkyBlue = AdminChartPalette.SkyBlue
    val mutedColor = CaliTextMuted

    val levelSlices = remember(snapshot.levelDistribution, strings, levelOrange, levelAmber, levelRed) {
        val codeOrder = listOf("I", "M", "A")
        codeOrder.map { code ->
            val count = snapshot.levelDistribution.firstOrNull { it.levelCode == code }?.count ?: 0
            val (label, color) = when (code) {
                "I" -> strings.levelBeginner to levelOrange
                "M" -> strings.levelIntermediate to levelAmber
                else -> strings.levelAdvanced to levelRed
            }
            AdminChartSlice(
                code = code,
                label = label,
                value = count,
                secondaryText = strings.adminFilterStudents,
                color = color
            )
        }
    }

    val periodSlices = remember(snapshot.periodBreakdown, strings, levelOrange, levelAmber, periodBrightRed, periodSkyBlue) {
        DayPeriod.entries.map { period ->
            val bucket = snapshot.periodBreakdown.firstOrNull { it.period == period }
            val color = when (period) {
                DayPeriod.MANHA -> levelAmber
                DayPeriod.TARDE -> levelOrange
                DayPeriod.FIM_DE_TARDE -> periodBrightRed
                DayPeriod.NOITE -> periodSkyBlue
            }
            val appOpen = bucket?.appOpenMinutes ?: 0
            val workout = bucket?.workoutMinutes ?: 0
            AdminChartSlice(
                code = period.shortCode,
                label = periodShortLabel(period, strings),
                value = bucket?.entries ?: 0,
                secondaryText = "${appOpen}m / ${workout}m",
                color = color
            )
        }
    }

    val genderSlices = remember(snapshot.genderDistribution, strings, levelOrange, levelAmber, periodSkyBlue, mutedColor) {
        snapshot.genderDistribution.map { bucket ->
            val (code, label, color) = when (bucket.genderCode) {
                "MASCULINO" -> Triple("M", strings.miniFichaGenderMale, periodSkyBlue)
                "FEMININO" -> Triple("F", strings.miniFichaGenderFemale, levelOrange)
                "OUTRO" -> Triple("O", strings.miniFichaGenderOther, levelAmber)
                else -> Triple("-", strings.adminReportsGenderUndefined, mutedColor)
            }
            AdminChartSlice(
                code = code,
                label = label,
                value = bucket.count,
                secondaryText = strings.adminFilterStudents,
                color = color
            )
        }
    }

    val ageSlices = remember(snapshot.ageDistribution, strings, levelOrange, levelAmber, levelRed, periodSkyBlue) {
        val colors = listOf(periodSkyBlue, AdminChartPalette.ActiveGreen, levelOrange, levelAmber, levelRed)
        snapshot.ageDistribution.mapIndexed { idx, bucket ->
            AdminChartSlice(
                code = bucket.rangeLabel,
                label = bucket.rangeLabel,
                value = bucket.count,
                secondaryText = strings.adminFilterStudents,
                color = colors[idx % colors.size]
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("admin_reports_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabeçalho principal dos Relatórios
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = CaliThemeOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.adminReportsTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                        Text(
                            text = strings.adminReportsSubtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRefreshReports,
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_reports_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.adminReportsRefreshBtn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onResetReportsAi,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("admin_reports_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            tint = CaliThemeRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.adminReportsResetAiBtn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    }
                }

                // 3 Sub-abas separadas por papel: ADM | PROF | ALUNO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_reports_role_subtabs"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoleSubTabButton(
                        label = "${strings.adminReportsSubtabAdm} (${snapshot.admReport.enteredUsersCount}/${snapshot.admReport.totalUsersCount})",
                        selected = selectedRoleTab == ReportRoleTab.ADM,
                        onClick = { selectedRoleTab = ReportRoleTab.ADM },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_reports_subtab_adm"
                    )
                    RoleSubTabButton(
                        label = "${strings.adminReportsSubtabProf} (${snapshot.profReport.enteredUsersCount}/${snapshot.profReport.totalUsersCount})",
                        selected = selectedRoleTab == ReportRoleTab.PROF,
                        onClick = { selectedRoleTab = ReportRoleTab.PROF },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_reports_subtab_prof"
                    )
                    RoleSubTabButton(
                        label = "${strings.adminReportsSubtabAluno} (${snapshot.alunoReport.enteredUsersCount}/${snapshot.alunoReport.totalUsersCount})",
                        selected = selectedRoleTab == ReportRoleTab.ALUNO,
                        onClick = { selectedRoleTab = ReportRoleTab.ALUNO },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_reports_subtab_aluno"
                    )
                }
            }
        }

        // Conteúdo isolado por Sub-aba: ordem vertical estrita (1. Gráfico/Tabela 24h -> 2. Legenda -> 3. Dados ordenados por texto)
        when (selectedRoleTab) {
            ReportRoleTab.ADM -> {
                SeparatedRoleReportSection(
                    roleReport = snapshot.admReport,
                    roleTitle = strings.adminReportsSubtabAdm,
                    strings = strings,
                    hourlyChartTag = "admin_reports_adm_hourly_chart",
                    lineChartTag = "admin_reports_adm_line_chart",
                    legendTag = "admin_reports_adm_legend",
                    textSortedTag = "admin_reports_adm_text_sorted",
                    onOpenUserProfile = { uid -> selectedProfileUid = uid }
                )
            }

            ReportRoleTab.PROF -> {
                SeparatedRoleReportSection(
                    roleReport = snapshot.profReport,
                    roleTitle = strings.adminReportsSubtabProf,
                    strings = strings,
                    hourlyChartTag = "admin_reports_prof_hourly_chart",
                    lineChartTag = "admin_reports_prof_line_chart",
                    legendTag = "admin_reports_prof_legend",
                    textSortedTag = "admin_reports_prof_text_sorted",
                    onOpenUserProfile = { uid -> selectedProfileUid = uid }
                )
            }

            ReportRoleTab.ALUNO -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliThemeOrange.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("admin_reports_students_scope_badge")
                ) {
                    Text(
                        text = scopeBadgeText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange
                    )
                }

                RoleEntrySummaryCard(
                    roleTitle = strings.adminReportsSubtabAluno,
                    roleReport = snapshot.alunoReport,
                    strings = strings
                )

                // 1. Gráfico/Tabela 24h (1h a 1h) + Linha Cronológica com horizontalScroll
                AdminHourlyBarChartCard(
                    hourlyBuckets = snapshot.alunoReport.hourlyDistribution,
                    strings = strings,
                    testTag = "admin_reports_hourly_chart"
                )

                AdminEvolutionLineChartCard(
                    snapshot = snapshot,
                    strings = strings
                )

                // 2. Legenda logo abaixo dos gráficos/tabela
                AdminReportLegendCard(
                    strings = strings,
                    testTag = "admin_reports_aluno_legend"
                )

                // 3. Dados ordenados por texto logo abaixo da legenda
                AdminTextSortedEntriesCard(
                    title = strings.adminReportsTextSortedTitle,
                    entries = snapshot.alunoReport.textSortedEntries,
                    emptyText = strings.adminReportsEmpty,
                    strings = strings,
                    onClickUser = { uid -> selectedProfileUid = uid },
                    testTag = "admin_reports_aluno_text_sorted"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_reports_kpi_grid"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportMetricTile(strings.adminReportsEntriesToday, snapshot.todayEntries.toString(), CaliThemeOrange, Modifier.weight(1f))
                        ReportMetricTile(strings.adminReportsEntriesWeek, snapshot.weekEntries.toString(), CaliThemeOrange, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportMetricTile(strings.adminReportsEntriesMonth, snapshot.monthEntries.toString(), CaliThemeRed, Modifier.weight(1f))
                        ReportMetricTile(strings.adminReportsEntriesYear, snapshot.yearEntries.toString(), CaliThemeRed, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportMetricTile(strings.adminReportsAvgDaily, fmt2(snapshot.avgDailyEntries), CaliTextPrimary, Modifier.weight(1f))
                        ReportMetricTile(strings.adminReportsAvgWeekly, fmt2(snapshot.avgWeeklyEntries), CaliTextPrimary, Modifier.weight(1f))
                        ReportMetricTile(strings.adminReportsAvgYearly, fmt2(snapshot.avgYearlyEntries), CaliTextPrimary, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportMetricTile(
                            label = strings.adminReportsAppOpenTime,
                            value = "${snapshot.totalAppOpenMinutes} min",
                            accent = CaliThemeOrange,
                            modifier = Modifier.weight(1f),
                            subValue = "${strings.adminReportsAvgSession}: ${fmt2(snapshot.avgAppOpenMinutesPerSession)} min"
                        )
                        ReportMetricTile(
                            label = strings.adminReportsWorkoutTime,
                            value = "${snapshot.totalWorkoutMinutes} min",
                            accent = CaliThemeRed,
                            modifier = Modifier.weight(1f),
                            subValue = "${strings.adminReportsAvgSession}: ${fmt2(snapshot.avgWorkoutMinutesPerSession)} min"
                        )
                    }
                }

                AdminDonutChartCard(
                    title = strings.adminReportsLevelsChartTitle,
                    subtitle = strings.adminReportsLevelsChartSub,
                    slices = levelSlices,
                    centerValue = snapshot.totalStudentsCount.toString(),
                    centerLabel = strings.adminFilterStudents,
                    emptyText = strings.adminReportsEmpty,
                    testTag = "admin_reports_levels_chart"
                )

                AdminDonutChartCard(
                    title = strings.adminReportsPeriodsChartTitle,
                    subtitle = strings.adminReportsPeriodsChartSub,
                    slices = periodSlices,
                    centerValue = snapshot.totalSessions.toString(),
                    centerLabel = strings.adminReportsLegendEntries,
                    emptyText = strings.adminReportsEmpty,
                    testTag = "admin_reports_periods_chart"
                )

                AdminDonutChartCard(
                    title = strings.adminReportsGenderChartTitle,
                    subtitle = strings.adminReportsGenderChartSub,
                    slices = genderSlices,
                    centerValue = snapshot.totalStudentsCount.toString(),
                    centerLabel = strings.adminFilterStudents,
                    emptyText = strings.adminReportsEmpty,
                    testTag = "admin_reports_gender_chart"
                )

                AdminDonutChartCard(
                    title = strings.adminReportsAgeChartTitle,
                    subtitle = strings.adminReportsAgeChartSub,
                    slices = ageSlices,
                    centerValue = snapshot.ageDistribution.sumOf { it.count }.toString(),
                    centerLabel = strings.adminFilterStudents,
                    emptyText = strings.adminReportsEmpty,
                    testTag = "admin_reports_age_chart"
                )

                WeeklyPlanDemotivationCard(
                    buckets = snapshot.weeklyPlanDistribution,
                    strings = strings
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.adminReportsPeakSectionTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                        }
                        val peakPeriodLabel = snapshot.peakPeriodOfDay?.let { periodShortLabel(it, strings) } ?: "N/A"
                        Text(
                            text = "${strings.adminReportsPeakPeriod}: $peakPeriodLabel",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange
                        )
                        Text(
                            text = "${strings.adminReportsPeakDay}: ${snapshot.peakDayKey.ifBlank { "N/A" }} (${snapshot.peakDayEntries})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextPrimary
                        )
                        Text(
                            text = "${strings.adminReportsPeakMonth}: ${snapshot.peakMonthKey.ifBlank { "N/A" }} (${snapshot.peakMonthEntries})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextPrimary
                        )
                    }
                }

                ProfileActivityCard(
                    title = strings.adminReportsMostActiveTitle,
                    profiles = snapshot.mostActiveProfiles,
                    accentColor = CaliThemeOrange,
                    workoutsUnit = strings.adminReportsWorkoutsUnit,
                    onClickProfile = { uid -> selectedProfileUid = uid }
                )
                ProfileActivityCard(
                    title = strings.adminReportsLeastActiveTitle,
                    profiles = snapshot.leastActiveProfiles,
                    accentColor = CaliThemeRed,
                    workoutsUnit = strings.adminReportsWorkoutsUnit,
                    onClickProfile = { uid -> selectedProfileUid = uid }
                )

                // IA Analista Administrativa Isolada
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliThemeOrange.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = strings.adminReportsAiTitle,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CaliTextPrimary
                                )
                                Text(
                                    text = strings.adminReportsAiSubtitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextSecondary
                                )
                            }
                        }

                        val quickQuestions = listOf(
                            strings.adminReportsAiQuickToday,
                            strings.adminReportsAiQuickPeaks,
                            strings.adminReportsAiQuickActive,
                            strings.adminReportsAiQuickTimeSplit
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickQuestions.forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CaliSurfaceElevated)
                                        .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                                        .clickable { questionInput = preset }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextPrimary
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_reports_messages_list"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            reportMessages.forEach { msg ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (msg.isFromAi) CaliSurfaceDark else CaliSurfaceElevated)
                                        .border(
                                            1.dp,
                                            if (msg.isFromAi) CaliThemeOrange.copy(alpha = 0.4f) else CaliBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (msg.isFromAi) "${strings.adminReportsAiTitle} • ${msg.timestamp}" else msg.timestamp,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (msg.isFromAi) CaliThemeOrange else CaliTextSecondary
                                        )
                                        Text(
                                            text = msg.text,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = if (msg.isFromAi) FontFamily.Monospace else FontFamily.Default,
                                            color = CaliTextPrimary
                                        )
                                    }
                                }
                            }

                            if (isReportAiTyping) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = CaliThemeOrange,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.coachPreparingText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = questionInput,
                                onValueChange = { questionInput = it },
                                placeholder = {
                                    Text(
                                        text = strings.adminReportsAiHint,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextMuted
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CaliThemeOrange,
                                    unfocusedBorderColor = CaliBorder,
                                    focusedTextColor = CaliTextPrimary,
                                    unfocusedTextColor = CaliTextPrimary,
                                    focusedContainerColor = CaliSurfaceDark,
                                    unfocusedContainerColor = CaliSurfaceDark
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_reports_input")
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    val q = questionInput.trim()
                                    if (q.isNotEmpty()) {
                                        onAskReportsAi(q)
                                        questionInput = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CaliThemeRed)
                                    .testTag("admin_reports_ask_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = strings.adminReportsAiSendDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // No fundo da sub-aba ALUNO: Lista dos Alunos que Entraram com barra de pesquisa
                EnteredStudentsSearchCard(
                    enteredStudents = snapshot.alunoReport.usersStatus.filter { it.hasEntered },
                    searchQuery = studentSearchQuery,
                    onSearchQueryChange = { studentSearchQuery = it },
                    strings = strings,
                    onOpenUserProfile = { uid -> selectedProfileUid = uid }
                )
            }
        }

        // Blocos / Colunas separados por papel (ADM | PROF | ALUNO) em Verde (entrou) / Vermelho (não entrou)
        RoleStatusColumnsSection(
            admUsers = snapshot.admReport.usersStatus,
            profUsers = snapshot.profReport.usersStatus,
            alunoUsers = snapshot.alunoReport.usersStatus,
            strings = strings,
            onOpenUserProfile = { uid -> selectedProfileUid = uid }
        )
    }

    if (selectedProfileUid != null) {
        AdminUserReportProfileDialog(
            targetUid = selectedProfileUid!!,
            strings = strings,
            onLoadUserDetailedReport = onLoadUserDetailedReport,
            onDismiss = { selectedProfileUid = null }
        )
    }
}

@Composable
private fun RoleSubTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CaliThemeRed else CaliSurfaceElevated)
            .border(1.dp, if (selected) CaliThemeRed else CaliBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (selected) Color.White else CaliTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoleEntrySummaryCard(
    roleTitle: String,
    roleReport: RoleReportData,
    strings: AppStrings
) {
    val summaryText = strings.adminReportsUsersEnteredSummaryFmt
        .replace("{entered}", roleReport.enteredUsersCount.toString())
        .replace("{notEntered}", roleReport.notEnteredUsersCount.toString())
        .replace("{total}", roleReport.totalUsersCount.toString())

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("admin_reports_role_summary_${roleReport.role.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${strings.adminReportsWhoEnteredTitle} • $roleTitle",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextPrimary
            )
            Text(
                text = summaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CaliThemeOrange
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportMetricTile(
                    label = strings.adminReportsLegendEntries,
                    value = roleReport.totalEntriesCount.toString(),
                    accent = CaliThemeOrange,
                    modifier = Modifier.weight(1f)
                )
                ReportMetricTile(
                    label = strings.adminReportsLegendAppOpen,
                    value = "${roleReport.totalAppOpenMinutes}m",
                    accent = CaliTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                ReportMetricTile(
                    label = strings.adminReportsLegendWorkout,
                    value = "${roleReport.totalWorkoutMinutes}m",
                    accent = CaliThemeRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SeparatedRoleReportSection(
    roleReport: RoleReportData,
    roleTitle: String,
    strings: AppStrings,
    hourlyChartTag: String,
    lineChartTag: String,
    legendTag: String,
    textSortedTag: String,
    onOpenUserProfile: (String) -> Unit
) {
    var granularity by remember(roleReport.role) { mutableStateOf(ReportGranularity.DAILY) }
    val series = remember(roleReport, granularity) {
        when (granularity) {
            ReportGranularity.DAILY -> roleReport.dailySeries
            ReportGranularity.WEEKLY -> roleReport.weeklySeries
            ReportGranularity.MONTHLY -> roleReport.monthlySeries
            ReportGranularity.YEARLY -> roleReport.yearlySeries
        }
    }
    val granularityOptions = remember(strings) {
        listOf(
            ReportGranularity.DAILY to strings.adminReportsGranularityDaily,
            ReportGranularity.WEEKLY to strings.adminReportsGranularityWeekly,
            ReportGranularity.MONTHLY to strings.adminReportsGranularityMonthly,
            ReportGranularity.YEARLY to strings.adminReportsGranularityYearly
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RoleEntrySummaryCard(
            roleTitle = roleTitle,
            roleReport = roleReport,
            strings = strings
        )

        // 1. Primeiro: Gráfico/Tabela 24h (1h a 1h) + Linha Cronológica com horizontalScroll
        AdminHourlyBarChartCard(
            hourlyBuckets = roleReport.hourlyDistribution,
            strings = strings,
            titleOverride = "${strings.adminReportsHourlyChartTitle} ($roleTitle)",
            subtitleOverride = "00:00 - 23:00 • $roleTitle",
            testTag = hourlyChartTag
        )

        AdminChronologicalLineChartCard(
            title = "${strings.adminReportsEvolutionChartTitle} ($roleTitle)",
            subtitle = strings.adminReportsEvolutionChartSub,
            series = series,
            strings = strings,
            granularityOptions = granularityOptions,
            selectedGranularity = granularity,
            onSelectGranularity = { granularity = it },
            testTag = lineChartTag
        )

        // 2. Segundo (abaixo do gráfico/tabela): Legenda
        AdminReportLegendCard(
            strings = strings,
            testTag = legendTag
        )

        // 3. Terceiro (abaixo da legenda): Dados ordenados por texto
        AdminTextSortedEntriesCard(
            title = "${strings.adminReportsTextSortedTitle} • $roleTitle",
            entries = roleReport.textSortedEntries,
            emptyText = strings.adminReportsEmpty,
            strings = strings,
            onClickUser = onOpenUserProfile,
            testTag = textSortedTag
        )
    }
}

@Composable
private fun EnteredStudentsSearchCard(
    enteredStudents: List<ReportUserStatusItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    strings: AppStrings,
    onOpenUserProfile: (String) -> Unit
) {
    val filtered = remember(enteredStudents, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            enteredStudents
        } else {
            enteredStudents.filter {
                it.name.lowercase(Locale.ROOT).contains(q) ||
                    it.studentLevel.lowercase(Locale.ROOT).contains(q)
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AdminChartPalette.ActiveGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .testTag("admin_reports_entered_students_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = null,
                    tint = AdminChartPalette.ActiveGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${strings.adminReportsEnteredStudentsTitle} (${enteredStudents.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = strings.searchDesc,
                        tint = CaliThemeOrange
                    )
                },
                placeholder = {
                    Text(
                        text = strings.adminReportsStudentSearchHint,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextMuted
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CaliThemeOrange,
                    unfocusedBorderColor = CaliBorder,
                    focusedTextColor = CaliTextPrimary,
                    unfocusedTextColor = CaliTextPrimary,
                    focusedContainerColor = CaliSurfaceDark,
                    unfocusedContainerColor = CaliSurfaceDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_reports_student_search_input")
            )

            if (filtered.isEmpty()) {
                Text(
                    text = strings.adminReportsEmpty,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                filtered.forEach { item ->
                    UserStatusInteractiveRow(
                        item = item,
                        strings = strings,
                        onClick = { onOpenUserProfile(item.uid) },
                        testTag = "admin_reports_entered_student_${item.uid}"
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleStatusColumnsSection(
    admUsers: List<ReportUserStatusItem>,
    profUsers: List<ReportUserStatusItem>,
    alunoUsers: List<ReportUserStatusItem>,
    strings: AppStrings,
    onOpenUserProfile: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("admin_reports_status_blocks")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.adminReportsStatusColumnsTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextPrimary
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useSideBySideColumns = maxWidth >= 600.dp
                if (useSideBySideColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabAdm,
                            users = admUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.weight(1f),
                            testTag = "admin_reports_status_col_adm"
                        )
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabProf,
                            users = profUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.weight(1f),
                            testTag = "admin_reports_status_col_prof"
                        )
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabAluno,
                            users = alunoUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.weight(1f),
                            testTag = "admin_reports_status_col_aluno"
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabAdm,
                            users = admUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_reports_status_col_adm"
                        )
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabProf,
                            users = profUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_reports_status_col_prof"
                        )
                        RoleStatusBlockCard(
                            title = strings.adminReportsSubtabAluno,
                            users = alunoUsers,
                            strings = strings,
                            onOpenUserProfile = onOpenUserProfile,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_reports_status_col_aluno"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleStatusBlockCard(
    title: String,
    users: List<ReportUserStatusItem>,
    strings: AppStrings,
    onOpenUserProfile: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CaliSurfaceDark)
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val enteredCount = users.count { it.hasEntered }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$title — (${users.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange
            )
            Text(
                text = "$enteredCount / ${users.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CaliTextSecondary
            )
        }

        if (users.isEmpty()) {
            Text(
                text = "-",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextMuted
            )
        } else {
            users.forEach { item ->
                UserStatusInteractiveRow(
                    item = item,
                    strings = strings,
                    onClick = { onOpenUserProfile(item.uid) },
                    testTag = "admin_reports_user_status_${item.uid}"
                )
            }
        }
    }
}

@Composable
private fun UserStatusInteractiveRow(
    item: ReportUserStatusItem,
    strings: AppStrings,
    onClick: () -> Unit,
    testTag: String
) {
    val statusColor = if (item.hasEntered) AdminChartPalette.ActiveGreen else CaliThemeRed
    val statusSymbol = if (item.hasEntered) "\u2713" else "X"
    val statusLabel = if (item.hasEntered) strings.adminReportsStatusEntered else strings.adminReportsStatusNotEntered

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(CaliSurfaceElevated)
            .border(1.dp, statusColor.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.2f))
                    .border(1.dp, statusColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = statusSymbol,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = statusColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = item.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.hasEntered) {
                        "$statusLabel • ${item.lastEntryFormatted}"
                    } else {
                        statusLabel
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "${item.totalEntries}x",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = statusColor
        )
    }
}

@Composable
private fun WeeklyPlanDemotivationCard(
    buckets: List<com.example.caliform.model.WeeklyPlanDemotivationBucket>,
    strings: AppStrings
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("admin_reports_weekly_plan_chart")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = strings.adminReportsWeeklyPlanChartTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
                Text(
                    text = strings.adminReportsWeeklyPlanChartSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            }

            if (buckets.isEmpty()) {
                Text(
                    text = strings.adminReportsEmpty,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                buckets.forEach { bucket ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bucket.planCode,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                            Text(
                                text = "${strings.adminReportsPlanAdhering}: ${bucket.adheringUsersCount} • ${strings.adminReportsPlanDemotivated}: ${bucket.demotivatedUsersCount} (${bucket.totalUsersInPlan})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                        }

                        val total = bucket.totalUsersInPlan.coerceAtLeast(1)
                        val adheringFrac = (bucket.adheringUsersCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        val demotivatedFrac = (bucket.demotivatedUsersCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CaliSurfaceDark)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (bucket.totalUsersInPlan == 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CaliBorder.copy(alpha = 0.4f))
                                )
                            } else {
                                if (adheringFrac > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(adheringFrac)
                                            .padding(vertical = 5.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AdminChartPalette.ActiveGreen)
                                    )
                                }
                                if (demotivatedFrac > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(demotivatedFrac)
                                            .padding(vertical = 5.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(CaliThemeRed)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    subValue: String = ""
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CaliSurfaceCard)
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CaliTextSecondary
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = accent
        )
        if (subValue.isNotBlank()) {
            Text(
                text = subValue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextMuted
            )
        }
    }
}

@Composable
private fun ProfileActivityCard(
    title: String,
    profiles: List<UserActivityProfileSummary>,
    accentColor: Color,
    workoutsUnit: String,
    onClickProfile: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Assessment,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }
            if (profiles.isEmpty()) {
                Text(
                    text = "-",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                profiles.forEach { profile ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CaliSurfaceElevated)
                            .clickable { onClickProfile(profile.uid) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = profile.level,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                        Text(
                            text = "${profile.totalWorkouts} $workoutsUnit • ${profile.workoutMinutes}m",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}
