package com.example.caliform.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.caliform.data.CaliformPreferences
import com.example.caliform.location.TimezoneGeoResolver

class BootAndTimezoneReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        if (action == Intent.ACTION_TIMEZONE_CHANGED || action == Intent.ACTION_TIME_CHANGED) {
            val deviceFallback = TimezoneGeoResolver.resolveDeviceFallback()
            CaliformPreferences.saveTimezoneSyncFast(appContext, deviceFallback)
            Log.i("CaliFormBootTz", "Alteracao de fuso/hora detetada ($action); a reagendar notificacoes.")
        }
        val flags = CaliformPreferences.getNotificationFlagsFast(appContext)
        MotivationScheduler.scheduleOrCancel(appContext, flags.notifMotivacao)
    }
}
