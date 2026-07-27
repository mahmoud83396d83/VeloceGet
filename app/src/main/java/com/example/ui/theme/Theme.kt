package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    secondary = DeepBlue,
    tertiary = AccentCyan,
    background = Slate900,
    surface = Slate800,
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color.White,
    onTertiary = Color(0xFF0F172A),
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Slate700
)

// We focus on a premium dark mode as requested by users for media/download applications
private val LightColorScheme = lightColorScheme(
    primary = DeepBlue,
    secondary = ElectricBlue,
    tertiary = AccentCyan,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color(0xFF0F172A),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    outline = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for a premium media experience
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
