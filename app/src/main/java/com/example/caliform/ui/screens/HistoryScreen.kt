package com.example.caliform.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.UserProfile
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date

@Composable
fun HistoryScreen(
    currentUser: UserProfile,
    historyList: List<HistoryRecord>,
    onClearHistory: () -> Unit,
    onRepeatWorkout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
    ) {
        // Estatísticas do Aluno (exclusivas de treinos cronometrados e missões IA)
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${strings.historyHeaderPrefix} • ${currentUser.name.uppercase()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = strings.historyTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    HistoryStat(label = strings.completedLabel, value = "${currentUser.totalWorkoutsCompleted}")
                    HistoryStat(label = strings.statMinutes, value = "${currentUser.totalMinutesTrained}m")
                    HistoryStat(label = strings.statStreak, value = "${currentUser.currentStreakDays} ${strings.daysUnit}")
                    HistoryStat(label = strings.statMastered, value = "${currentUser.masteredExerciseIds.size}")
                }
            }
        }

        // Título da Seção e Ação Limpar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${historyList.size} ${strings.sessionsCountSuffix}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextMuted,
                letterSpacing = 0.8.sp
            )

            if (historyList.isNotEmpty()) {
                Text(
                    text = strings.clearAllText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF5252),
                    modifier = Modifier
                        .clickable { showClearConfirm = true }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("clear_history_button")
                )
            }
        }

        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = CaliTextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.noWorkoutsRecorded,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CaliTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.doWorkoutToRecord,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("history_list")
            ) {
                items(historyList, key = { it.id }) { record ->
                    HistoryCardPt(
                        record = record,
                        strings = strings,
                        language = language,
                        onRepeat = { onRepeatWorkout(record.workoutTitle) }
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = CaliSurfaceDark,
            title = {
                Text(strings.clearHistoryDialogTitle, color = CaliTextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(strings.clearHistoryDialogBody, color = CaliTextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text(strings.clearAction, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancelAction, color = CaliTextSecondary)
                }
            }
        )
    }
}

@Composable
fun HistoryCardPt(
    record: HistoryRecord,
    strings: AppStrings = LocalAppStrings.current,
    language: AppLanguage = LocalAppLanguage.current,
    onRepeat: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            .testTag("history_card_${record.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatHistoryRecordDate(record.timestampMillis, strings, language),
                    fontSize = 12.sp,
                    color = CaliTextMuted,
                    fontWeight = FontWeight.SemiBold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CaliNeonLime.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${record.durationMinutes} MIN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliNeonLime
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = record.workoutTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CaliTextPrimary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                (1..5).forEach { star ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (star <= record.ratingStars) CaliNeonLime else CaliBorder,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (record.completedExerciseNames.isNotEmpty()) {
                Text(
                    text = record.completedExerciseNames.joinToString(", "),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (record.notes.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CaliSurfaceElevated)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "\"${record.notes}\"",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = CaliTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = CaliTextPrimary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = CaliTextSecondary
        )
    }
}

private fun formatHistoryRecordDate(
    timestampMillis: Long,
    strings: AppStrings,
    language: AppLanguage
): String {
    val cal = Calendar.getInstance()
    val nowYear = cal.get(Calendar.YEAR)
    val nowDay = cal.get(Calendar.DAY_OF_YEAR)

    val recCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val recYear = recCal.get(Calendar.YEAR)
    val recDay = recCal.get(Calendar.DAY_OF_YEAR)

    val locale = language.javaLocale()
    val (datePart, timeStr) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val zoned = Instant.ofEpochMilli(timestampMillis).atZone(ZoneId.systemDefault())
        zoned.format(DateTimeFormatter.ofPattern("dd/MM", locale)) to
            zoned.format(DateTimeFormatter.ofPattern("HH:mm", locale))
    } else {
        val dt = Date(timestampMillis)
        SimpleDateFormat("dd/MM", locale).format(dt) to
            SimpleDateFormat("HH:mm", locale).format(dt)
    }

    if (nowYear == recYear && nowDay == recDay) {
        return "${strings.todayLabel} • $timeStr"
    }
    val yesterdayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (yesterdayCal.get(Calendar.YEAR) == recYear &&
        yesterdayCal.get(Calendar.DAY_OF_YEAR) == recDay
    ) {
        return "${strings.yesterdayLabel} • $timeStr"
    }

    val dayAbbrev = when (recCal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> strings.weekDays.getOrElse(0) { "Seg" }
        Calendar.TUESDAY -> strings.weekDays.getOrElse(1) { "Ter" }
        Calendar.WEDNESDAY -> strings.weekDays.getOrElse(2) { "Qua" }
        Calendar.THURSDAY -> strings.weekDays.getOrElse(3) { "Qui" }
        Calendar.FRIDAY -> strings.weekDays.getOrElse(4) { "Sex" }
        Calendar.SATURDAY -> strings.weekDays.getOrElse(5) { "Sáb" }
        Calendar.SUNDAY -> strings.weekDays.getOrElse(6) { "Dom" }
        else -> ""
    }
    return "$dayAbbrev, $datePart • $timeStr"
}
