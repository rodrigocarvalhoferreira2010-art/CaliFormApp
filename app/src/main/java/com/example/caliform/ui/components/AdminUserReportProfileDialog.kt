package com.example.caliform.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.caliform.i18n.AppStrings
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.LevelDistributionBucket
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.model.UserReportPeriodFilter
import com.example.caliform.model.UserTablePeriodFilter
import com.example.caliform.model.WeekdayWorkoutBar
import com.example.ui.theme.CaliBorder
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
internal fun AdminUserReportProfileDialog(
    targetUid: String,
    strings: AppStrings,
    onLoadUserDetailedReport: suspend (String) -> Result<UserDetailedReport>,
    onDismiss: () -> Unit
) {
    var isLoading by remember(targetUid) { mutableStateOf(true) }
    var report by remember(targetUid) { mutableStateOf<UserDetailedReport?>(null) }
    var errorMsg by remember(targetUid) { mutableStateOf<String?>(null) }

    var selectedDonutPeriod by remember(targetUid) { mutableStateOf(UserReportPeriodFilter.ANNUAL) }
    var selectedYearFilter by remember(targetUid) { mutableStateOf("ALL") }
    var selectedMonthFilter by remember(targetUid) { mutableStateOf("ALL") }
    var selectedTablePeriod by remember(targetUid) { mutableStateOf(UserTablePeriodFilter.WEEKLY) }

    LaunchedEffect(targetUid) {
        isLoading = true
        errorMsg = null
        val res = onLoadUserDetailedReport(targetUid)
        if (res.isSuccess) {
            report = res.getOrNull()
        } else {
            errorMsg = res.exceptionOrNull()?.localizedMessage ?: strings.adminReportsEmpty
        }
        isLoading = false
    }

    fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 18.dp)
                .border(1.dp, CaliThemeOrange.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                .testTag("admin_user_report_profile_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Topo: "<- Relatorio"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("admin_user_profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.adminReportsBackToPanel,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.adminReportsBackToPanel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_user_profile_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.adminReportsCloseBtn,
                            tint = CaliTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    when {
                        isLoading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = CaliThemeOrange)
                                Text(
                                    text = strings.adminReportsLoadingProfile,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextSecondary
                                )
                            }
                        }

                        errorMsg != null || report == null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = errorMsg ?: strings.publicProfileNotFound,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliThemeRed
                                )
                            }
                        }

                        else -> {
                            val data = report!!
                            val roleLabel = when (data.user.appRole) {
                                AppUserRole.ADM -> strings.adminRoleBadge
                                AppUserRole.PROFESSOR -> strings.adminRoleProfessorBadge
                                AppUserRole.ALUNO -> strings.adminRoleStudentBadge
                            }
                            val statusColor = if (data.hasEntered) {
                                AdminChartPalette.ActiveGreen
                            } else {
                                CaliThemeRed
                            }
                            val statusText = if (data.hasEntered) {
                                strings.adminReportsStatusEntered
                            } else {
                                strings.adminReportsStatusNotEntered
                            }
                            val rankText = when {
                                data.user.appRole == AppUserRole.ADM -> strings.adminUserProfileNoRankAdm
                                data.rankPosition != null -> strings.adminUserProfileRankFmt
                                    .replace("{rank}", data.rankPosition.toString())
                                    .replace("{pts}", data.user.weeklyPoints.toString())
                                else -> strings.formatWeeklyRankBadge(null, data.user.weeklyPoints)
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Cabeçalho completo do Atleta / Utilizador
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, statusColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                AthleteAvatar(
                                                    fotoBase64 = data.user.fotoBase64,
                                                    fotoUrl = data.user.fotoUrl,
                                                    nome = data.user.name.ifBlank { data.user.id },
                                                    size = 54.dp,
                                                    borderColor = statusColor
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = data.user.name.ifBlank { data.user.id },
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = CaliTextPrimary
                                                    )
                                                    Text(
                                                        text = "$roleLabel • ${data.user.studentLevel}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = CaliTextSecondary
                                                    )
                                                    Text(
                                                        text = rankText,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CaliThemeOrange
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(statusColor.copy(alpha = 0.2f))
                                                    .border(1.dp, statusColor, RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = statusColor
                                                )
                                            }
                                        }

                                        if (data.user.targetGoal.isNotBlank()) {
                                            Text(
                                                text = "${strings.editGoalLabel}: ${data.user.targetGoal}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = CaliTextPrimary
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            UserProfileStatTile(
                                                label = strings.adminReportsLegendEntries,
                                                value = data.totalEntries.toString(),
                                                accent = CaliThemeOrange,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = strings.adminReportsLegendAppOpen,
                                                value = "${data.totalAppOpenMinutes}m",
                                                accent = CaliTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = strings.adminReportsLegendWorkout,
                                                value = "${data.totalWorkoutMinutes}m",
                                                accent = CaliThemeRed,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // Página 2 Card 1: Donut de Treinos por Dificuldade (Anual, Mês, Semana, Diário)
                                UserWorkoutsPeriodDonutCard(
                                    data = data,
                                    selectedPeriod = selectedDonutPeriod,
                                    onSelectPeriod = { selectedDonutPeriod = it },
                                    strings = strings
                                )

                                // Página 2 Card 2: Barras S T Q Q S S D com escala 10-min e Máx / Mín / Méd
                                val activeKey = "$selectedYearFilter|$selectedMonthFilter"
                                val weekdayBars = data.weekdayBarsByFilter[activeKey]
                                    ?: data.weekdayBarsByFilter["ALL|ALL"]
                                    ?: emptyList()
                                UserWeekdayBarsCard(
                                    bars = weekdayBars,
                                    availableYears = data.availableYears,
                                    availableMonths = data.availableMonths,
                                    selectedYear = selectedYearFilter,
                                    selectedMonth = selectedMonthFilter,
                                    onSelectYear = { selectedYearFilter = it },
                                    onSelectMonth = { selectedMonthFilter = it },
                                    strings = strings
                                )

                                // Página 2 Card 3: Tabela Multi-Coluna (Semana / Mês / Ano)
                                UserDetailedTableCard(
                                    data = data,
                                    selectedPeriod = selectedTablePeriod,
                                    onSelectPeriod = { selectedTablePeriod = it },
                                    strings = strings
                                )

                                // 1. Gráfico/Tabela 24h individual
                                AdminHourlyBarChartCard(
                                    hourlyBuckets = data.hourlyDistribution,
                                    strings = strings,
                                    testTag = "admin_user_profile_hourly_chart"
                                )

                                // 2. Gráfico linear cronológico individual
                                AdminChronologicalLineChartCard(
                                    title = strings.adminReportsEvolutionChartTitle,
                                    subtitle = strings.adminReportsEvolutionChartSub,
                                    series = data.dailySeries,
                                    strings = strings,
                                    testTag = "admin_user_profile_line_chart"
                                )

                                // 3. Legenda
                                AdminReportLegendCard(
                                    strings = strings,
                                    testTag = "admin_user_profile_legend"
                                )

                                // 4. Dados ordenados por texto
                                AdminTextSortedEntriesCard(
                                    title = strings.adminReportsTextSortedTitle,
                                    entries = data.entryLogs.sortedWith(
                                        compareBy<com.example.caliform.model.RoleEntryDetailRow> {
                                            it.exactDateTimeFormatted.lowercase(Locale.ROOT)
                                        }.thenBy { it.startedAtMillis }
                                    ),
                                    emptyText = strings.adminReportsEmpty,
                                    strings = strings,
                                    onClickUser = {},
                                    testTag = "admin_user_profile_text_sorted"
                                )

                                // 5. Estatísticas Máximo / Mínimo / Média e Frequência de Treino
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                                        .testTag("admin_user_profile_workout_stats")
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
                                                text = strings.adminReportsWorkoutStatsTitle,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CaliTextPrimary
                                            )
                                        }

                                        val stats = data.workoutStats
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatMax} (${strings.statMinutes})",
                                                value = "${stats.maxDurationMinutes}m",
                                                accent = CaliThemeOrange,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatMin} (${strings.statMinutes})",
                                                value = "${stats.minDurationMinutes}m",
                                                accent = CaliTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatAvg} (${strings.statMinutes})",
                                                value = "${fmt1(stats.avgDurationMinutes)}m",
                                                accent = CaliThemeRed,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatMax} (${strings.pointsSuffix})",
                                                value = "${stats.maxPoints}",
                                                accent = CaliThemeOrange,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatMin} (${strings.pointsSuffix})",
                                                value = "${stats.minPoints}",
                                                accent = CaliTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = "${strings.adminReportsStatAvg} (${strings.pointsSuffix})",
                                                value = fmt1(stats.avgPoints),
                                                accent = CaliThemeRed,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            UserProfileStatTile(
                                                label = strings.statWorkouts,
                                                value = "${stats.totalWorkouts}",
                                                accent = CaliThemeOrange,
                                                modifier = Modifier.weight(1f)
                                            )
                                            UserProfileStatTile(
                                                label = strings.adminReportsStatFrequency,
                                                value = "${fmt1(stats.avgWorkoutsPerActiveDay)} / ${stats.activeDaysCount}d",
                                                accent = CaliTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // 6. Histórico Completo de Treinos do Utilizador
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                                        .testTag("admin_user_profile_workout_history")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.FitnessCenter,
                                                contentDescription = null,
                                                tint = CaliThemeRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.adminReportsWorkoutHistoryTitle,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CaliTextPrimary
                                            )
                                        }

                                        if (data.workoutHistory.isEmpty()) {
                                            Text(
                                                text = strings.adminReportsNoWorkouts,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = CaliTextSecondary
                                            )
                                        } else {
                                            data.workoutHistory.forEach { rec ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(CaliSurfaceElevated)
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = rec.workoutTitle,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CaliTextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${rec.dateFormatted} • ${strings.difficultyLabel(rec.difficulty)}",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = CaliTextSecondary
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "${rec.durationMinutes}m | +${rec.pointsEarned} ${strings.pointsSuffix}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = CaliThemeOrange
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

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_user_profile_close_button")
                ) {
                    Text(
                        text = strings.adminReportsCloseBtn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun UserWorkoutsPeriodDonutCard(
    data: UserDetailedReport,
    selectedPeriod: UserReportPeriodFilter,
    onSelectPeriod: (UserReportPeriodFilter) -> Unit,
    strings: AppStrings
) {
    val periodCount = data.workoutsCountByPeriod[selectedPeriod] ?: 0
    val buckets: List<LevelDistributionBucket> = data.levelDistributionByPeriod[selectedPeriod].orEmpty()
    val slices = listOf("I", "M", "A").map { code ->
        val b = buckets.firstOrNull { it.levelCode == code }
        val (label, color) = when (code) {
            "I" -> strings.levelBeginner to CaliThemeOrange
            "M" -> strings.levelIntermediate to AdminChartPalette.AmberGold
            else -> strings.levelAdvanced to CaliThemeRed
        }
        AdminChartSlice(
            code = code,
            label = label,
            value = b?.count ?: 0,
            secondaryText = strings.statWorkouts,
            color = color
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_user_profile_workouts_donut"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                UserReportPeriodFilter.ANNUAL to strings.adminUserProfilePeriodAnnual,
                UserReportPeriodFilter.MONTHLY to strings.adminUserProfilePeriodMonthly,
                UserReportPeriodFilter.WEEKLY to strings.adminUserProfilePeriodWeekly,
                UserReportPeriodFilter.DAILY to strings.adminUserProfilePeriodDaily
            ).forEach { (filter, label) ->
                val isSelected = selectedPeriod == filter
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) CaliThemeOrange else CaliSurfaceElevated)
                        .border(1.dp, if (isSelected) CaliThemeOrange else CaliBorder, RoundedCornerShape(10.dp))
                        .clickable { onSelectPeriod(filter) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("admin_user_donut_period_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else CaliTextPrimary
                    )
                }
            }
        }

        AdminDonutChartCard(
            title = strings.adminUserProfileWorkoutsCountTitleFmt.replace("{count}", periodCount.toString()),
            subtitle = strings.adminReportsLevelsChartSub,
            slices = slices,
            centerValue = periodCount.toString(),
            centerLabel = strings.statWorkouts,
            emptyText = strings.adminReportsNoWorkouts,
            testTag = "admin_user_profile_donut_card"
        )
    }
}

