package com.example.finalproject_fall26.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = RetroPurple,
    onPrimary = Color.White,
    primaryContainer = RetroPurpleLight,
    onPrimaryContainer = RetroTextDark,
    secondary = RetroPurpleDark,
    onSecondary = Color.White,
    background = RetroBackground,
    onBackground = RetroTextDark,
    surface = Color.White,
    onSurface = RetroTextDark,
    surfaceVariant = RetroPurpleContainer,
    onSurfaceVariant = RetroTextDark
)

@Composable
fun FinalProjectFall26Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce your purple theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}