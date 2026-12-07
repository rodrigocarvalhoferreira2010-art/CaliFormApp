package com.example.caliform.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.AlarmManagerCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.caliform.data.CaliformPreferences
import java.util.concurrent.TimeUnit

object MotivationScheduler {

    private const val TAG = "CaliFormNotifSched"
    private const val ALARM_REQUEST_CODE = 4401
    const val UNIQUE_ONESHOT_WORK_NAME = "caliform_daily_motivation_oneshot"
    const val LEGACY_PERIODIC_WORK_NAME = "caliform_daily_motivation_work"

    fun scheduleOrCancel(context: Context, enabled: Boolean) {
        if (!enabled) {
            cancelAll(context)
            CaliformPreferences.recordScheduleDiagnosticFast(context, 0L, "DISABLED")
            Log.i(TAG, "Lembrete diario desativado; alarmes e workers cancelados.")
            return
        }

        val timeZone = CaliformPreferences.getEffectiveTimeZoneFast(context)
        val (targetHour, targetMinute) = CaliformPreferences.getReminderTimeFast(context)
        val nowMillis = System.currentTimeMillis()
        val triggerAtMillis = NotificationSchedulePlanner.computeNextTriggerMillis(
            targetHour = targetHour,
            targetMinute = targetMinute,
            timeZone = timeZone,
            nowMillis = nowMillis
        )

        scheduleAlarm(context, triggerAtMillis)
        scheduleBackupOneShotWork(context, triggerAtMillis, nowMillis)

        CaliformPreferences.recordScheduleDiagnosticFast(
            context = context,
            nextScheduledMillis = triggerAtMillis,
            status = "SCHEDULED"
        )
        Log.i(
            TAG,
            "Agendado para ${NotificationSchedulePlanner.formatLocalDateTime(triggerAtMillis, timeZone)} " +
                "(delayMin=${TimeUnit.MILLISECONDS.toMinutes((triggerAtMillis - nowMillis).coerceAtLeast(0L))})"
        )
    }

    fun cancelAll(context: Context) {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val pendingIntent = buildAlarmPendingIntent(context)
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        runCatching {
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork(UNIQUE_ONESHOT_WORK_NAME)
            wm.cancelUniqueWork(LEGACY_PERIODIC_WORK_NAME)
        }
    }

    fun handleTrigger(context: Context, triggerSource: String) {
        val flags = CaliformPreferences.getNotificationFlagsFast(context)
        if (!flags.notifMotivacao) {
            cancelAll(context)
            return
        }

        val nowMillis = System.currentTimeMillis()
        val timeZone = CaliformPreferences.getEffectiveTimeZoneFast(context)

        // Guarda estrita contra entrega noturna por Doze/Maintenance Window (inclui 02:00-04:00)
        if (NotificationSchedulePlanner.isInQuietHours(nowMillis, timeZone)) {
            val formatted = NotificationSchedulePlanner.formatLocalDateTime(nowMillis, timeZone)
            Log.w(TAG, "Disparo bloqueado na janela noturna [$formatted] via $triggerSource; a reagendar para horario diurno.")
            CaliformPreferences.recordScheduleDiagnosticFast(
                context = context,
                nextScheduledMillis = 0L,
                status = "SUPPRESSED_NIGHT_WINDOW ($triggerSource)"
            )
            scheduleOrCancel(context, enabled = true)
            return
        }

        val dayKey = NotificationSchedulePlanner.localDayKey(nowMillis, timeZone)
        val alreadySentToday = CaliformPreferences.getLastMotivationDayKeyFast(context) == dayKey
        val trainedToday = CaliformPreferences.wasWorkoutDoneToday(context, nowMillis, timeZone)

        when {
            alreadySentToday -> {
                Log.i(TAG, "Notificacao de $dayKey ja entregue hoje; a agendar dia seguinte.")
            }
            trainedToday -> {
                Log.i(TAG, "Atleta ja treinou hoje ($dayKey); lembrete dispensado.")
                CaliformPreferences.markMotivationSentForDayFast(
                    context = context,
                    dayKey = dayKey,
                    deliveryMillis = nowMillis,
                    status = "SKIPPED_ALREADY_TRAINED"
                )
            }
            else -> {
                CaliFormNotificationManager.showDailyMotivationNotification(context)
                CaliformPreferences.markMotivationSentForDayFast(
                    context = context,
                    dayKey = dayKey,
                    deliveryMillis = nowMillis,
                    status = "DELIVERED ($triggerSource)"
                )
                Log.i(
                    TAG,
                    "Notificacao entregue as ${NotificationSchedulePlanner.formatLocalDateTime(nowMillis, timeZone)} via $triggerSource"
                )
            }
        }

        // Reagendar proximo dia diretamente para o fuso horario local sem acumular deriva de 24h
        scheduleOrCancel(context, enabled = true)
    }

    private fun scheduleAlarm(context: Context, triggerAtMillis: Long) {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = buildAlarmPendingIntent(context)
            val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                AlarmManagerCompat.canScheduleExactAlarms(alarmManager)

            if (canUseExact) {
                AlarmManagerCompat.setExactAndAllowWhileIdle(
                    alarmManager,
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                AlarmManagerCompat.setAndAllowWhileIdle(
                    alarmManager,
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }.onFailure { err ->
            Log.w(TAG, "Falha ao agendar AlarmManager: ${err.message}")
        }
    }

    private fun scheduleBackupOneShotWork(
        context: Context,
        triggerAtMillis: Long,
        nowMillis: Long
    ) {
        runCatching {
            // Pequeno buffer de 4 minutos para servir de rede de seguranca sem colidir com o alarme
            val delayMillis = (triggerAtMillis - nowMillis + 240_000L).coerceAtLeast(60_000L)
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork(LEGACY_PERIODIC_WORK_NAME)

            val request = OneTimeWorkRequestBuilder<MotivationWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build()

            wm.enqueueUniqueWork(
                UNIQUE_ONESHOT_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }.onFailure { err ->
            Log.w(TAG, "Falha ao enfileirar WorkManager de backup: ${err.message}")
        }
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MotivationAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
