package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class GpsCoordinate(val latitude: Double, val longitude: Double)

object OfflineLocationHelper {
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): GpsCoordinate? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        val lastKnown = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .mapNotNull { provider ->
                runCatching {
                    if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
                }.getOrNull()
            }
            .maxByOrNull { it.time }

        if (lastKnown != null && (System.currentTimeMillis() - lastKnown.time) < 120_000L) {
            return GpsCoordinate(lastKnown.latitude, lastKnown.longitude)
        }

        val fresh = withTimeoutOrNull(6000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val provider = when {
                    runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                        LocationManager.GPS_PROVIDER
                    runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                        LocationManager.NETWORK_PROVIDER
                    else -> null
                }

                if (provider == null) {
                    if (cont.isActive) cont.resume(lastKnown)
                    return@suspendCancellableCoroutine
                }

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                runCatching {
                    lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                }.onFailure {
                    if (cont.isActive) cont.resume(lastKnown)
                }

                cont.invokeOnCancellation {
                    runCatching { lm.removeUpdates(listener) }
                }
            }
        }

        val result = fresh ?: lastKnown
        return result?.let { GpsCoordinate(it.latitude, it.longitude) }
    }
}
