package com.example.caliform.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MotivationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        MotivationScheduler.handleTrigger(context.applicationContext, "AlarmManager")
    }
}