@Composable
private fun UserWeekdayBarsCard(
    bars: List<WeekdayWorkoutBar>,
    availableYears: List<String>,
    availableMonths: List<String>,
    selectedYear: String,
    selectedMonth: String,
    onSelectYear: (String) -> Unit,
    onSelectMonth: (String) -> Unit,
    strings: AppStrings
) {
    val safeBars = remember(bars) {
        val defaultLabels = listOf("S", "T", "Q", "Q", "S", "S", "D")
        if (bars.size == 7) bars else (0..6).map { idx ->
            bars.firstOrNull { it.dayIndexMon0 == idx }
                ?: WeekdayWorkoutBar(idx, defaultLabels[idx], 0, 0, 0, 0)
        }
    }
    val rawMax = remember(safeBars) { safeBars.maxOfOrNull { it.totalMinutes } ?: 0 }
    // Escala Y estrita de 10 em 10 minutos (mínimo 60 min = 1h para leitura clara)
    val yAxisMaxMinutes = remember(rawMax) {
        val rounded = ((rawMax + 9) / 10) * 10
        rounded.coerceAtLeast(60)
    }
    val maxDayMin = remember(safeBars) { safeBars.maxOfOrNull { it.totalMinutes } ?: 0 }
    val minDayMin = remember(safeBars) { safeBars.minOfOrNull { it.totalMinutes } ?: 0 }
    val avgDayMin = remember(safeBars) {
        if (safeBars.isEmpty()) 0.0 else safeBars.map { it.totalMinutes }.average()
    }

    fun formatYStep(minutes: Int): String {
        return when {
            minutes == 0 -> "0"
            minutes == 60 -> "1h"
            minutes > 60 -> "${minutes / 60}:${String.format(Locale.US, "%02d", minutes % 60)}"
            else -> minutes.toString()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("admin_user_profile_weekday_bars")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.adminUserProfileWeekdayTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }

            // Filtros de Ano e Mês
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.adminUserProfileFilterYear}:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
                (listOf("ALL") + availableYears).forEach { y ->
                    val label = if (y == "ALL") strings.adminUserProfileFilterAll else y
                    val selected = selectedYear == y
                    FilterPillSmall(
                        label = label,
                        selected = selected,
                        onClick = { onSelectYear(y) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.adminUserProfileFilterMonth}:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
                (listOf("ALL") + availableMonths).forEach { m ->
                    val label = if (m == "ALL") strings.adminUserProfileFilterAll else m
                    val selected = selectedMonth == m
                    FilterPillSmall(
                        label = label,
                        selected = selected,
                        onClick = { onSelectMonth(m) }
                    )
                }
            }

            // Área do gráfico S T Q Q S S D com escala de 10 em 10 minutos
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceDark)
                    .padding(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val steps = remember(yAxisMaxMinutes) {
                    (yAxisMaxMinutes downTo 0 step 10).toList()
                }
                Column(
                    modifier = Modifier
                        .width(38.dp)
                        .height(140.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    steps.forEach { stepMin ->
                        Text(
                            text = formatYStep(stepMin),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    safeBars.forEach { bar ->
                        val ratio = if (yAxisMaxMinutes == 0) 0f else (bar.totalMinutes.toFloat() / yAxisMaxMinutes.toFloat()).coerceIn(0f, 1f)
                        val barH = if (bar.totalMinutes <= 0) 4.dp else (120f * ratio).dp.coerceAtLeast(8.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${bar.totalMinutes}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (bar.totalMinutes > 0) CaliThemeOrange else CaliTextMuted,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .height(124.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(barH)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if (bar.totalMinutes > 0) CaliThemeOrange else CaliBorder.copy(alpha = 0.5f))
                                )
                            }
                            Text(
                                text = bar.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                        }
                    }
                }
            }

            // Resumo Máx. / Mín. / Méd. em minutos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserProfileStatTile(
                    label = strings.adminReportsStatMax,
                    value = "${maxDayMin}m",
                    accent = CaliThemeOrange,
                    modifier = Modifier.weight(1f)
                )
                UserProfileStatTile(
                    label = strings.adminReportsStatMin,
                    value = "${minDayMin}m",
                    accent = CaliTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                UserProfileStatTile(
                    label = strings.adminReportsStatAvg,
                    value = "${String.format(Locale.US, "%.1f", avgDayMin)}m",
                    accent = CaliThemeRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun UserDetailedTableCard(
    data: UserDetailedReport,
    selectedPeriod: UserTablePeriodFilter,
    onSelectPeriod: (UserTablePeriodFilter) -> Unit,
    strings: AppStrings
) {
    val rows = data.detailTableByPeriod[selectedPeriod].orEmpty()

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("admin_user_profile_detail_table")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.adminUserProfileTableTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    UserTablePeriodFilter.WEEKLY to strings.adminUserProfilePeriodWeekly,
                    UserTablePeriodFilter.MONTHLY to strings.adminUserProfilePeriodMonthly,
                    UserTablePeriodFilter.ANNUAL to strings.adminUserProfilePeriodAnnual
                ).forEach { (tab, label) ->
                    val selected = selectedPeriod == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) CaliThemeRed else CaliSurfaceElevated)
                            .border(1.dp, if (selected) CaliThemeRed else CaliBorder, RoundedCornerShape(10.dp))
                            .clickable { onSelectPeriod(tab) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("admin_user_table_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else CaliTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (rows.isEmpty()) {
                Text(
                    text = strings.adminReportsEmpty,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceDark)
                        .horizontalScroll(rememberScrollState())
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CaliSurfaceElevated)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TableCell(strings.adminUserProfileColPeriod, 84.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColWorkouts, 64.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColTime, 64.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColDiff, 96.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColEntries, 70.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColPoints, 64.dp, CaliThemeOrange, true)
                        TableCell(strings.adminUserProfileColAppMin, 70.dp, CaliThemeOrange, true)
                    }

                    rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CaliSurfaceCard)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TableCell(row.periodLabel, 84.dp, CaliTextPrimary, true)
                            TableCell(row.workoutsCount.toString(), 64.dp, CaliTextPrimary, false)
                            TableCell("${row.workoutMinutes}m", 64.dp, CaliTextPrimary, false)
                            TableCell("I:${row.beginnerCount} M:${row.intermediateCount} A:${row.advancedCount}", 96.dp, CaliTextSecondary, false)
                            TableCell(row.entriesCount.toString(), 70.dp, CaliTextPrimary, false)
                            TableCell(row.pointsEarned.toString(), 64.dp, CaliThemeOrange, true)
                            TableCell("${row.appOpenMinutes}m", 70.dp, CaliTextSecondary, false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color,
    bold: Boolean
) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = if (bold) FontWeight.Black else FontWeight.SemiBold,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Start,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun FilterPillSmall(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) CaliThemeOrange else CaliSurfaceElevated)
            .border(1.dp, if (selected) CaliThemeOrange else CaliBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else CaliTextPrimary
        )
    }
}

@Composable
private fun UserProfileStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CaliSurfaceElevated)
            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CaliTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = accent
        )
    }
}
