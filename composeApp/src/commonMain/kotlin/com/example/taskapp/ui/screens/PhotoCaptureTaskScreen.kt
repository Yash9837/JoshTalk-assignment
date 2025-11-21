package com.example.taskapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.taskapp.camera.rememberCameraLauncher
import com.example.taskapp.data.models.TaskType
import com.example.taskapp.ui.components.*
import com.example.taskapp.viewmodel.TaskRecordingUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoCaptureTaskScreen(
    capturedImagePath: String?,
    uiState: TaskRecordingUiState,
    onCapturePhoto: () -> Unit,
    onPhotoTaken: (String) -> Unit,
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
    
    // Camera launcher
    val takePicture = rememberCameraLauncher { imagePath ->
        onPhotoTaken(imagePath)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Capture Task") },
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
                text = "Capture & Record",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ScreenSubtitle(
                text = "Take a photo and optionally record voice notes about it.",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Photo Preview/Capture Area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (capturedImagePath != null) {
                        // Show captured photo
                        AsyncImage(
                            model = capturedImagePath,
                            contentDescription = "Captured photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = Color.Gray,
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No photo taken yet",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (capturedImagePath == null) {
                PrimaryButton(
                    text = "Capture Photo",
                    onClick = {
                        takePicture()
                    }
                )
            } else {
                SecondaryButton(
                    text = "Retake Photo",
                    onClick = {
                        takePicture()
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (capturedImagePath != null) {
                Divider()
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Voice Notes (Optional)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Record any notes or observations about the photo.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )
                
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
                                label = "Recording is clear and audible"
                            )
                            
                            CheckboxWithLabel(
                                checked = uiState.checkClear,
                                onCheckedChange = { onChecklistChange(null, it, null) },
                                label = "Photo is clear and focused"
                            )
                            
                            CheckboxWithLabel(
                                checked = uiState.checkComplete,
                                onCheckedChange = { onChecklistChange(null, null, it) },
                                label = "Recording duration is valid (10-20s)"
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
