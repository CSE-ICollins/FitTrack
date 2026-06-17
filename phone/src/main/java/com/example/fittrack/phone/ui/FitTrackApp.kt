package com.example.fittrack.phone.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fittrack.phone.location.LocationUiState
import com.example.fittrack.phone.sensors.SensorUiState
import com.example.fittrack.shared.AccessibilitySettings
import com.example.fittrack.shared.FitGoals
import com.example.fittrack.shared.WorkoutHistoryEntry
import com.example.fittrack.shared.estimateCaloriesBurned
import com.example.fittrack.shared.formatCalories
import com.example.fittrack.shared.formatMiles
import java.util.Locale

private enum class FitTrackScreen(val label: String) {
    Dashboard("Dashboard"),
    Workout("Workout"),
    History("History"),
    Settings("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitTrackApp(
    sensorState: SensorUiState,
    locationState: LocationUiState,
    history: List<WorkoutHistoryEntry>,
    settings: AccessibilitySettings,
    workoutActive: Boolean,
    onStartWorkout: () -> Unit,
    onStopWorkout: () -> Unit,
    onLargeTextChanged: (Boolean) -> Unit,
    onHighContrastChanged: (Boolean) -> Unit
) {
    var currentScreen by rememberSaveable { mutableStateOf(FitTrackScreen.Dashboard) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "FitTrack",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationItem(
                    screen = FitTrackScreen.Dashboard,
                    selected = currentScreen == FitTrackScreen.Dashboard,
                    onClick = { currentScreen = FitTrackScreen.Dashboard }
                )
                NavigationItem(
                    screen = FitTrackScreen.Workout,
                    selected = currentScreen == FitTrackScreen.Workout,
                    onClick = { currentScreen = FitTrackScreen.Workout }
                )
                NavigationItem(
                    screen = FitTrackScreen.History,
                    selected = currentScreen == FitTrackScreen.History,
                    onClick = { currentScreen = FitTrackScreen.History }
                )
                NavigationItem(
                    screen = FitTrackScreen.Settings,
                    selected = currentScreen == FitTrackScreen.Settings,
                    onClick = { currentScreen = FitTrackScreen.Settings }
                )
            }
        }
    ) { padding ->
        when (currentScreen) {
            FitTrackScreen.Dashboard -> DashboardScreen(
                sensorState = sensorState,
                locationState = locationState,
                padding = padding
            )
            FitTrackScreen.Workout -> WorkoutScreen(
                sensorState = sensorState,
                locationState = locationState,
                workoutActive = workoutActive,
                onStartWorkout = onStartWorkout,
                onStopWorkout = onStopWorkout,
                padding = padding
            )
            FitTrackScreen.History -> HistoryScreen(
                history = history,
                padding = padding
            )
            FitTrackScreen.Settings -> SettingsScreen(
                settings = settings,
                onLargeTextChanged = onLargeTextChanged,
                onHighContrastChanged = onHighContrastChanged,
                padding = padding
            )
        }
    }
}

@Composable
private fun RowScope.NavigationItem(
    screen: FitTrackScreen,
    selected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (screen) {
        FitTrackScreen.Dashboard -> Icons.Filled.Home
        FitTrackScreen.Workout -> Icons.Filled.DirectionsWalk
        FitTrackScreen.History -> Icons.Filled.History
        FitTrackScreen.Settings -> Icons.Filled.Settings
    }

    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 56.dp)
            .semantics {
                contentDescription = "${screen.label} tab ${if (selected) "selected" else "not selected"}"
            }
    ) {
        Icon(icon, contentDescription = null)
        Text(screen.label)
    }
}

@Composable
private fun DashboardScreen(
    sensorState: SensorUiState,
    locationState: LocationUiState,
    padding: PaddingValues
) {
    val progressPercent = FitGoals.progressPercent(sensorState.dailySteps)
    val progressFraction = FitGoals.progressFraction(sensorState.dailySteps)
    val caloriesBurned = estimateCaloriesBurned(
        steps = sensorState.dailySteps,
        distanceMeters = locationState.distanceMeters
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Today",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            MetricCard(
                label = "Steps",
                value = "%,d".format(sensorState.dailySteps),
                contentDescription = "Current step count ${sensorState.dailySteps} steps"
            )
        }
        item {
            MetricCard(
                label = "Distance",
                value = formatMiles(locationState.distanceMeters),
                contentDescription = "Distance traveled ${formatMiles(locationState.distanceMeters)}"
            )
        }
        item {
            MetricCard(
                label = "Calories",
                value = formatCalories(caloriesBurned),
                contentDescription = "Estimated calories burned ${formatCalories(caloriesBurned)}"
            )
        }
        item {
            MetricCard(
                label = "Activity",
                value = sensorState.activity.label,
                contentDescription = "Current activity ${sensorState.activity.label}"
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "Goal progress $progressPercent percent"
                    }
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Goal", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$progressPercent%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "%,d of %,d steps".format(
                            sensorState.dailySteps,
                            FitGoals.DEFAULT_DAILY_STEP_GOAL
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                }
            }
        }
        item {
            MetricCard(
                label = "Current Location",
                value = locationSummary(locationState),
                contentDescription = "Current location ${locationSummary(locationState)}"
            )
        }
    }
}

