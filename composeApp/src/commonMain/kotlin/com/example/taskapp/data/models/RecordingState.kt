package com.example.taskapp.data.models

data class RecordingState(
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val duration: Int = 0, // in seconds
    val filePath: String? = null,
    val isPlaying: Boolean = false,
    val playbackPosition: Int = 0
)

data class NoiseTestResult(
    val averageDb: Float = 0f,
    val peakDb: Float = 0f,
    val isAcceptable: Boolean = false,
    val message: String = ""
)
