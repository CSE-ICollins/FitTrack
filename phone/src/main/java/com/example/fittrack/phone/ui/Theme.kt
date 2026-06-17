package com.example.fittrack.phone.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val StandardLightColors = lightColorScheme(
    primary = Color(0xFF006B5A),
    onPrimary = Color.White,
    secondary = Color(0xFF4F5F7A),
    tertiary = Color(0xFF8A5600),
    background = Color(0xFFF7FAF8),
    onBackground = Color(0xFF17201D),
    surface = Color.White,
    onSurface = Color(0xFF17201D)
)

private val StandardDarkColors = darkColorScheme(
    primary = Color(0xFF62DCC6),
    onPrimary = Color(0xFF003831),
    secondary = Color(0xFFBAC7E6),
    tertiary = Color(0xFFFFC36D),
    background = Color(0xFF101513),
    onBackground = Color(0xFFE4ECE8),
    surface = Color(0xFF1A211E),
    onSurface = Color(0xFFE4ECE8)
)

private val HighContrastColors = darkColorScheme(
    primary = Color(0xFFFFE500),
    onPrimary = Color.Black,
    secondary = Color(0xFF00E5FF),
    onSecondary = Color.Black,
    tertiary = Color(0xFFFF8A00),
    onTertiary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF050505),
    onSurface = Color.White
)

@Composable
fun FitTrackTheme(
    largeText: Boolean,
    highContrast: Boolean,
    content: @Composable () -> Unit
) {
    val colors = when {
        highContrast -> HighContrastColors
        isSystemInDarkTheme() -> StandardDarkColors
        else -> StandardLightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = if (largeText) largeTypography() else Typography(),
        content = content
    )
}

private fun largeTypography(): Typography {
    return Typography(
        displaySmall = TextStyle(fontSize = 42.sp, lineHeight = 50.sp, fontWeight = FontWeight.Bold),
        headlineSmall = TextStyle(fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 20.sp, lineHeight = 30.sp),
        bodyMedium = TextStyle(fontSize = 18.sp, lineHeight = 27.sp),
        labelLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
    )
}
