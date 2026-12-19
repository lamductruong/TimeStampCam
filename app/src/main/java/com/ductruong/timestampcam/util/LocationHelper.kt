package com.ductruong.timestampcam.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Looper
import com.ductruong.timestampcam.model.LocationInfo
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class LocationHelper(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    private var locationCallback: LocationCallback? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    @SuppressLint("MissingPermission")
    fun startUpdates(onLocationUpdated: (LocationInfo) -> Unit) {
        fusedClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                resolveAddress(loc, onLocationUpdated)
            }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(3000L)
            .setMinUpdateDistanceMeters(3f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    resolveAddress(loc, onLocationUpdated)
                }
            }
        }

        fusedClient.requestLocationUpdates(
            request,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    fun stopUpdates() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        locationCallback = null
    }

    private fun resolveAddress(location: Location, callback: (LocationInfo) -> Unit) {
        val lat = location.latitude
        val lng = location.longitude
        val fallbackCoords = String.format("%.6f, %.6f", lat, lng)

        // Emit coordinates immediately
        callback(LocationInfo(address = "GPS: $fallbackCoords", latitude = lat, longitude = lng))

        scope.launch {
            try {
                val geocoder = Geocoder(context, Locale("vi", "VN"))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        val formatted = formatAddress(addresses.firstOrNull(), fallbackCoords)
                        callback(LocationInfo(address = formatted, latitude = lat, longitude = lng))
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    val formatted = formatAddress(addresses?.firstOrNull(), fallbackCoords)
                    callback(LocationInfo(address = formatted, latitude = lat, longitude = lng))
                }
            } catch (_: Exception) {
                callback(LocationInfo(address = "GPS: $fallbackCoords", latitude = lat, longitude = lng))
            }
        }
    }

    private fun formatAddress(address: Address?, fallback: String): String {
        if (address == null) return "GPS: $fallback"
        val fullLine = address.getAddressLine(0)
        if (!fullLine.isNullOrBlank()) {
            return fullLine.replace(", Việt Nam", "").replace(", Vietnam", "").trim()
        }
        val parts = listOfNotNull(
            address.thoroughfare,
            address.subLocality,
            address.locality ?: address.subAdminArea,
            address.adminArea
        ).filter { it.isNotBlank() }
        return if (parts.isNotEmpty()) parts.joinToString(", ") else "GPS: $fallback"
    }
}
