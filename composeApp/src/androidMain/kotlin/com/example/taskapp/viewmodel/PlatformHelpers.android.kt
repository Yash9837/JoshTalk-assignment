package com.example.taskapp.viewmodel

import com.example.taskapp.ui.navigation.PlatformContext
import java.io.File

actual fun getAudioDirectory(context: PlatformContext): String {
    val dir = File(context.androidContext.filesDir, "recordings")
    dir.mkdirs()
    return dir.absolutePath
}
