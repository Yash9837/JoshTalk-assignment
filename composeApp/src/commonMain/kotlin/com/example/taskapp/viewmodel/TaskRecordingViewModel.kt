package com.example.taskapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskapp.data.models.RecordingState
import com.example.taskapp.data.models.Task
import com.example.taskapp.data.models.TaskType
import com.example.taskapp.data.repository.TaskRepository
import com.example.taskapp.storage.AudioRecorder
import com.example.taskapp.ui.navigation.PlatformContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.milliseconds

data class TaskRecordingUiState(
    val recordingState: RecordingState = RecordingState(),
    val checkAudible: Boolean = false,
    val checkClear: Boolean = false,
    val checkComplete: Boolean = false,
    val canSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val validationError: String? = null
)

@OptIn(kotlin.time.ExperimentalTime::class)
class TaskRecordingViewModel(
    private val audioRecorder: AudioRecorder,
    private val taskRepository: TaskRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TaskRecordingUiState())
    val uiState: StateFlow<TaskRecordingUiState> = _uiState.asStateFlow()
    
    private var currentAudioPath: String? = null
    
    init {
        viewModelScope.launch {
            audioRecorder.recordingState.collect { recordingState ->
                val validationError = when {
                    recordingState.duration > 20 -> "Recording exceeds 20 seconds maximum"
                    recordingState.duration < 10 && !recordingState.isRecording && recordingState.filePath != null -> 
                        "Recording must be at least 10 seconds"
                    else -> null
                }
                
                _uiState.value = _uiState.value.copy(
                    recordingState = recordingState,
                    validationError = validationError,
                    canSubmit = canSubmitTask(recordingState)
                )
            }
        }
    }
    
    fun startRecording(context: PlatformContext) {
        viewModelScope.launch {
            // Reset checkboxes when starting new recording
            _uiState.value = _uiState.value.copy(
                checkAudible = false,
                checkClear = false,
                checkComplete = false,
                canSubmit = false,
                error = null,
                validationError = null
            )
            
            val outputDir = getAudioDirectory(context)
            val timestamp = Clock.System.now().toEpochMilliseconds()
            val outputPath = "$outputDir/recording_$timestamp.m4a"
            currentAudioPath = outputPath
            
            val result = audioRecorder.startRecording(outputPath)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    error = result.exceptionOrNull()?.message ?: "Failed to start recording"
                )
            }
        }
    }
    
    fun stopRecording() {
        viewModelScope.launch {
            audioRecorder.stopRecording()
        }
    }
    
    fun pauseRecording() {
        viewModelScope.launch {
            audioRecorder.pauseRecording()
        }
    }
    
    fun resumeRecording() {
        viewModelScope.launch {
            audioRecorder.resumeRecording()
        }
    }
    
    fun playAudio() {
        viewModelScope.launch {
            currentAudioPath?.let { path ->
                audioRecorder.playAudio(path)
            }
        }
    }
    
    fun pausePlayback() {
        viewModelScope.launch {
            audioRecorder.pausePlayback()
        }
    }
    
    fun stopPlayback() {
        viewModelScope.launch {
            audioRecorder.stopPlayback()
        }
    }
    
    fun updateChecklist(audible: Boolean? = null, clear: Boolean? = null, complete: Boolean? = null) {
        _uiState.value = _uiState.value.copy(
            checkAudible = audible ?: _uiState.value.checkAudible,
            checkClear = clear ?: _uiState.value.checkClear,
            checkComplete = complete ?: _uiState.value.checkComplete
        ).let { state ->
            state.copy(canSubmit = canSubmitTask(state.recordingState))
        }
    }
    
    suspend fun submitTask(
        taskType: TaskType,
        text: String? = null,
        imagePath: String? = null
    ) {
        _uiState.value = _uiState.value.copy(isSubmitting = true)
        
        try {
            val duration = _uiState.value.recordingState.duration
            
            if (duration < 10 || duration > 20) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = "Recording duration must be between 10 and 20 seconds"
                )
                return
            }
            
            val timestamp = Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .toString()
            
            val task = Task(
                taskType = taskType,
                text = text,
                imagePath = imagePath,
                audioPath = currentAudioPath,
                durationSec = duration,
                timestamp = timestamp
            )
            
            taskRepository.insertTask(task)
            
            // Reset state for next task
            resetState()
            
            _uiState.value = _uiState.value.copy(isSubmitting = false)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isSubmitting = false,
                error = e.message ?: "Failed to submit task"
            )
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun resetState() {
        viewModelScope.launch {
            audioRecorder.stopRecording()
            audioRecorder.stopPlayback()
        }
        currentAudioPath = null
        _uiState.value = TaskRecordingUiState()
    }
    
    private fun canSubmitTask(recordingState: RecordingState): Boolean {
        val hasValidRecording = recordingState.filePath != null &&
                recordingState.duration >= 10 &&
                recordingState.duration <= 20
        
        val allChecked = _uiState.value.checkAudible &&
                _uiState.value.checkClear &&
                _uiState.value.checkComplete
        
        return hasValidRecording && allChecked && !_uiState.value.isSubmitting
    }
    
    override fun onCleared() {
        super.onCleared()
        audioRecorder.release()
    }
}
