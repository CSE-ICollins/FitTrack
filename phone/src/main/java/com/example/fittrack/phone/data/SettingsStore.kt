package com.example.fittrack.phone.data

import android.content.Context
import com.example.fittrack.shared.AccessibilitySettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "fittrack_settings",
        Context.MODE_PRIVATE
    )

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AccessibilitySettings> = _settings.asStateFlow()

    fun setLargeText(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LARGE_TEXT, enabled).apply()
        _settings.value = readSettings()
    }

    fun setHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _settings.value = readSettings()
    }

    private fun readSettings(): AccessibilitySettings {
        return AccessibilitySettings(
            largeText = prefs.getBoolean(KEY_LARGE_TEXT, false),
            highContrast = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
        )
    }

    private companion object {
        const val KEY_LARGE_TEXT = "large_text"
        const val KEY_HIGH_CONTRAST = "high_contrast"
    }
}
