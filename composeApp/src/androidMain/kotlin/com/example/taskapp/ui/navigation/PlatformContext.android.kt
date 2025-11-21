package com.example.taskapp.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

actual class PlatformContext(val androidContext: Context)

@Composable
actual fun rememberPlatformContext(): PlatformContext {
    return PlatformContext(LocalContext.current)
}
