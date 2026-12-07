package com.example.caliform.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.HourlyActivityBucket
import com.example.caliform.model.PeriodSeriesRow
import com.example.caliform.model.ReportGranularity
import com.example.caliform.model.RoleEntryDetailRow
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

internal object AdminChartPalette {
    val AmberGold = Color(0xFFFBBF24)
    val SkyBlue = Color(0xFF38BDF8)
    val ActiveGreen = Color(0xFF22C55E)
}

internal data class AdminChartSlice(
    val code: String,
    val label: String,
    val value: Int,
    val secondaryText: String,
    val color: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdminDonutChartCard(
    title: String,
    subtitle: String,
    slices: List<AdminChartSlice>,
    centerValue: String,
    centerLabel: String,
    emptyText: String,
    testTag: String
) {
    val totalValue = slices.sumOf { it.value.coerceAtLeast(0) }
    val trackColor = CaliSurfaceElevated

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PieChart,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }
            }

            if (totalValue == 0) {
                Text(
                    text = emptyText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(126.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 18.dp.toPx()
                            val diameter = size.minDimension - strokePx
                            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                            val arcSize = Size(diameter, diameter)

                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx)
                            )

                            var startAngle = -90f
                            slices.filter { it.value > 0 }.forEach { slice ->
                                val sweep = (slice.value.toFloat() / totalValue.toFloat()) * 360f
                                val adjustedSweep = (sweep - 3f).coerceAtLeast(2f)
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = adjustedSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = centerValue,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = centerLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextSecondary
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        slices.forEach { slice ->
                            val pct = if (totalValue == 0) 0f else (slice.value * 100f / totalValue.toFloat())
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CaliSurfaceElevated)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(slice.color)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${slice.code}: ${slice.value} (${String.format(Locale.US, "%.0f", pct)}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                slices.forEach { slice ->
                    val pct = if (totalValue == 0) 0f else (slice.value * 100f / totalValue.toFloat())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CaliSurfaceElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = slice.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${slice.value} (${String.format(Locale.US, "%.1f", pct)}%) • ${slice.secondaryText}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliThemeOrange
                        )
                    }
                }
            }
        }
    }
}

/**
 * Gráfico + Tabela de 24 horas (00:00 a 23:00, de 1h em 1h) com horizontalScroll obrigatório.
 */
