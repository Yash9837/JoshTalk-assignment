package com.example.taskapp.camera

import androidx.compose.runtime.Composable

@Composable
expect fun rememberCameraLauncher(onPhotoCaptured: (String) -> Unit): () -> Unit
