package com.example.caliform.ai

import android.content.Context
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File

/**
 * Gestor central de limpeza e isolamento de sessoes das duas IAs do CaliForm.
 * - Garante a purga de residuos antigos de historico ('chat_history') na atualizacao de schema.
 * - Permite reiniciar separadamente a IA Coach (utilizador) e a IA de Relatorios (administrador).
 * - Nunca partilha nem transfere cache entre as duas IAs.
 */
object AiResetManager {

    private const val PREFS_ISOLATION = "caliform_ai_isolation_store"
    private const val KEY_ISOLATION_VERSION = "ai_isolation_schema_version"
    private const val KEY_LAST_PURGE_MILLIS = "ai_last_purge_millis"
    const val CURRENT_ISOLATION_SCHEMA_VERSION = 2

    private val LEGACY_PREFS_FILES = listOf(
        "chat_history",
        "caliform_chat_history",
        "ai_coach_cache",
        "gemini_chat_cache",
        "admin_ai_cache"
    )

    private val LEGACY_CACHE_KEYS = listOf(
        "chat_history",
        "coach_chat_history",
        "admin_reports_chat_history",
        "ai_context_cache",
        "gemini_last_context"
    )

    /**
     * Limpa quaisquer caches legados de 'chat_history' anteriores a este isolamento
     * caso a versao de schema ainda nao tenha sido aplicada neste dispositivo.
     */
    fun purgeLegacyResiduesIfNeeded(context: Context): Boolean {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_ISOLATION, Context.MODE_PRIVATE)
            val savedVersion = prefs.getInt(KEY_ISOLATION_VERSION, 0)
            if (savedVersion >= CURRENT_ISOLATION_SCHEMA_VERSION) {
                return@runCatching false
            }
            purgeLegacyCachesInternal(context)
            prefs.edit()
                .putInt(KEY_ISOLATION_VERSION, CURRENT_ISOLATION_SCHEMA_VERSION)
                .putLong(KEY_LAST_PURGE_MILLIS, System.currentTimeMillis())
                .apply()
            true
        }.getOrDefault(false)
    }

    fun getIsolationSchemaVersion(context: Context): Int {
        return runCatching {
            context.getSharedPreferences(PREFS_ISOLATION, Context.MODE_PRIVATE)
                .getInt(KEY_ISOLATION_VERSION, 0)
        }.getOrDefault(0)
    }

    fun getLastPurgeMillis(context: Context): Long {
        return runCatching {
            context.getSharedPreferences(PREFS_ISOLATION, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_PURGE_MILLIS, 0L)
        }.getOrDefault(0L)
    }

    fun resetCoachSession(
        context: Context,
        coachMessagesFlow: MutableStateFlow<List<ChatMessage>>,
        reinitIntro: () -> Unit
    ) {
        purgeLegacyCachesInternal(context)
        coachMessagesFlow.value = emptyList()
        reinitIntro()
        recordResetTimestamp(context)
    }

    fun resetAdminReportsSession(
        context: Context,
        reportsMessagesFlow: MutableStateFlow<List<AdminReportMessage>>
    ) {
        purgeLegacyCachesInternal(context)
        reportsMessagesFlow.value = emptyList()
        recordResetTimestamp(context)
    }

    fun resetAllAiSessions(
        context: Context,
        coachMessagesFlow: MutableStateFlow<List<ChatMessage>>,
        reportsMessagesFlow: MutableStateFlow<List<AdminReportMessage>>,
        reinitCoachIntro: () -> Unit
    ) {
        purgeLegacyCachesInternal(context)
        coachMessagesFlow.value = emptyList()
        reportsMessagesFlow.value = emptyList()
        reinitCoachIntro()
        recordResetTimestamp(context)
    }

    private fun recordResetTimestamp(context: Context) {
        runCatching {
            context.getSharedPreferences(PREFS_ISOLATION, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_ISOLATION_VERSION, CURRENT_ISOLATION_SCHEMA_VERSION)
                .putLong(KEY_LAST_PURGE_MILLIS, System.currentTimeMillis())
                .apply()
        }
    }

    private fun purgeLegacyCachesInternal(context: Context) {
        LEGACY_PREFS_FILES.forEach { prefsName ->
            runCatching {
                context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()
            }
        }
        runCatching {
            val fastPrefs = context.getSharedPreferences("caliform_theme_fast_cache", Context.MODE_PRIVATE)
            val editor = fastPrefs.edit()
            LEGACY_CACHE_KEYS.forEach { editor.remove(it) }
            editor.apply()
        }
        runCatching {
            listOf(context.filesDir, context.cacheDir).forEach { dir ->
                dir?.listFiles()?.forEach { file: File ->
                    val name = file.name.lowercase()
                    if (name.contains("chat_history") || name.contains("ai_cache") || name.contains("gemini_history")) {
                        file.deleteRecursively()
                    }
                }
            }
        }
    }
}
