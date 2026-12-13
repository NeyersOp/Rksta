package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

private val LightColors = lightColorScheme(
    primary = LumenSky,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F2FE),
    onPrimaryContainer = Color(0xFF003258),
    secondary = LumenCoral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5EA),
    onSecondaryContainer = Color(0xFF5D0018),
    tertiary = LumenViolet,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline
)

private val DarkColors = darkColorScheme(
    primary = LumenSky,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0B3A5E),
    onPrimaryContainer = Color(0xFFD0EAFF),
    secondary = LumenCoral,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A1220),
    onSecondaryContainer = Color(0xFFFFD9E0),
    tertiary = Color(0xFFC77DFF),
    onTertiary = Color(0xFF230042),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline
)

@Composable
fun LumenTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = LumenTypography,
        content = content
    )
}
