package com.example.caliform.location

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.ZoneId
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

data class LocationTimezoneResult(
    val timeZoneId: String,
    val utcOffsetLabel: String,
    val locationLabel: String,
    val source: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val syncedAtMillis: Long = System.currentTimeMillis()
)

object TimezoneGeoResolver {

    const val SOURCE_FUSED_GEOCODER = "fused_gps_geocoder"
    const val SOURCE_FUSED_COORDS = "fused_gps_coords"
    const val SOURCE_DEVICE_FALLBACK = "device_timezone_fallback"

    fun resolveFromCoordinates(
        latitude: Double,
        longitude: Double,
        countryCode: String? = null,
        locality: String? = null,
        adminArea: String? = null,
        countryName: String? = null,
        fallbackTimeZone: TimeZone = TimeZone.getDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): LocationTimezoneResult {
        val cleanCountry = countryCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
        val mappedZoneId = resolveZoneIdForCountryAndCoords(
            countryCode = cleanCountry,
            latitude = latitude,
            longitude = longitude,
            fallbackTimeZone = fallbackTimeZone,
            nowMillis = nowMillis
        )
        val tz = safeTimeZone(mappedZoneId, fallbackTimeZone)
        val label = buildLocationLabel(
            locality = locality,
            adminArea = adminArea,
            countryName = countryName,
            countryCode = cleanCountry,
            timeZone = tz
        )
        val source = if (cleanCountry.isNotBlank() || !locality.isNullOrBlank()) {
            SOURCE_FUSED_GEOCODER
        } else {
            SOURCE_FUSED_COORDS
        }
        return LocationTimezoneResult(
            timeZoneId = tz.id,
            utcOffsetLabel = formatUtcOffset(tz, nowMillis),
            locationLabel = label,
            source = source,
            latitude = latitude,
            longitude = longitude,
            syncedAtMillis = nowMillis
        )
    }

    fun resolveDeviceFallback(
        fallbackTimeZone: TimeZone = TimeZone.getDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): LocationTimezoneResult {
        val safeTz = safeTimeZone(fallbackTimeZone.id, TimeZone.getTimeZone("Europe/Lisbon"))
        val cityFromZone = safeTz.id.substringAfter('/', safeTz.id).replace('_', ' ')
        return LocationTimezoneResult(
            timeZoneId = safeTz.id,
            utcOffsetLabel = formatUtcOffset(safeTz, nowMillis),
            locationLabel = cityFromZone,
            source = SOURCE_DEVICE_FALLBACK,
            latitude = null,
            longitude = null,
            syncedAtMillis = nowMillis
        )
    }

