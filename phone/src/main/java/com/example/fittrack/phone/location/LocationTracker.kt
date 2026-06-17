package com.example.fittrack.phone.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LocationUiState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val speedMetersPerSecond: Float = 0f,
    val distanceMeters: Float = 0f,
    val hasFix: Boolean = false,
    val permissionNeeded: Boolean = false
)

class LocationTracker(context: Context) {
    private val appContext = context.applicationContext
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(appContext)

    private val _state = MutableStateFlow(LocationUiState())
    val state: StateFlow<LocationUiState> = _state.asStateFlow()

    private var lastLocation: Location? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.locations.forEach(::handleLocation)
        }
    }

    @SuppressLint("MissingPermission")
    fun startSession() {
        if (!hasFineLocationPermission()) {
            _state.update { it.copy(permissionNeeded = true) }
            return
        }

        lastLocation = null
        _state.value = LocationUiState(permissionNeeded = false)

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000L)
            .setMinUpdateIntervalMillis(1_000L)
            .setMinUpdateDistanceMeters(3f)
            .build()

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            appContext.mainLooper
        )
    }

    fun stopSession() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun handleLocation(location: Location) {
        val previous = lastLocation
        val addedDistance = previous?.distanceTo(location)
            ?.takeIf { it in 0f..80f }
            ?: 0f
        lastLocation = location

        _state.update {
            it.copy(
                latitude = location.latitude,
                longitude = location.longitude,
                speedMetersPerSecond = if (location.hasSpeed()) location.speed else 0f,
                distanceMeters = it.distanceMeters + addedDistance,
                hasFix = true,
                permissionNeeded = false
            )
        }
    }

    private fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
