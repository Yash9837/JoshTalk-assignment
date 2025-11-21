package com.example.taskapp.ui.navigation

import androidx.compose.runtime.Composable

actual class PlatformContext

@Composable
actual fun rememberPlatformContext(): PlatformContext {
    return PlatformContext()
}
