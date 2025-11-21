package com.example.taskapp.storage

import com.example.taskapp.data.models.NoiseTestResult
import com.example.taskapp.data.models.RecordingState
import kotlinx.coroutines.flow.StateFlow

interface AudioRecorder {
    val recordingState: StateFlow<RecordingState>
    val noiseLevel: StateFlow<Float>
    
    suspend fun startRecording(outputPath: String): Result<Unit>
    suspend fun stopRecording(): Result<String>
    suspend fun pauseRecording()
    suspend fun resumeRecording()
    
    suspend fun startNoiseTest(): Result<Unit>
    suspend fun stopNoiseTest(): Result<NoiseTestResult>
    
    suspend fun playAudio(filePath: String): Result<Unit>
    suspend fun stopPlayback()
    suspend fun pausePlayback()
    suspend fun resumePlayback()
    
    fun release()
}

expect fun createAudioRecorder(): AudioRecorder
