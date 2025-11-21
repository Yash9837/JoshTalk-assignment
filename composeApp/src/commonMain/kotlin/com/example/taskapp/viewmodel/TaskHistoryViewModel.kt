package com.example.taskapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskapp.data.models.Task
import com.example.taskapp.data.repository.TaskRepository
import com.example.taskapp.storage.AudioRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TaskHistoryUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val playingTaskId: Long? = null,
    val error: String? = null
)

class TaskHistoryViewModel(
    private val taskRepository: TaskRepository,
    private val audioRecorder: AudioRecorder
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TaskHistoryUiState())
    val uiState: StateFlow<TaskHistoryUiState> = _uiState.asStateFlow()
    
    init {
        loadTasks()
    }
    
    fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            taskRepository.getAllTasks().collect { tasks ->
                _uiState.value = _uiState.value.copy(
                    tasks = tasks,
                    isLoading = false
                )
            }
        }
    }
    
    fun playTask(task: Task) {
        viewModelScope.launch {
            if (_uiState.value.playingTaskId == task.id) {
                audioRecorder.stopPlayback()
                _uiState.value = _uiState.value.copy(playingTaskId = null)
            } else {
                task.audioPath?.let { path ->
                    audioRecorder.stopPlayback()
                    val result = audioRecorder.playAudio(path)
                    if (result.isSuccess) {
                        _uiState.value = _uiState.value.copy(playingTaskId = task.id)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            error = "Failed to play audio"
                        )
                    }
                }
            }
        }
    }
    
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task.id)
            loadTasks()
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    override fun onCleared() {
        super.onCleared()
        audioRecorder.release()
    }
}
