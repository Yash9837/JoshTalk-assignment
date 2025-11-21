package com.example.taskapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskapp.data.models.NoiseTestResult
import com.example.taskapp.storage.AudioRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NoiseTestUiState(
    val isTestRunning: Boolean = false,
    val currentLevel: Float = 0f,
    val testResult: NoiseTestResult? = null,
    val error: String? = null
)

class NoiseTestViewModel(
    private val audioRecorder: AudioRecorder
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(NoiseTestUiState())
    val uiState: StateFlow<NoiseTestUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            audioRecorder.noiseLevel.collect { level ->
                _uiState.value = _uiState.value.copy(currentLevel = level)
            }
        }
    }
    
    fun startNoiseTest() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTestRunning = true,
                testResult = null,
                error = null
            )
            
            val result = audioRecorder.startNoiseTest()
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(
                    isTestRunning = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to start noise test"
                )
            }
        }
    }
    
    fun stopNoiseTest() {
        viewModelScope.launch {
            val result = audioRecorder.stopNoiseTest()
            result.onSuccess { testResult ->
                _uiState.value = _uiState.value.copy(
                    isTestRunning = false,
                    testResult = testResult,
                    currentLevel = 0f
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isTestRunning = false,
                    error = error.message ?: "Failed to stop noise test"
                )
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        audioRecorder.release()
    }
}