    fun safeTimeZone(zoneId: String?, fallback: TimeZone = TimeZone.getDefault()): TimeZone {
        val trimmed = zoneId?.trim().orEmpty()
        if (trimmed.isBlank()) return fallback
        if (trimmed.equals("Europe/Kyiv", ignoreCase = true) ||
            trimmed.equals("Europe/Kiev", ignoreCase = true)
        ) {
            val available = TimeZone.getAvailableIDs()
            if ("Europe/Kyiv" in available) return TimeZone.getTimeZone("Europe/Kyiv")
            if ("Europe/Kiev" in available) return TimeZone.getTimeZone("Europe/Kiev")
        }
        val candidate = TimeZone.getTimeZone(trimmed)
        return if (candidate.id == "GMT" && !trimmed.equals("GMT", ignoreCase = true) && !trimmed.equals("UTC", ignoreCase = true)) {
            fallback
        } else {
            candidate
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun toZoneId(zoneId: String?): ZoneId {
        return runCatching {
            val tz = safeTimeZone(zoneId)
            ZoneId.of(tz.id)
        }.getOrElse { ZoneId.systemDefault() }
    }

    fun formatUtcOffset(timeZone: TimeZone, nowMillis: Long = System.currentTimeMillis()): String {
        val offsetMs = timeZone.getOffset(nowMillis)
        val totalMinutes = offsetMs / 60_000
        val sign = if (totalMinutes >= 0) "+" else "-"
        val absMinutes = abs(totalMinutes)
        val hours = absMinutes / 60
        val mins = absMinutes % 60
        return String.format(Locale.US, "UTC%s%02d:%02d", sign, hours, mins)
    }

    private fun resolveZoneIdForCountryAndCoords(
        countryCode: String,
        latitude: Double,
        longitude: Double,
        fallbackTimeZone: TimeZone,
        nowMillis: Long
    ): String {
        when (countryCode) {
            "PT" -> return when {
                longitude < -20.0 -> "Atlantic/Azores"
                latitude < 34.5 && longitude < -13.0 -> "Atlantic/Madeira"
                else -> "Europe/Lisbon"
            }
            "ES" -> return if (latitude < 30.5 && longitude < -12.0) {
                "Atlantic/Canary"
            } else {
                "Europe/Madrid"
            }
            "BR" -> return when {
                longitude < -67.0 -> "America/Rio_Branco"
                longitude < -54.0 -> "America/Manaus"
                longitude > -34.5 -> "America/Noronha"
                else -> "America/Sao_Paulo"
            }
            "US" -> return when {
                longitude < -150.0 -> "Pacific/Honolulu"
                latitude > 52.0 && longitude < -129.0 -> "America/Anchorage"
                longitude < -114.5 -> "America/Los_Angeles"
                longitude < -102.0 -> "America/Denver"
                longitude < -86.0 -> "America/Chicago"
                else -> "America/New_York"
            }
            "CA" -> return when {
                longitude < -115.0 -> "America/Vancouver"
                longitude < -101.0 -> "America/Edmonton"
                longitude < -88.0 -> "America/Winnipeg"
                longitude < -68.0 -> "America/Toronto"
                else -> "America/Halifax"
            }
            "MX" -> return if (longitude < -108.0) "America/Tijuana" else "America/Mexico_City"
            "RU" -> return when {
                longitude < 26.0 -> "Europe/Kaliningrad"
                longitude < 45.0 -> "Europe/Moscow"
                longitude < 55.0 -> "Europe/Samara"
                longitude < 68.0 -> "Asia/Yekaterinburg"
                longitude < 80.0 -> "Asia/Omsk"
                longitude < 98.0 -> "Asia/Krasnoyarsk"
                longitude < 115.0 -> "Asia/Irkutsk"
                longitude < 135.0 -> "Asia/Yakutsk"
                longitude < 150.0 -> "Asia/Vladivostok"
                else -> "Asia/Kamchatka"
            }
            "AU" -> return when {
                longitude < 129.0 -> "Australia/Perth"
                longitude < 141.0 -> "Australia/Adelaide"
                else -> "Australia/Sydney"
            }
        }

        val singleCountryZone = SINGLE_COUNTRY_TIMEZONES[countryCode]
        if (singleCountryZone != null) {
            return singleCountryZone
        }

        // Sem código de país (ex.: Geocoder indisponível offline):
        // Se o fuso do dispositivo já corresponde à banda de longitude (±2h), mantemos o fuso IANA do sistema;
        // caso contrário estimamos o offset solar por longitude para corrigir dispositivos com fuso desatualizado.
        val estimatedHours = (longitude / 15.0).roundToInt().coerceIn(-12, 14)
        val systemOffsetHours = fallbackTimeZone.getOffset(nowMillis) / 3_600_000.0
        if (abs(systemOffsetHours - estimatedHours) <= 2.0) {
            return fallbackTimeZone.id
        }
        val sign = if (estimatedHours >= 0) "+" else "-"
        return String.format(Locale.US, "GMT%s%02d:00", sign, abs(estimatedHours))
    }

    private fun buildLocationLabel(
        locality: String?,
        adminArea: String?,
        countryName: String?,
        countryCode: String,
        timeZone: TimeZone
    ): String {
        val city = locality?.trim().orEmpty().ifBlank { adminArea?.trim().orEmpty() }
        val country = countryName?.trim().orEmpty().ifBlank { countryCode }
        val raw = when {
            city.isNotBlank() && country.isNotBlank() -> "$city, $country"
            city.isNotBlank() -> city
            country.isNotBlank() -> country
            else -> timeZone.id.substringAfter('/', timeZone.id).replace('_', ' ')
        }
        return raw.take(120)
    }

    private val SINGLE_COUNTRY_TIMEZONES = mapOf(
        "AD" to "Europe/Andorra",
        "AO" to "Africa/Luanda",
        "AR" to "America/Argentina/Buenos_Aires",
        "AT" to "Europe/Vienna",
        "BE" to "Europe/Brussels",
        "BG" to "Europe/Sofia",
        "BO" to "America/La_Paz",
        "CH" to "Europe/Zurich",
        "CL" to "America/Santiago",
        "CN" to "Asia/Shanghai",
        "CO" to "America/Bogota",
        "CV" to "Atlantic/Cape_Verde",
        "CZ" to "Europe/Prague",
        "DE" to "Europe/Berlin",
        "DK" to "Europe/Copenhagen",
        "DO" to "America/Santo_Domingo",
        "EC" to "America/Guayaquil",
        "EG" to "Africa/Cairo",
        "FI" to "Europe/Helsinki",
        "FR" to "Europe/Paris",
        "GB" to "Europe/London",
        "GR" to "Europe/Athens",
        "GW" to "Africa/Bissau",
        "HR" to "Europe/Zagreb",
        "HU" to "Europe/Budapest",
        "IE" to "Europe/Dublin",
        "IL" to "Asia/Jerusalem",
        "IN" to "Asia/Kolkata",
        "IT" to "Europe/Rome",
        "JP" to "Asia/Tokyo",
        "KR" to "Asia/Seoul",
        "LU" to "Europe/Luxembourg",
        "MA" to "Africa/Casablanca",
        "MZ" to "Africa/Maputo",
        "NL" to "Europe/Amsterdam",
        "NO" to "Europe/Oslo",
        "NZ" to "Pacific/Auckland",
        "PE" to "America/Lima",
        "PL" to "Europe/Warsaw",
        "PY" to "America/Asuncion",
        "RO" to "Europe/Bucharest",
        "SE" to "Europe/Stockholm",
        "ST" to "Africa/Sao_Tome",
        "TL" to "Asia/Dili",
        "TR" to "Europe/Istanbul",
        "UA" to "Europe/Kyiv",
        "UK" to "Europe/London",
        "UY" to "America/Montevideo",
        "VE" to "America/Caracas",
        "ZA" to "Africa/Johannesburg"
    )
}
