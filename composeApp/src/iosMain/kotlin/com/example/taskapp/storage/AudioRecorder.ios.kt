package com.example.taskapp.storage

import com.example.taskapp.data.models.NoiseTestResult
import com.example.taskapp.data.models.RecordingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual fun createAudioRecorder(): AudioRecorder {
    return IosAudioRecorder()
}

class IosAudioRecorder : AudioRecorder {
    private val _recordingState = MutableStateFlow(RecordingState())
    override val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()
    
    private val _noiseLevel = MutableStateFlow(0f)
    override val noiseLevel: StateFlow<Float> = _noiseLevel.asStateFlow()
    
    override suspend fun startRecording(outputPath: String): Result<Unit> {
        return Result.failure(Exception("iOS implementation not yet available"))
    }
    
    override suspend fun stopRecording(): Result<String> {
        return Result.success("")
    }
    
    override suspend fun pauseRecording() {}
    override suspend fun resumeRecording() {}
    
    override suspend fun startNoiseTest(): Result<Unit> {
        return Result.failure(Exception("iOS implementation not yet available"))
    }
    
    override suspend fun stopNoiseTest(): Result<NoiseTestResult> {
        return Result.success(NoiseTestResult())
    }
    
    override suspend fun playAudio(filePath: String): Result<Unit> {
        return Result.failure(Exception("iOS implementation not yet available"))
    }
    
    override suspend fun stopPlayback() {}
    override suspend fun pausePlayback() {}
    override suspend fun resumePlayback() {}
    override fun release() {}
}
