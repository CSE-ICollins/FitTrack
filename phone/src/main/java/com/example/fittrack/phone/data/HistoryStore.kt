package com.example.fittrack.phone.data

import android.content.Context
import com.example.fittrack.shared.WorkoutHistoryEntry
import com.example.fittrack.shared.todayLabel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class HistoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "fittrack_history",
        Context.MODE_PRIVATE
    )

    private val _entries = MutableStateFlow(loadEntries())
    val entries: StateFlow<List<WorkoutHistoryEntry>> = _entries.asStateFlow()

    fun saveEntry(steps: Int, distanceMeters: Float) {
        if (steps <= 0 && distanceMeters < 1f) return

        val updated = buildList {
            add(
                WorkoutHistoryEntry(
                    dateLabel = todayLabel(),
                    steps = steps,
                    distanceMeters = distanceMeters
                )
            )
            addAll(_entries.value)
        }.take(MAX_ENTRIES)

        persist(updated)
        _entries.value = updated
    }

    private fun loadEntries(): List<WorkoutHistoryEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                WorkoutHistoryEntry(
                    dateLabel = item.getString("dateLabel"),
                    steps = item.getInt("steps"),
                    distanceMeters = item.getDouble("distanceMeters").toFloat()
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(entries: List<WorkoutHistoryEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("dateLabel", entry.dateLabel)
                    .put("steps", entry.steps)
                    .put("distanceMeters", entry.distanceMeters.toDouble())
            )
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
        const val MAX_ENTRIES = 30
    }
}
