package com.example.fittrack.wear

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.wear.sensors.WearSensorMonitor
import com.example.fittrack.wear.ui.WearFitTrackApp

class MainActivity : ComponentActivity() {
    private lateinit var sensorMonitor: WearSensorMonitor

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sensorMonitor.start()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorMonitor = WearSensorMonitor(this)
        if (hasActivityPermission()) {
            sensorMonitor.start()
        }

        setContent {
            val sensorState by sensorMonitor.state.collectAsStateWithLifecycle()
            WearFitTrackApp(
                state = sensorState,
                onRequestPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    } else {
                        sensorMonitor.start()
                    }
                }
            )
        }
    }

    override fun onDestroy() {
        sensorMonitor.stop()
        super.onDestroy()
    }

    private fun hasActivityPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
}
