package com.example.fittrack.wear.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.rememberScalingLazyListState
import com.example.fittrack.shared.FitGoals
import com.example.fittrack.wear.sensors.WearSensorState

@Composable
fun WearFitTrackApp(
    state: WearSensorState,
    onRequestPermission: () -> Unit
) {
    val listState = rememberScalingLazyListState()
    val progressPercent = FitGoals.progressPercent(state.steps)
    val progressFraction = FitGoals.progressFraction(state.steps)

    MaterialTheme {
        Scaffold(
            timeText = { TimeText() },
            positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
        ) {
            ScalingLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "FitTrack",
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    WearMetric(
                        label = "Steps",
                        value = "%,d".format(state.steps),
                        contentDescription = "Step count ${state.steps} steps"
                    )
                }
                item {
                    GoalRing(
                        progressFraction = progressFraction,
                        progressPercent = progressPercent
                    )
                }
                item {
                    WearMetric(
                        label = "Activity",
                        value = state.activity.label,
                        contentDescription = "Current activity ${state.activity.label}"
                    )
                }
                if (state.permissionNeeded) {
                    item {
                        Button(
                            onClick = onRequestPermission,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Allow")
                        }
                    }
                }
                if (!state.hasStepCounter || !state.hasAccelerometer) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!state.hasStepCounter) {
                                Text("No step counter", textAlign = TextAlign.Center)
                            }
                            if (!state.hasAccelerometer) {
                                Text("No accelerometer", textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalRing(
    progressFraction: Float,
    progressPercent: Int
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .semantics {
                contentDescription = "Goal progress $progressPercent percent"
            }
    ) {
        CircularProgressIndicator(
            progress = progressFraction,
            modifier = Modifier.size(92.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.title2,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Goal",
                style = MaterialTheme.typography.caption1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WearMetric(
    label: String,
    value: String,
    contentDescription: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .semantics {
                this.contentDescription = contentDescription
            },
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.caption1,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = value,
            style = MaterialTheme.typography.display2,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
