package com.example.taskapp.camera

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
actual fun rememberCameraLauncher(onPhotoCaptured: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val photoUri = remember { createImageUri(context) }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoUri?.let { uri ->
                onPhotoCaptured(uri.toString())
            }
        }
    }
    
    return {
        photoUri?.let { uri ->
            launcher.launch(uri)
        }
    }
}

private fun createImageUri(context: Context): Uri? {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = File(context.getExternalFilesDir(null), "TaskApp/photos")
    
    if (!storageDir.exists()) {
        storageDir.mkdirs()
    }
    
    val imageFile = File(storageDir, "PHOTO_${timeStamp}.jpg")
    
    return try {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