@Composable
private fun WorkoutScreen(
    sensorState: SensorUiState,
    locationState: LocationUiState,
    workoutActive: Boolean,
    onStartWorkout: () -> Unit,
    onStopWorkout: () -> Unit,
    padding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (workoutActive) "Activity in progress" else "Ready to move",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Button(
                onClick = if (workoutActive) onStopWorkout else onStartWorkout,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text(if (workoutActive) "Stop Activity" else "Start Activity")
            }
        }
        item {
            MetricCard(
                label = "Session Steps",
                value = "%,d".format(sensorState.sessionSteps),
                contentDescription = "Session step count ${sensorState.sessionSteps} steps"
            )
        }
        item {
            MetricCard(
                label = "Session Distance",
                value = formatMiles(locationState.distanceMeters),
                contentDescription = "Session distance ${formatMiles(locationState.distanceMeters)}"
            )
        }
        item {
            val caloriesBurned = estimateCaloriesBurned(
                steps = sensorState.sessionSteps,
                distanceMeters = locationState.distanceMeters
            )
            MetricCard(
                label = "Calories",
                value = formatCalories(caloriesBurned),
                contentDescription = "Estimated session calories burned ${formatCalories(caloriesBurned)}"
            )
        }
        item {
            MetricCard(
                label = "Speed",
                value = speedSummary(locationState.speedMetersPerSecond),
                contentDescription = "Current speed ${speedSummary(locationState.speedMetersPerSecond)}"
            )
        }
        item {
            MetricCard(
                label = "GPS",
                value = locationSummary(locationState),
                contentDescription = "GPS reading ${locationSummary(locationState)}"
            )
        }
        if (
            !sensorState.hasStepCounter ||
            !sensorState.hasAccelerometer ||
            sensorState.activityPermissionNeeded ||
            locationState.permissionNeeded
        ) {
            item {
                StatusNotes(sensorState, locationState)
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    history: List<WorkoutHistoryEntry>,
    padding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "History",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        if (history.isEmpty()) {
            item {
                Text(
                    text = "Completed workouts will appear here.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            items(history) { entry ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(entry.dateLabel, style = MaterialTheme.typography.titleMedium)
                        Text("%,d steps".format(entry.steps), style = MaterialTheme.typography.bodyLarge)
                        Text(formatMiles(entry.distanceMeters), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: AccessibilitySettings,
    onLargeTextChanged: (Boolean) -> Unit,
    onHighContrastChanged: (Boolean) -> Unit,
    padding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        SettingsRow(
            title = "Large Text",
            checked = settings.largeText,
            onCheckedChange = onLargeTextChanged
        )
        HorizontalDivider()
        SettingsRow(
            title = "High Contrast",
            checked = settings.highContrast,
            onCheckedChange = onHighContrastChanged
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics {
                contentDescription = "$title ${if (checked) "on" else "off"}"
            },
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    contentDescription: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .semantics {
                this.contentDescription = contentDescription
            }
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatusNotes(
    sensorState: SensorUiState,
    locationState: LocationUiState
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Status", style = MaterialTheme.typography.titleMedium)
            if (!sensorState.hasStepCounter) {
                Text("Step counter sensor is not available on this device.")
            }
            if (!sensorState.hasAccelerometer) {
                Text("Accelerometer sensor is not available on this device.")
            }
            if (sensorState.activityPermissionNeeded) {
                Text("Activity permission is needed for step counting.")
            }
            if (locationState.permissionNeeded) {
                Text("Location permission is needed for GPS tracking.")
            }
        }
    }
}

private fun locationSummary(locationState: LocationUiState): String {
    return if (locationState.hasFix) {
        String.format(
            Locale.US,
            "%.5f, %.5f",
            locationState.latitude,
            locationState.longitude
        )
    } else {
        "Waiting for GPS"
    }
}

private fun speedSummary(speedMetersPerSecond: Float): String {
    return String.format(Locale.US, "%.1f mph", speedMetersPerSecond * 2.23694f)
}
