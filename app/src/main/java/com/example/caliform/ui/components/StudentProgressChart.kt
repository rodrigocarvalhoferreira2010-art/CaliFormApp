package com.example.caliform.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliElectricCyan
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

data class DayTrainingData(
    val dayLabel: String,
    val minutes: Int,
    val difficulty: DifficultyLevel?,
    val performanceScore: Float // 0..100 (ex: 85 = bom rendimento, 0 = descanso)
)

@Composable
fun StudentProgressChart(
    currentUser: UserProfile,
    historyList: List<HistoryRecord>,
    modifier: Modifier = Modifier
) {
    var selectedChartTab by remember { mutableIntStateOf(0) } // 0: Barras, 1: Linha
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    // Calcula os dados semanais dinamicamente com base no calendário real de cada treino
    val weeklyData by remember(currentUser.id, historyList, strings.weekDays, language.code) {
        derivedStateOf {
            generateWeeklyDataForStudent(
                user = currentUser,
                historyList = historyList,
                dayLabels = strings.weekDays
            )
        }
    }

    val totalMinutes = weeklyData.sumOf { it.minutes }
    val avgMinutes = totalMinutes / weeklyData.size

    val activeDifficulty = when {
        currentUser.studentLevel.contains("Avançado", ignoreCase = true) ||
            currentUser.studentLevel.contains("Advanced", ignoreCase = true) ||
            currentUser.studentLevel.contains("Avancé", ignoreCase = true) ||
            currentUser.studentLevel.contains("Avanzado", ignoreCase = true) -> DifficultyLevel.ADVANCED
        currentUser.studentLevel.contains("Intermédio", ignoreCase = true) ||
            currentUser.studentLevel.contains("Intermediate", ignoreCase = true) ||
            currentUser.studentLevel.contains("Intermédiaire", ignoreCase = true) ||
            currentUser.studentLevel.contains("Intermedio", ignoreCase = true) -> DifficultyLevel.INTERMEDIATE
        else -> DifficultyLevel.BEGINNER
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
            .testTag("student_progress_chart_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Título do Gráfico e Controlo de Abas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.chartTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange
                    )
                    Text(
                        text = strings.chartSubtitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                }

                // Seletor de Abas (Barras / Linha)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceElevated)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ChartTypeButton(
                        icon = Icons.Default.BarChart,
                        label = strings.chartBars,
                        isSelected = selectedChartTab == 0,
                        onClick = { selectedChartTab = 0 }
                    )
                    ChartTypeButton(
                        icon = Icons.Default.ShowChart,
                        label = strings.chartLine,
                        isSelected = selectedChartTab == 1,
                        onClick = { selectedChartTab = 1 }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= ÁREA DO GRÁFICO =================
            if (selectedChartTab == 0) {
                // ABA 1: GRÁFICO DE BARRAS (TEMPO & DIAS DO ALUNO)
                WeeklyBarChart(weeklyData = weeklyData)
            } else {
                // ABA 2: GRÁFICO DE LINHA (SUBIR VERDE / DESCER VERMELHO DO ALUNO)
                WeeklyLineTrendChart(weeklyData = weeklyData)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (totalMinutes == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = strings.chartEmptyHint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary,
                        lineHeight = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Resumo das Métricas Específicas do Aluno
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(CaliNeonLime)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.chartTotalPrefix} ${totalMinutes}m",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(CaliElectricCyan)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.chartAvgPrefix} ${avgMinutes}m${strings.chartAvgSuffix}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = strings.difficultyLabel(activeDifficulty),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                }
            }
        }
    }
}

/**
 * Converte Calendar.DAY_OF_WEEK para índice 0..6 (Seg=0 .. Dom=6).
 */
internal fun dayOfWeekToMondayIndex(dayOfWeek: Int): Int = when (dayOfWeek) {
    java.util.Calendar.MONDAY -> 0
    java.util.Calendar.TUESDAY -> 1
    java.util.Calendar.WEDNESDAY -> 2
    java.util.Calendar.THURSDAY -> 3
    java.util.Calendar.FRIDAY -> 4
    java.util.Calendar.SATURDAY -> 5
    java.util.Calendar.SUNDAY -> 6
    else -> 0
}

/**
 * Constrói os 7 dias de progresso com base estritamente no timestamp real de cada treino
 * dentro da semana atual (Segunda-feira 00:00:00 até Domingo 23:59:59.999).
 * Seg (0) = Segunda-feira
 * Ter (1) = Terça-feira
 * Qua (2) = Quarta-feira
 * Qui (3) = Quinta-feira
 * Sex (4) = Sexta-feira
 * Sáb (5) = Sábado
 * Dom (6) = Domingo
 */
