package com.example.fittrack.phone

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.phone.data.HistoryStore
import com.example.fittrack.phone.data.SettingsStore
import com.example.fittrack.phone.location.LocationTracker
import com.example.fittrack.phone.sensors.SensorTracker
import com.example.fittrack.phone.ui.FitTrackApp
import com.example.fittrack.phone.ui.FitTrackTheme

class MainActivity : ComponentActivity() {
    private lateinit var sensorTracker: SensorTracker
    private lateinit var locationTracker: LocationTracker
    private lateinit var historyStore: HistoryStore
    private lateinit var settingsStore: SettingsStore

    private var pendingWorkoutStart: (() -> Unit)? = null

    private val activityPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sensorTracker.start()
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (hasWorkoutPermissions()) {
            sensorTracker.start()
            pendingWorkoutStart?.invoke()
            pendingWorkoutStart = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorTracker = SensorTracker(this)
        locationTracker = LocationTracker(this)
        historyStore = HistoryStore(this)
        settingsStore = SettingsStore(this)
        sensorTracker.start()

        setContent {
            val sensorState by sensorTracker.state.collectAsStateWithLifecycle()
            val locationState by locationTracker.state.collectAsStateWithLifecycle()
            val history by historyStore.entries.collectAsStateWithLifecycle()
            val settings by settingsStore.settings.collectAsStateWithLifecycle()
            var workoutActive by rememberSaveable { mutableStateOf(false) }

            val beginWorkout = remember {
                {
                    sensorTracker.start()
                    sensorTracker.beginSession()
                    locationTracker.startSession()
                    workoutActive = true
                }
            }

            FitTrackTheme(
                largeText = settings.largeText,
                highContrast = settings.highContrast
            ) {
                FitTrackApp(
                    sensorState = sensorState,
                    locationState = locationState,
                    history = history,
                    settings = settings,
                    workoutActive = workoutActive,
                    onStartWorkout = {
                        if (hasWorkoutPermissions()) {
                            beginWorkout()
                        } else {
                            pendingWorkoutStart = beginWorkout
                            permissionLauncher.launch(requiredWorkoutPermissions())
                        }
                    },
                    onStopWorkout = {
                        locationTracker.stopSession()
                        sensorTracker.endSession()
                        historyStore.saveEntry(
                            steps = sensorState.sessionSteps,
                            distanceMeters = locationState.distanceMeters
                        )
                        workoutActive = false
                    },
                    onLargeTextChanged = settingsStore::setLargeText,
                    onHighContrastChanged = settingsStore::setHighContrast
                )
            }
        }

        requestStepPermissionIfNeeded()
    }

    override fun onDestroy() {
        locationTracker.stopSession()
        sensorTracker.stop()
        super.onDestroy()
    }

    private fun requiredWorkoutPermissions(): Array<String> {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions += Manifest.permission.ACTIVITY_RECOGNITION
        }
        return permissions.toTypedArray()
    }

    private fun hasWorkoutPermissions(): Boolean {
        return requiredWorkoutPermissions().all { permission ->
            ContextCompat.checkSelfPermission(this, permission) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStepPermissionIfNeeded() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }
}
