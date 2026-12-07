package com.example.caliform.i18n

import androidx.compose.runtime.Immutable
import java.util.Locale

@Immutable
data class AppLanguage(
    val code: String,
    val badge: String,
    val nativeName: String,
    val localeTag: String
) {
    val selectorLabel: String
        get() = "$badge - $nativeName"

    fun javaLocale(): Locale = Locale.forLanguageTag(localeTag)

    companion object {
        val PT = AppLanguage(code = "pt", badge = "PT", nativeName = "Português", localeTag = "pt-PT")
        val EN = AppLanguage(code = "en", badge = "EN", nativeName = "English", localeTag = "en-GB")
        val ES = AppLanguage(code = "es", badge = "ES", nativeName = "Español", localeTag = "es-ES")
        val FR = AppLanguage(code = "fr", badge = "FR", nativeName = "Français", localeTag = "fr-FR")
        val UK = AppLanguage(code = "uk", badge = "UK", nativeName = "Українська", localeTag = "uk-UA")
        val RU = AppLanguage(code = "ru", badge = "RU", nativeName = "Русский", localeTag = "ru-RU")

        val supportedLanguages: List<AppLanguage> = listOf(PT, EN, ES, FR, UK, RU)

        fun fromCode(raw: String?): AppLanguage? {
            val clean = raw?.trim()?.lowercase(Locale.ROOT)?.replace('_', '-') ?: return null
            if (clean.isBlank()) return null
            return when (clean) {
                "pt", "pt-pt", "pt-br" -> PT
                "en", "en-gb", "en-us", "en-au", "en-ca" -> EN
                "es", "es-es", "es-419", "es-mx", "es-ar" -> ES
                "fr", "fr-fr", "fr-ca" -> FR
                "uk", "uk-ua", "ua" -> UK
                "ru", "ru-ru" -> RU
                else -> when (clean.substringBefore('-')) {
                    "pt" -> PT
                    "en" -> EN
                    "es" -> ES
                    "fr" -> FR
                    "uk", "ua" -> UK
                    "ru" -> RU
                    else -> null
                }
            }
        }

        fun detectDeviceLanguage(locale: Locale = Locale.getDefault()): AppLanguage {
            val byTag = fromCode(locale.toLanguageTag())
            if (byTag != null) return byTag
            return fromCode(locale.language) ?: PT
        }
    }
}
