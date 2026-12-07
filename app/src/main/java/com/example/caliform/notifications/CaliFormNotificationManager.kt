package com.example.caliform.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.caliform.data.CaliformPreferences
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.stringsFor

object CaliFormNotificationManager {

    const val CHANNEL_MESSAGES = "caliform_messages"
    const val CHANNEL_MOTIVATION = "caliform_motivation"
    const val CHANNEL_UPDATES = "caliform_updates"

    private const val NOTIF_ID_MESSAGE_BASE = 2000
    private const val NOTIF_ID_MOTIVATION = 3001
    private const val NOTIF_ID_UPDATES = 4001

    private const val ACCENT_PURE_RED = 0xFFFF0505.toInt()
    private const val LARGE_ICON_PX = 128

    @Volatile
    private var cachedCfLargeIcon: Bitmap? = null

    fun createCfLargeIconBitmap(context: Context): Bitmap? {
        cachedCfLargeIcon?.takeIf { !it.isRecycled }?.let { return it }
        return runCatching {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.ic_logo_cf)
                ?: return@runCatching null
            val scaled = if (raw.width == LARGE_ICON_PX && raw.height == LARGE_ICON_PX) {
                raw
            } else {
                Bitmap.createScaledBitmap(raw, LARGE_ICON_PX, LARGE_ICON_PX, true).also {
                    if (it !== raw) raw.recycle()
                }
            }
            val output = Bitmap.createBitmap(LARGE_ICON_PX, LARGE_ICON_PX, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val rect = Rect(0, 0, LARGE_ICON_PX, LARGE_ICON_PX)
            val radius = LARGE_ICON_PX / 2f
            canvas.drawARGB(0, 0, 0, 0)
            canvas.drawCircle(radius, radius, radius, paint)
            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(scaled, rect, rect, paint)
            if (scaled !== output) scaled.recycle()
            cachedCfLargeIcon = output
            output
        }.getOrNull()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun resolveStrings(context: Context): AppStrings {
        val code = CaliformPreferences.getActiveLanguageFast(context)
        val lang = AppLanguage.fromCode(code) ?: AppLanguage.PT
        return stringsFor(lang)
    }

    fun ensureChannels(context: Context, strings: AppStrings = resolveStrings(context)) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val messagesChannel = NotificationChannel(
            CHANNEL_MESSAGES,
            strings.notifChannelMessagesTitle,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = strings.notifChannelMessagesDesc
        }

        val motivationChannel = NotificationChannel(
            CHANNEL_MOTIVATION,
            strings.notifChannelMotivationTitle,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = strings.notifChannelMotivationDesc
        }

        val updatesChannel = NotificationChannel(
            CHANNEL_UPDATES,
            strings.notifChannelUpdatesTitle,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = strings.notifChannelUpdatesDesc
        }

        manager.createNotificationChannels(
            listOf(messagesChannel, motivationChannel, updatesChannel)
        )
    }

    private fun buildContentPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showMessageNotification(
        context: Context,
        senderUid: String,
        senderName: String,
        previewText: String
    ) {
        val flags = CaliformPreferences.getNotificationFlagsFast(context)
        if (!flags.notifMensagens || !hasNotificationPermission(context)) return

        val strings = resolveStrings(context)
        ensureChannels(context, strings)

        val cleanName = senderName.trim().ifBlank { "Atleta CaliForm" }
        val cleanBody = previewText.trim().ifBlank { strings.notifNewMessageFallbackBody }

        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification_cf)
            .setColor(ACCENT_PURE_RED)
            .apply { createCfLargeIconBitmap(context)?.let { setLargeIcon(it) } }
            .setContentTitle(strings.formatNotifMessageTitle(cleanName))
            .setContentText(cleanBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildContentPendingIntent(context))
            .build()

        val notifId = NOTIF_ID_MESSAGE_BASE + (senderUid.hashCode() and 0x0FFF)
        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    fun showFriendRequestNotification(
        context: Context,
        requesterUid: String,
        requesterName: String
    ) {
        val flags = CaliformPreferences.getNotificationFlagsFast(context)
        if (!flags.notifMensagens || !hasNotificationPermission(context)) return

        val strings = resolveStrings(context)
        ensureChannels(context, strings)

        val cleanName = requesterName.trim().ifBlank { "Atleta CaliForm" }
        val body = strings.formatNotifFriendRequestBody(cleanName)

        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification_cf)
            .setColor(ACCENT_PURE_RED)
            .apply { createCfLargeIconBitmap(context)?.let { setLargeIcon(it) } }
            .setContentTitle(strings.notifFriendRequestTitle)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildContentPendingIntent(context))
            .build()

        val notifId = NOTIF_ID_MESSAGE_BASE + 500 + (requesterUid.hashCode() and 0x0FFF)
        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    fun showDailyMotivationNotification(
        context: Context,
        strings: AppStrings = resolveStrings(context)
    ) {
        val flags = CaliformPreferences.getNotificationFlagsFast(context)
        if (!flags.notifMotivacao || !hasNotificationPermission(context)) return

        ensureChannels(context, strings)

        val notification = NotificationCompat.Builder(context, CHANNEL_MOTIVATION)
            .setSmallIcon(R.drawable.ic_notification_cf)
            .setColor(ACCENT_PURE_RED)
            .apply { createCfLargeIconBitmap(context)?.let { setLargeIcon(it) } }
            .setContentTitle(strings.notifMotivationBodyTitle)
            .setContentText(strings.notifMotivationBodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(strings.notifMotivationBodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(buildContentPendingIntent(context))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_MOTIVATION, notification)
        }
    }

    fun showSystemUpdateNotification(
        context: Context,
        title: String,
        body: String
    ) {
        val flags = CaliformPreferences.getNotificationFlagsFast(context)
        if (!flags.notifAtualizacoes || !hasNotificationPermission(context)) return

        val strings = resolveStrings(context)
        ensureChannels(context, strings)

        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES)
            .setSmallIcon(R.drawable.ic_notification_cf)
            .setColor(ACCENT_PURE_RED)
            .apply { createCfLargeIconBitmap(context)?.let { setLargeIcon(it) } }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(buildContentPendingIntent(context))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_UPDATES, notification)
        }
    }

    fun showDiagnosticTestNotification(
        context: Context,
        locationSummary: String,
        zoneId: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        val strings = resolveStrings(context)
        ensureChannels(context, strings)

        val detail = if (locationSummary.isNotBlank()) {
            "$locationSummary ($zoneId)"
        } else {
            zoneId
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_MOTIVATION)
            .setSmallIcon(R.drawable.ic_notification_cf)
            .setColor(ACCENT_PURE_RED)
            .apply { createCfLargeIconBitmap(context)?.let { setLargeIcon(it) } }
            .setContentTitle(strings.notifMotivationBodyTitle)
            .setContentText("${strings.notifMotivationBodyText} [$detail]")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${strings.notifMotivationBodyText}\n$detail")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildContentPendingIntent(context))
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_MOTIVATION, notification)
            true
        }.getOrDefault(false)
    }
}
