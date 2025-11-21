package com.example.taskapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskapp.data.models.TaskType
import com.example.taskapp.ui.components.*
import com.example.taskapp.viewmodel.TaskRecordingUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextReadingTaskScreen(
    taskText: String,
    uiState: TaskRecordingUiState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPauseResume: () -> Unit,
    onPlayPause: () -> Unit,
    onStopPlayback: () -> Unit,
    onChecklistChange: (audible: Boolean?, clear: Boolean?, complete: Boolean?) -> Unit,
    onSubmit: suspend () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Text Reading Task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            ScreenTitle(
                text = "Read Aloud",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ScreenSubtitle(
                text = "Read the text below clearly and record your voice.",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Text to Read
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Text to Read:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0A73E9)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = taskText.ifEmpty { 
                            "The quick brown fox jumps over the lazy dog. This is a sample text for reading practice. Please read clearly and at a natural pace."
                        },
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = Color.Black
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Recording Controls
            if (uiState.recordingState.isRecording || uiState.recordingState.filePath == null) {
                AudioRecorderControls(
                    isRecording = uiState.recordingState.isRecording,
                    isPaused = uiState.recordingState.isPaused,
                    duration = uiState.recordingState.duration,
                    onStartStop = {
                        if (uiState.recordingState.isRecording) {
                            onStopRecording()
                        } else {
                            onStartRecording()
                        }
                    },
                    onPauseResume = onPauseResume,
                    maxDuration = 20
                )
            } else {
                // Playback Controls
                AudioPlayerControls(
                    isPlaying = uiState.recordingState.isPlaying,
                    duration = uiState.recordingState.duration,
                    currentPosition = uiState.recordingState.playbackPosition,
                    onPlayPause = onPlayPause,
                    onStop = onStopPlayback
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                SecondaryButton(
                    text = "Re-record",
                    onClick = onStartRecording
                )
            }
            
            // Validation Error
            uiState.validationError?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )
            }
            
            // Verification Checklist
            if (uiState.recordingState.filePath != null) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Verification Checklist",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        CheckboxWithLabel(
                            checked = uiState.checkAudible,
                            onCheckedChange = { onChecklistChange(it, null, null) },
                            label = "No background noise"
                        )
                        
                        CheckboxWithLabel(
                            checked = uiState.checkClear,
                            onCheckedChange = { onChecklistChange(null, it, null) },
                            label = "No mistakes while reading"
                        )
                        
                        CheckboxWithLabel(
                            checked = uiState.checkComplete,
                            onCheckedChange = { onChecklistChange(null, null, it) },
                            label = "Beech me koi galti nahi hai"
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                PrimaryButton(
                    text = if (uiState.isSubmitting) "Submitting..." else "Submit Task",
                    onClick = {
                        scope.launch {
                            onSubmit()
                            showSuccessDialog = true
                        }
                    },
                    enabled = uiState.canSubmit && !uiState.isSubmitting
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    
    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Task Completed!") },
            text = { Text("Your task has been saved successfully.") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("OK")
                }
            }
        )
    }
}
