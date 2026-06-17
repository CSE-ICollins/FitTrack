package com.example.fittrack.wear.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.fittrack.shared.ActivityClassifier
import com.example.fittrack.shared.CurrentActivity
import com.example.fittrack.shared.todayStorageKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlin.math.sqrt

data class WearSensorState(
    val steps: Int = 0,
    val activity: CurrentActivity = CurrentActivity.Standing,
    val hasStepCounter: Boolean = true,
    val hasAccelerometer: Boolean = true,
    val permissionNeeded: Boolean = false
)

class WearSensorMonitor(context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val prefs = appContext.getSharedPreferences("fittrack_wear_sensors", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        WearSensorState(
            hasStepCounter = stepCounter != null,
            hasAccelerometer = accelerometer != null,
            permissionNeeded = needsActivityPermission()
        )
    )
    val state: StateFlow<WearSensorState> = _state.asStateFlow()

    private var stepRegistered = false
    private var accelerometerRegistered = false
    private var smoothedMovement = 0f

    fun start() {
        val canReadSteps = !needsActivityPermission()

        if (canReadSteps && !stepRegistered) {
            stepCounter?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                stepRegistered = true
            }
        }

        if (!accelerometerRegistered) {
            accelerometer?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                accelerometerRegistered = true
            }
        }

        _state.update {
            it.copy(
                hasStepCounter = stepCounter != null,
                hasAccelerometer = accelerometer != null,
                permissionNeeded = needsActivityPermission()
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        stepRegistered = false
        accelerometerRegistered = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> handleStepCounter(event.values.firstOrNull() ?: return)
            Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event.values)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun handleStepCounter(totalStepsSinceBoot: Float) {
        resetDailyBaselineIfNeeded(totalStepsSinceBoot)
        val baseline = prefs.getFloat(KEY_DAILY_BASELINE, totalStepsSinceBoot)

        _state.update {
            it.copy(
                steps = (totalStepsSinceBoot - baseline).toInt().coerceAtLeast(0),
                permissionNeeded = false
            )
        }
    }

    private fun handleAccelerometer(values: FloatArray) {
        if (values.size < 3) return

        val magnitude = sqrt(
            values[0] * values[0] +
                values[1] * values[1] +
                values[2] * values[2]
        )
        val movement = abs(magnitude - SensorManager.GRAVITY_EARTH)
        smoothedMovement = (smoothedMovement * 0.82f) + (movement * 0.18f)

        _state.update {
            it.copy(activity = ActivityClassifier.classify(smoothedMovement))
        }
    }

    private fun resetDailyBaselineIfNeeded(totalStepsSinceBoot: Float) {
        val today = todayStorageKey()
        if (prefs.getString(KEY_DAILY_DATE, null) != today) {
            prefs.edit()
                .putString(KEY_DAILY_DATE, today)
                .putFloat(KEY_DAILY_BASELINE, totalStepsSinceBoot)
                .apply()
        }
    }

    private fun needsActivityPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACTIVITY_RECOGNITION) !=
            PackageManager.PERMISSION_GRANTED
    }

    private companion object {
        const val KEY_DAILY_DATE = "daily_date"
        const val KEY_DAILY_BASELINE = "daily_baseline"
    }
}
