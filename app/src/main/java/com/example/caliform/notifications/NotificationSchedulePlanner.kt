package com.example.caliform.notifications

import com.example.caliform.location.TimezoneGeoResolver
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object NotificationSchedulePlanner {

    const val DEFAULT_MOTIVATION_HOUR = 18
    const val DEFAULT_MOTIVATION_MINUTE = 30
    const val MIN_DAYTIME_HOUR = 8
    const val MAX_DAYTIME_HOUR = 21

    // Bloqueio noturno (00:00..07:59) para impedir disparos tardios de Doze entre 02:00 e 04:00.
    const val QUIET_START_HOUR = 0
    const val QUIET_END_HOUR_EXCLUSIVE = 8

    fun sanitizeTargetTime(hour: Int, minute: Int): Pair<Int, Int> {
        val safeHour = hour.coerceIn(MIN_DAYTIME_HOUR, MAX_DAYTIME_HOUR)
        val safeMinute = minute.coerceIn(0, 59)
        return safeHour to safeMinute
    }

    fun resolveEffectiveTimeZone(
        storedZoneId: String?,
        fallbackTimeZone: TimeZone = TimeZone.getDefault()
    ): TimeZone {
        return TimezoneGeoResolver.safeTimeZone(storedZoneId, fallbackTimeZone)
    }

    fun isInQuietHours(
        nowMillis: Long,
        timeZone: TimeZone
    ): Boolean {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return hour in QUIET_START_HOUR until QUIET_END_HOUR_EXCLUSIVE
    }

    fun computeNextTriggerMillis(
        targetHour: Int = DEFAULT_MOTIVATION_HOUR,
        targetMinute: Int = DEFAULT_MOTIVATION_MINUTE,
        timeZone: TimeZone = TimeZone.getDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val (safeHour, safeMinute) = sanitizeTargetTime(targetHour, targetMinute)
        val nextCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return nextCal.timeInMillis
    }

    fun localDayKey(
        millis: Long,
        timeZone: TimeZone
    ): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatLocalDateTime(
        millis: Long,
        timeZone: TimeZone,
        locale: Locale = Locale.getDefault()
    ): String {
        if (millis <= 0L) return "--"
        val fmt = SimpleDateFormat("dd/MM HH:mm", locale).apply {
            this.timeZone = timeZone
        }
        return "${fmt.format(Date(millis))} (${timeZone.id})"
    }

    fun formatHourMinute(hour: Int, minute: Int): String {
        val (h, m) = sanitizeTargetTime(hour, minute)
        return String.format(Locale.US, "%02d:%02d", h, m)
    }
}
