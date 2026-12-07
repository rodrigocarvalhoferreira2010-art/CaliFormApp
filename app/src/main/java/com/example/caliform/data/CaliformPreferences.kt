package com.example.caliform.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.caliform.location.LocationTimezoneResult
import com.example.caliform.location.TimezoneGeoResolver
import com.example.caliform.model.Equipment
import com.example.caliform.notifications.NotificationSchedulePlanner
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone

private val Context.califormSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "caliform_settings"
)

data class LocalSettingsState(
    val tema: String = "dark",
    val descansoPadraoSegundos: Int = 60,
    val somCronometro: Boolean = true,
    val vibracaoCronometro: Boolean = true,
    val manterEcraLigado: Boolean = true,
    val aparelhosHabituais: List<String> = CaliformPreferences.DEFAULT_EQUIPMENT_LABELS,
    val nivelBase: String = "Iniciante",
    val limitacaoFisica: String = "",
    val rankingAnonimo: Boolean = false,
    val notifMensagens: Boolean = true,
    val notifMotivacao: Boolean = true,
    val notifAtualizacoes: Boolean = true,
    val zonaHoraria: String = "",
    val localizacaoTexto: String = "",
    val notifHora: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR,
    val notifMinuto: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE
)

data class FastNotificationFlags(
    val notifMensagens: Boolean = true,
    val notifMotivacao: Boolean = true,
    val notifAtualizacoes: Boolean = true
)

data class NotificationDiagnosticsSnapshot(
    val timeZoneId: String = TimeZone.getDefault().id,
    val utcOffsetLabel: String = TimezoneGeoResolver.formatUtcOffset(TimeZone.getDefault()),
    val locationLabel: String = "",
    val locationSource: String = TimezoneGeoResolver.SOURCE_DEVICE_FALLBACK,
    val reminderHour: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR,
    val reminderMinute: Int = NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE,
    val nextScheduledMillis: Long = 0L,
    val lastDeliveryMillis: Long = 0L,
    val lastDeliveryStatus: String = "IDLE"
)

object CaliformPreferences {
    private const val THEME_FAST_PREFS = "caliform_theme_fast_cache"
    private const val THEME_FAST_KEY = "active_theme_mode"
    private const val LAST_WORKOUT_MILLIS_KEY = "last_workout_millis"
    private const val NOTIF_MESSAGES_FAST_KEY = "notif_messages_fast"
    private const val NOTIF_MOTIVATION_FAST_KEY = "notif_motivation_fast"
    private const val NOTIF_UPDATES_FAST_KEY = "notif_updates_fast"
    private const val ACTIVE_LANGUAGE_FAST_KEY = "active_language_fast"

    private const val SYNCED_TIMEZONE_ID_KEY = "synced_timezone_id"
    private const val SYNCED_LOCATION_LABEL_KEY = "synced_location_label"
    private const val SYNCED_LOCATION_SOURCE_KEY = "synced_location_source"
    private const val NOTIF_HOUR_KEY = "notif_motivation_hour"
    private const val NOTIF_MINUTE_KEY = "notif_motivation_minute"
    private const val LAST_MOTIVATION_DAY_KEY = "last_motivation_day_key"
    private const val NEXT_SCHEDULED_MILLIS_KEY = "next_scheduled_motivation_millis"
    private const val LAST_DELIVERY_MILLIS_KEY = "last_motivation_delivery_millis"
    private const val LAST_DELIVERY_STATUS_KEY = "last_motivation_delivery_status"
    private const val LAST_SEEN_BROADCAST_ID_KEY = "last_seen_broadcast_id"

    val DEFAULT_EQUIPMENT_LABELS: List<String> = listOf(
        "Barra Baixa (1.75m)",
        "Barra Alta (2.25m)",
        "Barras Paralelas (1.00m)",
        "Banco Inclinado de Abdominais",
        "Solo"
    )

    val BASE_LEVEL_OPTIONS: List<String> = listOf(
        "Iniciante",
        "Intermédio",
        "Avançado"
    )

    val REST_DURATION_OPTIONS: List<Int> = listOf(45, 60, 90, 120)

