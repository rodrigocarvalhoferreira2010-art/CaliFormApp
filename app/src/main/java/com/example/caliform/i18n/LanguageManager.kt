package com.example.caliform.i18n

import android.content.Context
import com.example.caliform.data.CaliformPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class LanguageManager(private val context: Context) {

    private val langPrefs by lazy {
        context.getSharedPreferences("caliform_lang_prefs", Context.MODE_PRIVATE)
    }

    private val _currentLanguage = MutableStateFlow(loadInitialLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _currentLanguageCode = MutableStateFlow(_currentLanguage.value.code)
    val currentLanguageCode: StateFlow<String> = _currentLanguageCode.asStateFlow()

    private val _currentStrings = MutableStateFlow(stringsFor(_currentLanguage.value))
    val currentStrings: StateFlow<AppStrings> = _currentStrings.asStateFlow()

    private fun loadInitialLanguage(): AppLanguage {
        val lastCode = runCatching { langPrefs.getString("last_lang", null) }.getOrNull()
        return AppLanguage.fromCode(lastCode) ?: AppLanguage.detectDeviceLanguage()
    }

    fun loadCachedLanguageForAccount(uid: String?, email: String?): AppLanguage? {
        if (!uid.isNullOrBlank()) {
            val byUid = AppLanguage.fromCode(langPrefs.getString("lang_uid_$uid", null))
            if (byUid != null) return byUid
        }
        val cleanEmail = email?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (cleanEmail.isNotBlank()) {
            val byEmail = AppLanguage.fromCode(langPrefs.getString("lang_email_$cleanEmail", null))
            if (byEmail != null) return byEmail
        }
        return null
    }

    fun applyLanguage(
        language: AppLanguage,
        uid: String? = null,
        email: String? = null
    ): Boolean {
        val changed = _currentLanguage.value != language
        _currentLanguage.value = language
        _currentLanguageCode.value = language.code
        _currentStrings.value = stringsFor(language)

        val editor = langPrefs.edit().putString("last_lang", language.code)
        if (!uid.isNullOrBlank()) {
            editor.putString("lang_uid_$uid", language.code)
        }
        val cleanEmail = email?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (cleanEmail.isNotBlank()) {
            editor.putString("lang_email_$cleanEmail", language.code)
        }
        editor.apply()
        CaliformPreferences.saveActiveLanguageFast(context, language.code)
        return changed
    }

    fun clearAll() {
        langPrefs.edit().clear().apply()
    }
}
