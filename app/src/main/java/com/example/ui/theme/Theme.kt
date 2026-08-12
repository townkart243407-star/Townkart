package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TownKartGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0D4B26),
    onPrimaryContainer = TownKartGreenLight,
    secondary = TownKartNavyLight,
    onSecondary = Color.White,
    surface = Color(0xFF0F3860),
    onSurface = Color.White,
    surfaceVariant = TownKartNavyDark,
    onSurfaceVariant = Color(0xFF94A3B8),
    background = TownKartNavyDark,
    onBackground = Color.White,
    outline = Color(0xFF1E3A5F),
    error = StatusError
)

private val LightColorScheme = lightColorScheme(
    primary = TownKartGreen,
    onPrimary = Color.White,
    primaryContainer = TownKartGreenLight,
    onPrimaryContainer = TownKartGreenDark,
    secondary = TownKartNavy,
    onSecondary = Color.White,
    secondaryContainer = TownKartGreenLight,
    onSecondaryContainer = TownKartNavy,
    tertiary = TownKartNavyLight,
    onTertiary = Color.White,
    surface = TownKartWhite,
    onSurface = TownKartNavy,
    surfaceVariant = TownKartBackground,
    onSurfaceVariant = TownKartNavyMuted,
    background = TownKartBackground,
    onBackground = TownKartNavy,
    outline = TownKartBorder,
    error = StatusError
)

@Composable
fun TownKartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    TownKartTheme(darkTheme = darkTheme, content = content)
}

