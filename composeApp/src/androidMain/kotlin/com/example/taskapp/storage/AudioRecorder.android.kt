package com.example.taskapp.storage

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import com.example.taskapp.data.models.NoiseTestResult
import com.example.taskapp.data.models.RecordingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.log10

actual fun createAudioRecorder(): AudioRecorder {
    return AndroidAudioRecorder()
}

class AndroidAudioRecorder : AudioRecorder {
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var recordingJob: Job? = null
    private var playbackJob: Job? = null
    private var noiseTestJob: Job? = null
    
    private val scope = CoroutineScope(Dispatchers.Main)
    
    private val _recordingState = MutableStateFlow(RecordingState())
    override val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()
    
    private val _noiseLevel = MutableStateFlow(0f)
    override val noiseLevel: StateFlow<Float> = _noiseLevel.asStateFlow()
    
    private var startTime = 0L
    private var pausedDuration = 0L
    private var pauseStartTime = 0L
    
    private val noiseLevelsList = mutableListOf<Float>()
    
    override suspend fun startRecording(outputPath: String): Result<Unit> {
        return try {
            // Clean up any existing recording
            recordingJob?.cancel()
            recordingJob = null
            mediaRecorder?.apply {
                try {
                    stop()
                    release()
                } catch (e: Exception) {
                    // Ignore
                }
            }
            mediaRecorder = null
            
            val file = File(outputPath)
            file.parentFile?.mkdirs()
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(getContext())
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputPath)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                prepare()
                start()
            }
            
            startTime = System.currentTimeMillis()
            pausedDuration = 0L
            
            _recordingState.value = RecordingState(
                isRecording = true,
                isPaused = false,
                duration = 0,
                filePath = outputPath
            )
            
            startDurationCounter()
            
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AudioRecorder", "Error starting recording", e)
            Result.failure(e)
        }
    }
    
    override suspend fun stopRecording(): Result<String> {
        return try {
            recordingJob?.cancel()
            recordingJob = null
            
            val filePath = _recordingState.value.filePath
            val duration = _recordingState.value.duration
            
            mediaRecorder?.apply {
                try {
                    stop()
                    release()
                } catch (e: Exception) {
                    android.util.Log.e("AudioRecorder", "Error stopping recorder", e)
                }
            }
            mediaRecorder = null
            
            // Update state with the recorded file path and duration, but mark as not recording
            _recordingState.value = RecordingState(
                isRecording = false,
                isPaused = false,
                duration = duration,
                filePath = filePath
            )
            
            Result.success(filePath ?: "")
        } catch (e: Exception) {
            android.util.Log.e("AudioRecorder", "Error in stopRecording", e)
            _recordingState.value = RecordingState()
            Result.failure(e)
        }
    }
    
    override suspend fun pauseRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            mediaRecorder?.pause()
            pauseStartTime = System.currentTimeMillis()
            _recordingState.value = _recordingState.value.copy(isPaused = true)
        }
    }
    
    override suspend fun resumeRecording() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            mediaRecorder?.resume()
            pausedDuration += System.currentTimeMillis() - pauseStartTime
            _recordingState.value = _recordingState.value.copy(isPaused = false)
        }
    }
    
    override suspend fun startNoiseTest(): Result<Unit> {
        return try {
            noiseLevelsList.clear()
            
            val tempFile = File(getContext().cacheDir, "noise_test_${System.currentTimeMillis()}.m4a")
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(getContext())
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(tempFile.absolutePath)
                prepare()
                start()
            }
            
            startNoiseMonitoring()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun stopNoiseTest(): Result<NoiseTestResult> {
        return try {
            noiseTestJob?.cancel()
            
            mediaRecorder?.apply {
                try {
                    stop()
                    release()
                } catch (e: Exception) {
                    // Ignore
                }
            }
            mediaRecorder = null
            
            val avgDb = if (noiseLevelsList.isNotEmpty()) {
                noiseLevelsList.average().toFloat()
            } else 0f
            
            val peakDb = noiseLevelsList.maxOrNull() ?: 0f
            
            val isAcceptable = avgDb < 40f
            val message = when {
                isAcceptable -> "Environment is quiet enough for recording. You can continue."
                else -> "Average noise level is ${avgDb.toInt()} dB. Please find a quieter location (below 40 dB)."
            }
            
            val result = NoiseTestResult(
                averageDb = avgDb,
                peakDb = peakDb,
                isAcceptable = isAcceptable,
                message = message
            )
            
            _noiseLevel.value = 0f
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun playAudio(filePath: String): Result<Unit> {
        return try {
            stopPlayback()
            
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                start()
                
                setOnCompletionListener {
                    _recordingState.value = _recordingState.value.copy(
                        isPlaying = false,
                        playbackPosition = 0
                    )
                }
            }
            
            _recordingState.value = _recordingState.value.copy(
                isPlaying = true,
                playbackPosition = 0,
                filePath = filePath
            )
            
            startPlaybackCounter()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun stopPlayback() {
        playbackJob?.cancel()
        mediaPlayer?.apply {
            stop()
            release()
        }
        mediaPlayer = null
        _recordingState.value = _recordingState.value.copy(isPlaying = false, playbackPosition = 0)
    }
    
    override suspend fun pausePlayback() {
        mediaPlayer?.pause()
        _recordingState.value = _recordingState.value.copy(isPlaying = false)
    }
    
    override suspend fun resumePlayback() {
        mediaPlayer?.start()
        _recordingState.value = _recordingState.value.copy(isPlaying = true)
    }
    
    override fun release() {
        recordingJob?.cancel()
        playbackJob?.cancel()
        noiseTestJob?.cancel()
        mediaRecorder?.release()
        mediaPlayer?.release()
        mediaRecorder = null
        mediaPlayer = null
    }
    
    private fun startDurationCounter() {
        recordingJob?.cancel()
        recordingJob = scope.launch {
            while (isActive) {
                delay(100)
                if (!_recordingState.value.isPaused) {
                    val elapsed = System.currentTimeMillis() - startTime - pausedDuration
                    _recordingState.value = _recordingState.value.copy(
                        duration = (elapsed / 1000).toInt()
                    )
                }
            }
        }
    }
    
    private fun startPlaybackCounter() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            while (isActive && mediaPlayer != null) {
                delay(100)
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        _recordingState.value = _recordingState.value.copy(
                            playbackPosition = player.currentPosition / 1000
                        )
                    }
                }
            }
        }
    }
    
    private fun startNoiseMonitoring() {
        noiseTestJob?.cancel()
        noiseTestJob = scope.launch {
            while (isActive) {
                delay(100)
                mediaRecorder?.let { recorder ->
                    try {
                        val amplitude = recorder.maxAmplitude
                        val db = if (amplitude > 0) {
                            20 * log10(amplitude.toDouble() / 32767.0).toFloat() + 90f
                        } else {
                            0f
                        }
                        
                        noiseLevelsList.add(db)
                        _noiseLevel.value = db
                    } catch (e: Exception) {
                        // Ignore
                    }
                }
            }
        }
    }
    
    private fun getContext(): Context {
        return try {
            Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null) as Context
        } catch (e: Exception) {
            throw IllegalStateException("Cannot get application context", e)
        }
    }
}