internal fun generateWeeklyDataForStudent(
    user: UserProfile,
    historyList: List<HistoryRecord>,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: java.util.TimeZone = java.util.TimeZone.getDefault(),
    dayLabels: List<String> = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
): List<DayTrainingData> {

    if (historyList.isEmpty()) {
        return dayLabels.map { DayTrainingData(it, 0, null, 0f) }
    }

    val todayCal = java.util.Calendar.getInstance(timeZone).apply {
        timeInMillis = nowMillis
    }
    val todayIndex = dayOfWeekToMondayIndex(todayCal.get(java.util.Calendar.DAY_OF_WEEK))

    // Início exato da semana atual (Segunda-feira 00:00:00.000), independente de Locale
    val weekStartCal = (todayCal.clone() as java.util.Calendar).apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
        add(java.util.Calendar.DAY_OF_YEAR, -todayIndex)
    }
    val weekStartMillis = weekStartCal.timeInMillis

    // Fim exato da semana (Segunda-feira seguinte às 00:00:00.000, exclusivo)
    val nextWeekStartCal = (weekStartCal.clone() as java.util.Calendar).apply {
        add(java.util.Calendar.DAY_OF_YEAR, 7)
    }
    val nextWeekStartMillis = nextWeekStartCal.timeInMillis

    val minutesPerDay = IntArray(7) { 0 }
    val diffPerDay = Array<DifficultyLevel?>(7) { null }
    val scorePerDay = FloatArray(7) { 0f }

    val recCal = java.util.Calendar.getInstance(timeZone)
    for (record in historyList) {
        if (record.timestampMillis in weekStartMillis until nextWeekStartMillis && record.durationMinutes > 0) {
            recCal.timeInMillis = record.timestampMillis
            val dayIndex = dayOfWeekToMondayIndex(recCal.get(java.util.Calendar.DAY_OF_WEEK))
            if (dayIndex in 0..6) {
                minutesPerDay[dayIndex] += record.durationMinutes
                diffPerDay[dayIndex] = record.difficulty
                val score = (60f + (record.ratingStars * 8f)).coerceIn(50f, 100f)
                scorePerDay[dayIndex] = maxOf(scorePerDay[dayIndex], score)
            }
        }
    }

    return dayLabels.mapIndexed { index, label ->
        DayTrainingData(
            dayLabel = label,
            minutes = minutesPerDay[index],
            difficulty = diffPerDay[index],
            performanceScore = scorePerDay[index]
        )
    }
}

@Composable
private fun ChartTypeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CaliNeonLime else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else CaliTextSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else CaliTextSecondary
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(
    weeklyData: List<DayTrainingData>,
    modifier: Modifier = Modifier
) {
    // Escala máxima dinâmica baseada no maior treino (ex: até 120m / 2h)
    val maxMinutes = (weeklyData.maxOfOrNull { it.minutes } ?: 60).coerceAtLeast(60).toFloat()
    val gridColor = CaliBorder.copy(alpha = 0.55f)
    val columnTrackColor = CaliSurfaceCard
    val emptyBarColor = CaliSurfaceElevated
    val barOrangeColor = CaliThemeOrange
    val barRedColor = CaliThemeRed
    val barMidRedColor = CaliTextAccentRed

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CaliSurfaceDark)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val numDays = weeklyData.size
                val barWidth = (w / numDays) * 0.48f
                val spacing = w / numDays

                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                    val y = h * (1f - fraction)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                weeklyData.forEachIndexed { i, day ->
                    val barHeightFraction = if (day.minutes > 0) {
                        (day.minutes.toFloat() / maxMinutes).coerceIn(0.08f, 1f)
                    } else 0f

                    val barHeight = h * barHeightFraction
                    val x = (i * spacing) + (spacing - barWidth) / 2f
                    val y = h - barHeight

                    val barColor = when (day.difficulty) {
                        DifficultyLevel.BEGINNER -> barOrangeColor
                        DifficultyLevel.INTERMEDIATE -> barMidRedColor
                        DifficultyLevel.ADVANCED -> barRedColor
                        null -> emptyBarColor
                    }

                    drawRoundRect(
                        color = columnTrackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Barra preenchida com gradiente vertical (se houver minutos)
                    if (barHeight > 0) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    barColor,
                                    barColor.copy(alpha = 0.65f)
                                ),
                                startY = y,
                                endY = h
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Legenda dos dias e minutos em baixo de cada barra
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            weeklyData.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (day.minutes > 0) "${day.minutes}m" else "-",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (day.minutes > 0) CaliTextPrimary else CaliTextMuted
                    )
                    Text(
                        text = day.dayLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (day.minutes > 0) CaliThemeOrange else CaliTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyLineTrendChart(
    weeklyData: List<DayTrainingData>,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val gridColor = CaliBorder.copy(alpha = 0.55f)
    val lineUpColor = CaliThemeRed
    val lineDownColor = CaliThemeOrange
    val nodeCenterColor = CaliSurfaceDark

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CaliSurfaceDark)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val numDays = weeklyData.size
                val spacing = w / (numDays - 1)

                for (j in 1..3) {
                    val y = h * (j / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = weeklyData.mapIndexed { i, day ->
                    val x = i * spacing
                    val normScore = (day.performanceScore / 100f).coerceIn(0.1f, 0.95f)
                    val y = h * (1f - normScore)
                    Offset(x, y)
                }

                for (i in 0 until points.size - 1) {
                    val p1 = points[i]
                    val p2 = points[i + 1]
                    val isRising = p2.y <= p1.y
                    val segmentColor = if (isRising) lineUpColor else lineDownColor

                    drawLine(
                        color = segmentColor,
                        start = p1,
                        end = p2,
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                points.forEachIndexed { i, pt ->
                    val isRisingFromPrev = if (i > 0) points[i].y <= points[i - 1].y else true
                    val nodeColor = if (isRisingFromPrev) lineUpColor else lineDownColor

                    drawCircle(
                        color = nodeColor,
                        radius = 5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = nodeCenterColor,
                        radius = 2.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Legenda dos dias
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            weeklyData.forEachIndexed { i, day ->
                val isUp = if (i > 0) day.performanceScore >= weeklyData[i - 1].performanceScore else true
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isUp) "▲" else "▼",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isUp) CaliThemeOrange else CaliTextMuted
                    )
                    Text(
                        text = day.dayLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Guia explicativo da linha: Subir Vermelho / Descer Laranja
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = CaliTextAccentRed,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.chartTrendUp,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextAccentRed
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.chartTrendDown,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliThemeOrange
                )
            }
        }
    }
}
