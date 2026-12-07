package com.example.caliform.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class MotivationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        MotivationScheduler.handleTrigger(applicationContext, "WorkManager")
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = MotivationScheduler.UNIQUE_ONESHOT_WORK_NAME

        fun computeInitialDelayToAfternoonMinutes(
            targetHour: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR,
            targetMinute: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE,
            nowMillis: Long = System.currentTimeMillis(),
            timeZone: TimeZone = TimeZone.getDefault()
        ): Long {
            val triggerMillis = NotificationSchedulePlanner.computeNextTriggerMillis(
                targetHour = targetHour,
                targetMinute = targetMinute,
                timeZone = timeZone,
                nowMillis = nowMillis
            )
            val diffMs = (triggerMillis - nowMillis).coerceAtLeast(60_000L)
            return TimeUnit.MILLISECONDS.toMinutes(diffMs).coerceAtLeast(1L)
        }

        fun enqueueOrCancelMotivationWork(context: Context, enabled: Boolean) {
            MotivationScheduler.scheduleOrCancel(context, enabled)
        }
    }
}
