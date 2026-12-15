package com.example.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.core.model.GeoPoint
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object LocationHelper {
    val defaultCasablanca = GeoPoint(lat = 33.5731, lng = -7.5898, address = "Casablanca, Morocco")

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocationOrDefault(context: Context): GeoPoint {
        if (!hasLocationPermission(context)) return defaultCasablanca
        val client = LocationServices.getFusedLocationProviderClient(context)
        val loc = withTimeoutOrNull(3500L) {
            suspendCancellableCoroutine<GeoPoint?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            cont.resume(GeoPoint(location.latitude, location.longitude))
                        } else {
                            client.lastLocation.addOnSuccessListener { last ->
                                cont.resume(last?.let { GeoPoint(it.latitude, it.longitude) })
                            }.addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener { cont.resume(null) }
            }
        }
        return loc ?: defaultCasablanca
    }

    fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lng - a.lng)
        val sinLat = sin(dLat / 2)
        val sinLon = sin(dLon / 2)
        val h = sinLat.pow(2) + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLon.pow(2)
        return 2 * earthRadius * atan2(sqrt(h), sqrt(1 - h))
    }
}
