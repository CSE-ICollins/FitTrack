package com.example.fittrack.shared

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class CurrentActivity(val label: String) {
    Standing("Standing"),
    Walking("Walking"),
    Running("Running")
}

data class WorkoutHistoryEntry(
    val dateLabel: String,
    val steps: Int,
    val distanceMeters: Float
) {
    val distanceMiles: Float
        get() = metersToMiles(distanceMeters)
}

data class AccessibilitySettings(
    val largeText: Boolean = false,
    val highContrast: Boolean = false
)

object FitGoals {
    const val DEFAULT_DAILY_STEP_GOAL = 10_000

    fun progressPercent(steps: Int, goal: Int = DEFAULT_DAILY_STEP_GOAL): Int {
        if (goal <= 0) return 0
        return ((steps.toFloat() / goal.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun progressFraction(steps: Int, goal: Int = DEFAULT_DAILY_STEP_GOAL): Float {
        if (goal <= 0) return 0f
        return (steps.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    }
}

object ActivityClassifier {
    fun classify(smoothedMovement: Float): CurrentActivity {
        return when {
            smoothedMovement >= 3.2f -> CurrentActivity.Running
            smoothedMovement >= 0.85f -> CurrentActivity.Walking
            else -> CurrentActivity.Standing
        }
    }
}

fun metersToMiles(meters: Float): Float = meters / 1609.344f

fun formatMiles(meters: Float): String = String.format(Locale.US, "%.2f mi", metersToMiles(meters))

fun estimateCaloriesBurned(steps: Int, distanceMeters: Float): Int {
    val stepCalories = steps * 0.04f
    val distanceCalories = metersToMiles(distanceMeters) * 95f
    return maxOf(stepCalories, distanceCalories).roundToInt().coerceAtLeast(0)
}

fun formatCalories(calories: Int): String = "%,d cal".format(calories)

fun todayLabel(): String = SimpleDateFormat("MMM d", Locale.US).format(Date())

fun todayStorageKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
