package com.example.caliform.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

object LocationTimezoneSyncManager {

    private const val TAG = "CaliFormLocTz"
    private const val LOCATION_TIMEOUT_MS = 5_000L

    fun hasLocationPermission(context: Context): Boolean {
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarseGranted || fineGranted
    }

    @SuppressLint("MissingPermission")
    suspend fun syncCurrentLocationAndTimezone(context: Context): LocationTimezoneResult {
        if (!hasLocationPermission(context)) {
            Log.i(TAG, "Permissao de localizacao ausente; a aplicar fallback do sistema.")
            return TimezoneGeoResolver.resolveDeviceFallback()
        }

        val location = fetchCurrentOrLastLocation(context)
        if (location == null) {
            Log.w(TAG, "Localizacao indisponivel (GPS/rede offline); a usar fuso horario do sistema.")
            return TimezoneGeoResolver.resolveDeviceFallback()
        }

        val address = reverseGeocodeAddress(context, location.latitude, location.longitude)
        val result = TimezoneGeoResolver.resolveFromCoordinates(
            latitude = location.latitude,
            longitude = location.longitude,
            countryCode = address?.countryCode,
            locality = address?.locality ?: address?.subAdminArea,
            adminArea = address?.adminArea,
            countryName = address?.countryName
        )
        Log.i(
            TAG,
            "Fuso sincronizado: zone=${result.timeZoneId} (${result.utcOffsetLabel}), " +
                "local=${result.locationLabel}, origem=${result.source}"
        )
        return result
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentOrLastLocation(context: Context): Location? {
        return withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            runCatching {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val tokenSource = CancellationTokenSource()
                val fresh = client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    tokenSource.token
                ).awaitOrNull(onCancel = { tokenSource.cancel() })
                fresh ?: client.lastLocation.awaitOrNull()
            }.onFailure { err ->
                Log.w(TAG, "Erro ao obter localizacao via FusedLocationProviderClient: ${err.message}")
            }.getOrNull()
        }
    }

    private suspend fun reverseGeocodeAddress(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(2_500L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }
    }

    private suspend fun <T> Task<T>.awaitOrNull(onCancel: (() -> Unit)? = null): T? =
        suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { onCancel?.invoke() }
            addOnSuccessListener { value ->
                if (cont.isActive) cont.resume(value)
            }
            addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
            addOnCanceledListener {
                if (cont.isActive) cont.resume(null)
            }
        }
}