@Composable
internal fun AdminHourlyBarChartCard(
    hourlyBuckets: List<HourlyActivityBucket>,
    strings: AppStrings,
    modifier: Modifier = Modifier,
    titleOverride: String? = null,
    subtitleOverride: String? = null,
    testTag: String = "admin_reports_hourly_chart"
) {
    val buckets24 = remember(hourlyBuckets) {
        val byHour = hourlyBuckets.associateBy { it.hour }
        (0..23).map { h ->
            byHour[h] ?: HourlyActivityBucket(
                hour = h,
                hourLabel = String.format(Locale.US, "%02d:00", h),
                entries = 0,
                appOpenMinutes = 0,
                workoutMinutes = 0
            )
        }
    }
    val maxEntries = remember(buckets24) { (buckets24.maxOfOrNull { it.entries } ?: 0).coerceAtLeast(1) }
    val peakHour = remember(buckets24) {
        buckets24.filter { it.entries > 0 }.maxByOrNull { it.entries }?.hour ?: -1
    }
    val barColor = CaliThemeOrange
    val peakBarColor = CaliThemeRed

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = CaliThemeRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = titleOverride ?: strings.adminReportsHourlyChartTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                    Text(
                        text = subtitleOverride ?: strings.adminReportsHourlyChartSub,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }
            }

            // Tabela/Gráfico de 24h (1h em 1h) com horizontalScroll contínuo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceDark)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 12.dp)
                    .testTag("${testTag}_scroll"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                buckets24.forEach { bucket ->
                    val isPeak = bucket.hour == peakHour && bucket.entries > 0
                    val ratio = if (bucket.entries <= 0) 0f else (bucket.entries.toFloat() / maxEntries.toFloat()).coerceIn(0f, 1f)
                    val barHeight = if (bucket.entries <= 0) 4.dp else (88f * ratio).dp.coerceAtLeast(10.dp)
                    val activeColor = when {
                        isPeak -> peakBarColor
                        bucket.entries > 0 -> barColor
                        else -> CaliBorder.copy(alpha = 0.55f)
                    }
                    Column(
                        modifier = Modifier
                            .width(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CaliSurfaceElevated)
                            .border(
                                width = if (isPeak) 1.dp else 0.5.dp,
                                color = if (isPeak) peakBarColor else CaliBorder.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = bucket.entries.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (bucket.entries > 0) activeColor else CaliTextMuted
                        )
                        Box(
                            modifier = Modifier
                                .height(92.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(activeColor)
                            )
                        }
                        Text(
                            text = bucket.hourLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${bucket.appOpenMinutes}m/${bucket.workoutMinutes}m",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

/**
 * Gráfico linear corrigido:
 * - Ordenação cronológica estrita (mais antigo -> mais recente).
 * - Eixo Y consistente (0 na base -> máx no topo, sem inversões nem saltos).
 * - Suporta 0, 1 ou N pontos sem erros nem NaNs, com horizontalScroll para séries longas.
 */
@Composable
internal fun AdminChronologicalLineChartCard(
    title: String,
    subtitle: String,
    series: List<PeriodSeriesRow>,
    strings: AppStrings,
    granularityOptions: List<Pair<ReportGranularity, String>>? = null,
    selectedGranularity: ReportGranularity = ReportGranularity.DAILY,
    onSelectGranularity: ((ReportGranularity) -> Unit)? = null,
    testTag: String = "admin_reports_evolution_chart"
) {
    val orderedSeries = remember(series) {
        series.sortedWith(
            compareBy<PeriodSeriesRow> { it.sortOrderMillis }
                .thenBy { it.keyLabel }
        )
    }
    val entryLineColor = CaliThemeOrange
    val workoutLineColor = CaliThemeRed
    val guideColor = CaliBorder

    data class LineTouchNode(
        val id: Int,
        val label: String,
        val entries: Int,
        val workoutMinutes: Int,
        val exactTimeHHmm: String,
        val isMidpoint: Boolean,
        val xFrac: Float,
        val yEntryFrac: Float
    )

    val touchNodes = remember(orderedSeries) {
        if (orderedSeries.isEmpty()) {
            emptyList()
        } else {
            val maxE = (orderedSeries.maxOfOrNull { it.entries.coerceAtLeast(0) } ?: 0).coerceAtLeast(1)
            val count = orderedSeries.size
            val nodes = mutableListOf<LineTouchNode>()
            orderedSeries.forEachIndexed { idx, row ->
                val xFrac = (idx + 0.5f) / count.toFloat()
                val yFrac = (row.entries.coerceAtLeast(0).toFloat() / maxE.toFloat()).coerceIn(0f, 1f)
                val hhmm = row.exactPeakTimeLabel.ifBlank { "00:00" }
                nodes += LineTouchNode(
                    id = idx * 2,
                    label = row.keyLabel,
                    entries = row.entries,
                    workoutMinutes = row.workoutMinutes,
                    exactTimeHHmm = hhmm,
                    isMidpoint = false,
                    xFrac = xFrac,
                    yEntryFrac = yFrac
                )
                if (idx < orderedSeries.lastIndex) {
                    val next = orderedSeries[idx + 1]
                    val nextXFrac = (idx + 1.5f) / count.toFloat()
                    val nextYFrac = (next.entries.coerceAtLeast(0).toFloat() / maxE.toFloat()).coerceIn(0f, 1f)
                    val avgEntries = (row.entries + next.entries + 1) / 2
                    val avgWorkout = (row.workoutMinutes + next.workoutMinutes + 1) / 2
                    val t1 = row.exactPeakTimeLabel.ifBlank { "00:00" }
                    val t2 = next.exactPeakTimeLabel.ifBlank { "00:00" }
                    val midTime = if (t1 == t2) t1 else "$t1 - $t2"
                    nodes += LineTouchNode(
                        id = idx * 2 + 1,
                        label = "${row.keyLabel} -> ${next.keyLabel}",
                        entries = avgEntries,
                        workoutMinutes = avgWorkout,
                        exactTimeHHmm = midTime,
                        isMidpoint = true,
                        xFrac = (xFrac + nextXFrac) / 2f,
                        yEntryFrac = (yFrac + nextYFrac) / 2f
                    )
                }
            }
            nodes
        }
    }

    var selectedNodeId by remember(orderedSeries) {
        mutableStateOf(touchNodes.lastOrNull { !it.isMidpoint }?.id)
    }
    val selectedNode = touchNodes.firstOrNull { it.id == selectedNodeId }

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ShowChart,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }
            }

            if (!granularityOptions.isNullOrEmpty() && onSelectGranularity != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    granularityOptions.forEach { (g, label) ->
                        val selected = selectedGranularity == g
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) CaliThemeOrange else CaliSurfaceElevated)
                                .border(1.dp, if (selected) CaliThemeOrange else CaliBorder, RoundedCornerShape(10.dp))
                                .clickable { onSelectGranularity(g) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("admin_granularity_${g.name.lowercase()}"),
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
                }
            }

            if (orderedSeries.isEmpty()) {
                Text(
                    text = strings.adminReportsEmpty,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                val maxEntries = remember(orderedSeries) {
                    (orderedSeries.maxOfOrNull { it.entries.coerceAtLeast(0) } ?: 0).coerceAtLeast(1)
                }
                val maxWorkout = remember(orderedSeries) {
                    (orderedSeries.maxOfOrNull { it.workoutMinutes.coerceAtLeast(0) } ?: 0).coerceAtLeast(1)
                }

                // Callout interativo com contagem exata e HH:mm (vértices ou pontos médios)
                if (selectedNode != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliThemeOrange.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("admin_reports_line_callout"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedNode.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.adminReportsInteractiveHint,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${strings.adminReportsLineCalloutTotal}: ${selectedNode.entries} (${selectedNode.workoutMinutes}m)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = selectedNode.exactTimeHHmm,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeRed
                            )
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceDark)
                        .padding(10.dp)
                ) {
                    val yAxisWidth = 34.dp
                    val minViewportW = (maxWidth - yAxisWidth).coerceAtLeast(220.dp)
                    val slotWidth = 68.dp
                    val contentWidth = maxOf(minViewportW, slotWidth * orderedSeries.size)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Eixo Y fixo à esquerda (Max -> Meio -> 0) sem inversão
                        Column(
                            modifier = Modifier
                                .width(yAxisWidth)
                                .height(150.dp)
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = maxEntries.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextMuted
                            )
                            Text(
                                text = ((maxEntries + 1) / 2).toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextMuted
                            )
                            Text(
                                text = "0",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextMuted
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                                .testTag("${testTag}_scroll")
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .width(contentWidth)
                                    .height(150.dp)
                                    .pointerInput(touchNodes) {
                                        fun pickNearest(offset: Offset) {
                                            if (touchNodes.isEmpty() || size.width <= 0) return
                                            val w = size.width.toFloat()
                                            val h = size.height.toFloat()
                                            val topPad = 14.dp.toPx()
                                            val bottomPad = 14.dp.toPx()
                                            val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)
                                            val nearest = touchNodes.minByOrNull { node ->
                                                val nx = node.xFrac * w
                                                val ny = topPad + usableH * (1f - node.yEntryFrac)
                                                val dx = offset.x - nx
                                                val dy = offset.y - ny
                                                dx * dx + dy * dy
                                            }
                                            if (nearest != null) {
                                                selectedNodeId = nearest.id
                                            }
                                        }
                                        detectTapGestures { offset -> pickNearest(offset) }
                                    }
                                    .pointerInput(touchNodes, "drag") {
                                        fun pickNearest(offset: Offset) {
                                            if (touchNodes.isEmpty() || size.width <= 0) return
                                            val w = size.width.toFloat()
                                            val h = size.height.toFloat()
                                            val topPad = 14.dp.toPx()
                                            val bottomPad = 14.dp.toPx()
                                            val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)
                                            val nearest = touchNodes.minByOrNull { node ->
                                                val nx = node.xFrac * w
                                                val ny = topPad + usableH * (1f - node.yEntryFrac)
                                                val dx = offset.x - nx
                                                val dy = offset.y - ny
                                                dx * dx + dy * dy
                                            }
                                            if (nearest != null) {
                                                selectedNodeId = nearest.id
                                            }
                                        }
                                        detectDragGestures { change, _ ->
                                            change.consume()
                                            pickNearest(change.position)
                                        }
                                    }
                            ) {
                                val topPad = 14.dp.toPx()
                                val bottomPad = 14.dp.toPx()
                                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                                val w = size.width

                                listOf(0f, 0.5f, 1f).forEach { frac ->
                                    val y = topPad + usableH * (1f - frac)
                                    drawLine(
                                        color = guideColor.copy(alpha = 0.45f),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                val count = orderedSeries.size
                                val stepX = w / count.toFloat()

                                val entryPts = orderedSeries.mapIndexed { idx, row ->
                                    val x = (idx + 0.5f) * stepX
                                    val frac = (row.entries.coerceAtLeast(0).toFloat() / maxEntries.toFloat()).coerceIn(0f, 1f)
                                    val y = topPad + usableH * (1f - frac)
                                    Offset(x, y)
                                }
                                val workoutPts = orderedSeries.mapIndexed { idx, row ->
                                    val x = (idx + 0.5f) * stepX
                                    val frac = (row.workoutMinutes.coerceAtLeast(0).toFloat() / maxWorkout.toFloat()).coerceIn(0f, 1f)
                                    val y = topPad + usableH * (1f - frac)
                                    Offset(x, y)
                                }

                                for (i in 0 until entryPts.lastIndex) {
                                    drawLine(
                                        color = entryLineColor,
                                        start = entryPts[i],
                                        end = entryPts[i + 1],
                                        strokeWidth = 2.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = workoutLineColor,
                                        start = workoutPts[i],
                                        end = workoutPts[i + 1],
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                    // Ponto médio menor a meio de cada segmento
                                    val midEntry = Offset(
                                        (entryPts[i].x + entryPts[i + 1].x) / 2f,
                                        (entryPts[i].y + entryPts[i + 1].y) / 2f
                                    )
                                    val midSelected = selectedNodeId == (i * 2 + 1)
                                    drawCircle(
                                        color = if (midSelected) Color.White else entryLineColor,
                                        radius = if (midSelected) 4.5.dp.toPx() else 3.dp.toPx(),
                                        center = midEntry
                                    )
                                }

                                entryPts.forEachIndexed { idx, pt ->
                                    val isSel = selectedNodeId == idx * 2
                                    if (isSel) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.9f),
                                            radius = 7.5.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                    drawCircle(entryLineColor, radius = 5.5.dp.toPx(), center = pt)
                                }
                                workoutPts.forEach { pt ->
                                    drawCircle(workoutLineColor, radius = 3.5.dp.toPx(), center = pt)
                                }
                            }

                            // Etiquetas X alinhadas por baixo de cada ponto cronológico
                            Row(modifier = Modifier.width(contentWidth)) {
                                orderedSeries.forEach { row ->
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = row.keyLabel.takeLast(5),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CaliTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                        Text(
                                            text = "${row.entries} / ${row.workoutMinutes}m",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CaliThemeOrange,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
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
}

@Composable
internal fun AdminEvolutionLineChartCard(
    snapshot: AdminReportsSnapshot,
    strings: AppStrings = LocalAppStrings.current
) {
    var granularity by remember { mutableStateOf(ReportGranularity.DAILY) }
    val series = remember(snapshot, granularity) {
        when (granularity) {
            ReportGranularity.DAILY -> snapshot.dailySeries
            ReportGranularity.WEEKLY -> snapshot.weeklySeries
            ReportGranularity.MONTHLY -> snapshot.monthlySeries
            ReportGranularity.YEARLY -> snapshot.yearlySeries
        }
    }
    val options = remember(strings) {
        listOf(
            ReportGranularity.DAILY to strings.adminReportsGranularityDaily,
            ReportGranularity.WEEKLY to strings.adminReportsGranularityWeekly,
            ReportGranularity.MONTHLY to strings.adminReportsGranularityMonthly,
            ReportGranularity.YEARLY to strings.adminReportsGranularityYearly
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdminChronologicalLineChartCard(
            title = strings.adminReportsEvolutionChartTitle,
            subtitle = strings.adminReportsEvolutionChartSub,
            series = series,
            strings = strings,
            granularityOptions = options,
            selectedGranularity = granularity,
            onSelectGranularity = { granularity = it },
            testTag = "admin_reports_evolution_chart"
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .testTag("admin_reports_exact_table"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = CaliBrightRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.adminReportsExactTableTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                }

                if (snapshot.recentStudentEntries.isEmpty()) {
                    Text(
                        text = strings.adminReportsEmpty,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                } else {
                    snapshot.recentStudentEntries.take(10).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CaliSurfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.exactDateTimeFormatted} • ${entry.studentName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.adminReportsColLevel}: ${entry.studentLevel} | ${entry.period.shortCode}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextSecondary
                                )
                            }
                            Text(
                                text = "${entry.appOpenMinutes}m / ${entry.workoutMinutes}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cartão de Legenda obrigatória abaixo dos gráficos/tabela 24h.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AdminReportLegendCard(
    strings: AppStrings,
    testTag: String = "admin_reports_legend_card"
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.adminReportsLegendTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartLegendPill(color = CaliThemeOrange, label = strings.adminReportsLegendEntries)
                ChartLegendPill(color = CaliThemeRed, label = "${strings.adminReportsPeakPeriod} / ${strings.adminReportsLegendWorkout}")
                ChartLegendPill(color = AdminChartPalette.ActiveGreen, label = strings.adminReportsStatusEntered)
                ChartLegendPill(color = CaliThemeRed, label = strings.adminReportsStatusNotEntered)
            }
            Text(
                text = strings.adminReportsLegendScaleNote,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )
        }
    }
}

/**
 * Bloco obrigatório de dados ordenados por texto logo abaixo da legenda.
 */
@Composable
internal fun AdminTextSortedEntriesCard(
    title: String,
    entries: List<RoleEntryDetailRow>,
    emptyText: String,
    strings: AppStrings,
    onClickUser: (String) -> Unit,
    testTag: String = "admin_reports_text_sorted_card"
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SortByAlpha,
                    contentDescription = null,
                    tint = CaliThemeOrange,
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

            if (entries.isEmpty()) {
                Text(
                    text = emptyText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                entries.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CaliSurfaceElevated)
                            .clickable { onClickUser(row.uid) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.userName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${row.exactDateTimeFormatted} | ${row.period.shortCode} | ${strings.adminReportsLegendAppOpen}: ${row.appOpenMinutes}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${row.workoutMinutes}m",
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

@Composable
internal fun ChartLegendPill(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CaliTextPrimary
        )
    }
}

internal fun periodShortLabel(period: DayPeriod, strings: AppStrings): String = when (period) {
    DayPeriod.MANHA -> strings.adminReportsPeriodMorning
    DayPeriod.TARDE -> strings.adminReportsPeriodAfternoon
    DayPeriod.FIM_DE_TARDE -> strings.adminReportsPeriodEvening
    DayPeriod.NOITE -> strings.adminReportsPeriodLateNight
}