    val REMINDER_TIME_OPTIONS: List<Pair<Int, Int>> = listOf(
        9 to 0,
        12 to 30,
        18 to 30,
        20 to 0
    )

    private fun prefix(uid: String?): String =
        if (uid.isNullOrBlank()) "guest_" else "${uid}_"

    private fun keyTheme(uid: String?) = stringPreferencesKey("${prefix(uid)}tema")
    private fun keyRest(uid: String?) = intPreferencesKey("${prefix(uid)}descanso_segundos")
    private fun keySound(uid: String?) = booleanPreferencesKey("${prefix(uid)}som_cronometro")
    private fun keyVibration(uid: String?) = booleanPreferencesKey("${prefix(uid)}vibracao_cronometro")
    private fun keyKeepScreen(uid: String?) = booleanPreferencesKey("${prefix(uid)}manter_ecra_ligado")
    private fun keyEquipment(uid: String?) = stringPreferencesKey("${prefix(uid)}aparelhos_habituais")
    private fun keyBaseLevel(uid: String?) = stringPreferencesKey("${prefix(uid)}nivel_base")
    private fun keyLimitation(uid: String?) = stringPreferencesKey("${prefix(uid)}limitacao_fisica")
    private fun keyAnonymous(uid: String?) = booleanPreferencesKey("${prefix(uid)}ranking_anonimo")
    private fun keyNotifMessages(uid: String?) = booleanPreferencesKey("${prefix(uid)}notif_mensagens")
    private fun keyNotifMotivation(uid: String?) = booleanPreferencesKey("${prefix(uid)}notif_motivacao")
    private fun keyNotifUpdates(uid: String?) = booleanPreferencesKey("${prefix(uid)}notif_atualizacoes")
    private fun keyTimeZoneId(uid: String?) = stringPreferencesKey("${prefix(uid)}zona_horaria")
    private fun keyLocationLabel(uid: String?) = stringPreferencesKey("${prefix(uid)}localizacao_texto")
    private fun keyNotifHour(uid: String?) = intPreferencesKey("${prefix(uid)}notif_hora")
    private fun keyNotifMinute(uid: String?) = intPreferencesKey("${prefix(uid)}notif_minuto")

