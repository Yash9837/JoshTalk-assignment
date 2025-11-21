package com.example.taskapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Platform-agnostic context holder
 */
expect class PlatformContext

/**
 * Composition local for platform context
 */
val LocalPlatformContext = staticCompositionLocalOf<PlatformContext> {
    error("PlatformContext not provided")
}

/**
 * Get the current platform context
 */
@Composable
expect fun rememberPlatformContext(): PlatformContext
