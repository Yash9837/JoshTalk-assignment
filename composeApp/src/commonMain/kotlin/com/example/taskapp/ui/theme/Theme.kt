package com.example.taskapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = BackgroundWhite,
    secondary = GrayText,
    onSecondary = BackgroundWhite,
    background = BackgroundWhite,
    onBackground = DarkGray,
    surface = CardBackground,
    onSurface = DarkGray,
    error = ErrorRed,
    onError = BackgroundWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = BackgroundWhite,
    secondary = GrayText,
    onSecondary = BackgroundWhite,
    background = DarkGray,
    onBackground = BackgroundWhite,
    surface = Color(0xFF2C2C2C),
    onSurface = BackgroundWhite,
    error = ErrorRed,
    onError = BackgroundWhite
)

@Composable
fun TaskAppTheme(
    darkTheme: Boolean = false, // Always force light mode
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme // Always use light color scheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