    fun getCachedDarkTheme(context: Context): Boolean {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            prefs.getString(THEME_FAST_KEY, "dark") != "light"
        }.getOrDefault(true)
    }

    fun cacheDarkThemeFast(context: Context, tema: String) {
        val normalized = if (tema == "light") "light" else "dark"
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(THEME_FAST_KEY, normalized)
                .apply()
        }
    }

    fun saveLastWorkoutTimestamp(context: Context, timestampMillis: Long) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong(LAST_WORKOUT_MILLIS_KEY, timestampMillis)
                .apply()
        }
    }

    fun wasWorkoutDoneToday(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = getEffectiveTimeZoneFast(context)
    ): Boolean {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            val lastMillis = prefs.getLong(LAST_WORKOUT_MILLIS_KEY, 0L)
            if (lastMillis <= 0L) return false
            val calLast = Calendar.getInstance(timeZone).apply { timeInMillis = lastMillis }
            val calNow = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
            calLast.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) &&
                calLast.get(Calendar.DAY_OF_YEAR) == calNow.get(Calendar.DAY_OF_YEAR)
        }.getOrDefault(false)
    }

    fun saveNotificationFlagsFast(
        context: Context,
        notifMensagens: Boolean,
        notifMotivacao: Boolean,
        notifAtualizacoes: Boolean
    ) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(NOTIF_MESSAGES_FAST_KEY, notifMensagens)
                .putBoolean(NOTIF_MOTIVATION_FAST_KEY, notifMotivacao)
                .putBoolean(NOTIF_UPDATES_FAST_KEY, notifAtualizacoes)
                .apply()
        }
    }

    fun getNotificationFlagsFast(context: Context): FastNotificationFlags {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            FastNotificationFlags(
                notifMensagens = prefs.getBoolean(NOTIF_MESSAGES_FAST_KEY, true),
                notifMotivacao = prefs.getBoolean(NOTIF_MOTIVATION_FAST_KEY, true),
                notifAtualizacoes = prefs.getBoolean(NOTIF_UPDATES_FAST_KEY, true)
            )
        }.getOrDefault(FastNotificationFlags())
    }

    fun saveTimezoneSyncFast(context: Context, result: LocationTimezoneResult) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(SYNCED_TIMEZONE_ID_KEY, result.timeZoneId)
                .putString(SYNCED_LOCATION_LABEL_KEY, result.locationLabel)
                .putString(SYNCED_LOCATION_SOURCE_KEY, result.source)
                .apply()
        }
    }

    fun saveReminderTimeFast(context: Context, hour: Int, minute: Int) {
        val (safeHour, safeMinute) = NotificationSchedulePlanner.sanitizeTargetTime(hour, minute)
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt(NOTIF_HOUR_KEY, safeHour)
                .putInt(NOTIF_MINUTE_KEY, safeMinute)
                .apply()
        }
    }

    fun getReminderTimeFast(context: Context): Pair<Int, Int> {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            val h = prefs.getInt(NOTIF_HOUR_KEY, NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR)
            val m = prefs.getInt(NOTIF_MINUTE_KEY, NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE)
            NotificationSchedulePlanner.sanitizeTargetTime(h, m)
        }.getOrDefault(
            NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR to NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE
        )
    }

    fun getEffectiveTimeZoneFast(context: Context): TimeZone {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            val rawZone = prefs.getString(SYNCED_TIMEZONE_ID_KEY, null)
            TimezoneGeoResolver.safeTimeZone(rawZone, TimeZone.getDefault())
        }.getOrDefault(TimeZone.getDefault())
    }

    fun getLastMotivationDayKeyFast(context: Context): String {
        return runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .getString(LAST_MOTIVATION_DAY_KEY, "")
                .orEmpty()
        }.getOrDefault("")
    }

    fun markMotivationSentForDayFast(
        context: Context,
        dayKey: String,
        deliveryMillis: Long,
        status: String
    ) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(LAST_MOTIVATION_DAY_KEY, dayKey)
                .putLong(LAST_DELIVERY_MILLIS_KEY, deliveryMillis)
                .putString(LAST_DELIVERY_STATUS_KEY, status)
                .apply()
        }
    }

    fun recordScheduleDiagnosticFast(
        context: Context,
        nextScheduledMillis: Long,
        status: String? = null
    ) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong(NEXT_SCHEDULED_MILLIS_KEY, nextScheduledMillis)
                .apply {
                    if (!status.isNullOrBlank()) {
                        putString(LAST_DELIVERY_STATUS_KEY, status)
                    }
                }
                .apply()
        }
    }

    fun getNotificationDiagnosticsFast(context: Context): NotificationDiagnosticsSnapshot {
        return runCatching {
            val prefs = context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
            val tz = getEffectiveTimeZoneFast(context)
            val (h, m) = getReminderTimeFast(context)
            NotificationDiagnosticsSnapshot(
                timeZoneId = tz.id,
                utcOffsetLabel = TimezoneGeoResolver.formatUtcOffset(tz),
                locationLabel = prefs.getString(SYNCED_LOCATION_LABEL_KEY, "").orEmpty(),
                locationSource = prefs.getString(SYNCED_LOCATION_SOURCE_KEY, TimezoneGeoResolver.SOURCE_DEVICE_FALLBACK)
                    .orEmpty()
                    .ifBlank { TimezoneGeoResolver.SOURCE_DEVICE_FALLBACK },
                reminderHour = h,
                reminderMinute = m,
                nextScheduledMillis = prefs.getLong(NEXT_SCHEDULED_MILLIS_KEY, 0L),
                lastDeliveryMillis = prefs.getLong(LAST_DELIVERY_MILLIS_KEY, 0L),
                lastDeliveryStatus = prefs.getString(LAST_DELIVERY_STATUS_KEY, "IDLE").orEmpty().ifBlank { "IDLE" }
            )
        }.getOrDefault(NotificationDiagnosticsSnapshot())
    }

    fun saveActiveLanguageFast(context: Context, langCode: String) {
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(ACTIVE_LANGUAGE_FAST_KEY, langCode)
                .apply()
        }
    }

    fun getActiveLanguageFast(context: Context): String {
        return runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .getString(ACTIVE_LANGUAGE_FAST_KEY, "pt-PT")
                .orEmpty()
                .ifBlank { "pt-PT" }
        }.getOrDefault("pt-PT")
    }

    fun getLastSeenBroadcastIdFast(context: Context): String {
        return runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .getString(LAST_SEEN_BROADCAST_ID_KEY, "")
                .orEmpty()
        }.getOrDefault("")
    }

    fun saveLastSeenBroadcastIdFast(context: Context, broadcastId: String) {
        if (broadcastId.isBlank()) return
        runCatching {
            context.getSharedPreferences(THEME_FAST_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(LAST_SEEN_BROADCAST_ID_KEY, broadcastId)
                .apply()
        }
    }

    suspend fun readSettings(context: Context, uid: String?): LocalSettingsState {
        return runCatching {
            val prefs = context.califormSettingsDataStore.data.first()
            val rawEquip = prefs[keyEquipment(uid)]
            val parsedEquip = if (rawEquip.isNullOrBlank()) {
                DEFAULT_EQUIPMENT_LABELS
            } else {
                rawEquip.split("|").map { it.trim() }.filter { it.isNotBlank() }
                    .ifEmpty { DEFAULT_EQUIPMENT_LABELS }
            }
            val tema = if (prefs[keyTheme(uid)] == "light") "light" else "dark"
            val rest = (prefs[keyRest(uid)] ?: 60).let { if (it in REST_DURATION_OPTIONS) it else 60 }
            val level = prefs[keyBaseLevel(uid)].orEmpty().let {
                if (it in BASE_LEVEL_OPTIONS) it else "Iniciante"
            }
            val (safeHour, safeMinute) = NotificationSchedulePlanner.sanitizeTargetTime(
                prefs[keyNotifHour(uid)] ?: NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR,
                prefs[keyNotifMinute(uid)] ?: NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE
            )
            LocalSettingsState(
                tema = tema,
                descansoPadraoSegundos = rest,
                somCronometro = prefs[keySound(uid)] ?: true,
                vibracaoCronometro = prefs[keyVibration(uid)] ?: true,
                manterEcraLigado = prefs[keyKeepScreen(uid)] ?: true,
                aparelhosHabituais = parsedEquip,
                nivelBase = level,
                limitacaoFisica = prefs[keyLimitation(uid)].orEmpty().take(200),
                rankingAnonimo = prefs[keyAnonymous(uid)] ?: false,
                notifMensagens = prefs[keyNotifMessages(uid)] ?: true,
                notifMotivacao = prefs[keyNotifMotivation(uid)] ?: true,
                notifAtualizacoes = prefs[keyNotifUpdates(uid)] ?: true,
                zonaHoraria = prefs[keyTimeZoneId(uid)].orEmpty().take(64),
                localizacaoTexto = prefs[keyLocationLabel(uid)].orEmpty().take(120),
                notifHora = safeHour,
                notifMinuto = safeMinute
            )
        }.getOrDefault(LocalSettingsState())
    }

    suspend fun saveSettings(context: Context, uid: String?, settings: LocalSettingsState) {
        val cleanTheme = if (settings.tema == "light") "light" else "dark"
        val cleanRest = if (settings.descansoPadraoSegundos in REST_DURATION_OPTIONS) settings.descansoPadraoSegundos else 60
        val cleanEquip = settings.aparelhosHabituais.filter { it in DEFAULT_EQUIPMENT_LABELS }
            .ifEmpty { DEFAULT_EQUIPMENT_LABELS }
        val cleanLevel = if (settings.nivelBase in BASE_LEVEL_OPTIONS) settings.nivelBase else "Iniciante"
        val cleanLimitation = settings.limitacaoFisica.trim().take(200)
        val cleanZone = settings.zonaHoraria.trim().take(64)
        val cleanLocation = settings.localizacaoTexto.trim().take(120)
        val (cleanHour, cleanMinute) = NotificationSchedulePlanner.sanitizeTargetTime(
            settings.notifHora,
            settings.notifMinuto
        )

        cacheDarkThemeFast(context, cleanTheme)
        saveNotificationFlagsFast(
            context = context,
            notifMensagens = settings.notifMensagens,
            notifMotivacao = settings.notifMotivacao,
            notifAtualizacoes = settings.notifAtualizacoes
        )
        saveReminderTimeFast(context, cleanHour, cleanMinute)
        if (cleanZone.isNotBlank()) {
            val tz = TimezoneGeoResolver.safeTimeZone(cleanZone)
            saveTimezoneSyncFast(
                context,
                LocationTimezoneResult(
                    timeZoneId = tz.id,
                    utcOffsetLabel = TimezoneGeoResolver.formatUtcOffset(tz),
                    locationLabel = cleanLocation,
                    source = getNotificationDiagnosticsFast(context).locationSource
                )
            )
        }
        runCatching {
            context.califormSettingsDataStore.edit { prefs ->
                prefs[keyTheme(uid)] = cleanTheme
                prefs[keyRest(uid)] = cleanRest
                prefs[keySound(uid)] = settings.somCronometro
                prefs[keyVibration(uid)] = settings.vibracaoCronometro
                prefs[keyKeepScreen(uid)] = settings.manterEcraLigado
                prefs[keyEquipment(uid)] = cleanEquip.joinToString("|")
                prefs[keyBaseLevel(uid)] = cleanLevel
                prefs[keyLimitation(uid)] = cleanLimitation
                prefs[keyAnonymous(uid)] = settings.rankingAnonimo
                prefs[keyNotifMessages(uid)] = settings.notifMensagens
                prefs[keyNotifMotivation(uid)] = settings.notifMotivacao
                prefs[keyNotifUpdates(uid)] = settings.notifAtualizacoes
                prefs[keyTimeZoneId(uid)] = cleanZone
                prefs[keyLocationLabel(uid)] = cleanLocation
                prefs[keyNotifHour(uid)] = cleanHour
                prefs[keyNotifMinute(uid)] = cleanMinute
            }
        }
    }

    suspend fun clearUserSettings(context: Context, uid: String?) {
        cacheDarkThemeFast(context, "dark")
        saveNotificationFlagsFast(context, notifMensagens = true, notifMotivacao = true, notifAtualizacoes = true)
        saveReminderTimeFast(
            context,
            NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR,
            NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE
        )
        runCatching {
            context.califormSettingsDataStore.edit { prefs ->
                prefs.remove(keyTheme(uid))
                prefs.remove(keyRest(uid))
                prefs.remove(keySound(uid))
                prefs.remove(keyVibration(uid))
                prefs.remove(keyKeepScreen(uid))
                prefs.remove(keyEquipment(uid))
                prefs.remove(keyBaseLevel(uid))
                prefs.remove(keyLimitation(uid))
                prefs.remove(keyAnonymous(uid))
                prefs.remove(keyNotifMessages(uid))
                prefs.remove(keyNotifMotivation(uid))
                prefs.remove(keyNotifUpdates(uid))
                prefs.remove(keyTimeZoneId(uid))
                prefs.remove(keyLocationLabel(uid))
                prefs.remove(keyNotifHour(uid))
                prefs.remove(keyNotifMinute(uid))
            }
        }
    }

    fun equipmentToLabel(equipment: Equipment): String = when (equipment) {
        Equipment.BARRA_175 -> "Barra Baixa (1.75m)"
        Equipment.BARRA_225 -> "Barra Alta (2.25m)"
        Equipment.PARALELAS_1M -> "Barras Paralelas (1.00m)"
        Equipment.BANCO_ABDOMINAIS -> "Banco Inclinado de Abdominais"
        Equipment.SOLO -> "Solo"
    }

    fun labelToEquipment(label: String): Equipment? = when (label.trim()) {
        "Barra Baixa (1.75m)" -> Equipment.BARRA_175
        "Barra Alta (2.25m)" -> Equipment.BARRA_225
        "Barras Paralelas (1.00m)" -> Equipment.PARALELAS_1M
        "Banco Inclinado de Abdominais" -> Equipment.BANCO_ABDOMINAIS
        "Solo" -> Equipment.SOLO
        else -> null
    }
}
