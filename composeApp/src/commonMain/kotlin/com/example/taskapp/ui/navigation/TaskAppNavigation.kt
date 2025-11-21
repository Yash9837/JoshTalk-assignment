package com.example.taskapp.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.taskapp.data.models.TaskType
import com.example.taskapp.data.repository.TaskRepository
import com.example.taskapp.storage.AudioRecorder
import com.example.taskapp.storage.DatabaseDriverFactory
import com.example.taskapp.storage.createAudioRecorder
import com.example.taskapp.ui.screens.*
import com.example.taskapp.viewmodel.NoiseTestViewModel
import com.example.taskapp.viewmodel.TaskHistoryViewModel
import com.example.taskapp.viewmodel.TaskRecordingViewModel

@Composable
fun TaskAppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = rememberPlatformContext()
    
    // Create dependencies
    val audioRecorder = remember { createAudioRecorder() }
    val taskRepository = remember {
        TaskRepository(DatabaseDriverFactory(context))
    }
    
    // ViewModels
    val noiseTestViewModel = remember {
        NoiseTestViewModel(audioRecorder)
    }
    
    val taskRecordingViewModel = remember {
        TaskRecordingViewModel(audioRecorder, taskRepository)
    }
    
    val taskHistoryViewModel = remember {
        TaskHistoryViewModel(taskRepository, audioRecorder)
    }
    
    NavHost(
        navController = navController,
        startDestination = StartScreen
    ) {
        // Start Screen
        composable<StartScreen> {
            StartScreen(
                onStartSampleTask = {
                    navController.navigate(NoiseTestScreen)
                },
                onViewHistory = {
                    navController.navigate(TaskHistoryScreen)
                }
            )
        }
        
        // Noise Test Screen
        composable<NoiseTestScreen> {
            val uiState by noiseTestViewModel.uiState.collectAsState()
            
            NoiseTestScreen(
                uiState = uiState,
                onStartTest = { noiseTestViewModel.startNoiseTest() },
                onStopTest = { noiseTestViewModel.stopNoiseTest() },
                onContinue = {
                    navController.navigate(TaskSelectionScreen)
                },
                onBack = { navController.navigateUp() }
            )
        }
        
        // Task Selection Screen
        composable<TaskSelectionScreen> {
            TaskSelectionScreen(
                onTextReadingTask = {
                    // TODO: Fetch from https://dummyjson.com/products API
                    navController.navigate(
                        TextReadingTaskScreen(
                            taskText = "Mega long lasting fragrance. Fragrance oil extracted from natural & precious ingredients. Luxury attar for men from the house of Bella Vita Organic. Long-lasting & alcohol-free premium fragrance with no gas or harmful chemicals. Ideal for gifting on occasions like Diwali, Birthday, Anniversary and more."
                        )
                    )
                },
                onImageDescriptionTask = {
                    navController.navigate(
                        ImageDescriptionTaskScreen(
                            imageUrl = "https://cdn.dummyjson.com/products/images/beauty/Essence%20Mascara%20Lash%20Princess/1.png",
                            productName = "Essence Mascara Lash Princess"
                        )
                    )
                },
                onPhotoCaptureTask = {
                    navController.navigate(PhotoCaptureTaskScreen)
                },
                onViewHistory = {
                    navController.navigate(com.example.taskapp.ui.navigation.TaskHistoryScreen)
                },
                onBack = { navController.navigateUp() }
            )
        }
        
        // Text Reading Task Screen
        composable<TextReadingTaskScreen> { backStackEntry ->
            val args = backStackEntry.toRoute<TextReadingTaskScreen>()
            val uiState by taskRecordingViewModel.uiState.collectAsState()
            
            // Reset state when entering this screen
            LaunchedEffect(Unit) {
                taskRecordingViewModel.resetState()
            }
            
            TextReadingTaskScreen(
                taskText = args.taskText,
                uiState = uiState,
                onStartRecording = {
                    taskRecordingViewModel.startRecording(context)
                },
                onStopRecording = {
                    taskRecordingViewModel.stopRecording()
                },
                onPauseResume = {
                    if (uiState.recordingState.isPaused) {
                        taskRecordingViewModel.resumeRecording()
                    } else {
                        taskRecordingViewModel.pauseRecording()
                    }
                },
                onPlayPause = {
                    if (uiState.recordingState.isPlaying) {
                        taskRecordingViewModel.pausePlayback()
                    } else {
                        taskRecordingViewModel.playAudio()
                    }
                },
                onStopPlayback = {
                    taskRecordingViewModel.stopPlayback()
                },
                onChecklistChange = { audible, clear, complete ->
                    taskRecordingViewModel.updateChecklist(audible, clear, complete)
                },
                onSubmit = suspend {
                    taskRecordingViewModel.submitTask(
                        taskType = TaskType.TEXT_READING,
                        text = args.taskText
                    )
                    navController.navigate(TaskSelectionScreen) {
                        popUpTo(TaskSelectionScreen) { inclusive = false }
                    }
                },
                onBack = { navController.navigateUp() }
            )
        }
        
        // Image Description Task Screen
        composable<ImageDescriptionTaskScreen> { backStackEntry ->
            val args = backStackEntry.toRoute<ImageDescriptionTaskScreen>()
            val uiState by taskRecordingViewModel.uiState.collectAsState()
            
            // Reset state when entering this screen
            LaunchedEffect(Unit) {
                taskRecordingViewModel.resetState()
            }
            
            ImageDescriptionTaskScreen(
                productName = args.productName,
                imageUrl = args.imageUrl,
                uiState = uiState,
                onStartRecording = {
                    taskRecordingViewModel.startRecording(context)
                },
                onStopRecording = {
                    taskRecordingViewModel.stopRecording()
                },
                onPauseResume = {
                    if (uiState.recordingState.isPaused) {
                        taskRecordingViewModel.resumeRecording()
                    } else {
                        taskRecordingViewModel.pauseRecording()
                    }
                },
                onPlayPause = {
                    if (uiState.recordingState.isPlaying) {
                        taskRecordingViewModel.pausePlayback()
                    } else {
                        taskRecordingViewModel.playAudio()
                    }
                },
                onStopPlayback = {
                    taskRecordingViewModel.stopPlayback()
                },
                onChecklistChange = { audible, clear, complete ->
                    taskRecordingViewModel.updateChecklist(audible, clear, complete)
                },
                onSubmit = suspend {
                    taskRecordingViewModel.submitTask(
                        taskType = TaskType.IMAGE_DESCRIPTION,
                        text = args.productName
                    )
                    navController.navigate(TaskSelectionScreen) {
                        popUpTo(TaskSelectionScreen) { inclusive = false }
                    }
                },
                onBack = { navController.navigateUp() }
            )
        }
        
        // Photo Capture Task Screen
        composable<PhotoCaptureTaskScreen> {
            val uiState by taskRecordingViewModel.uiState.collectAsState()
            var capturedImagePath by remember { mutableStateOf<String?>(null) }
            
            // Reset state when entering this screen
            LaunchedEffect(Unit) {
                taskRecordingViewModel.resetState()
                capturedImagePath = null
            }
            
            PhotoCaptureTaskScreen(
                capturedImagePath = capturedImagePath,
                uiState = uiState,
                onCapturePhoto = {
                    // Legacy callback - not used anymore
                },
                onPhotoTaken = { imagePath ->
                    capturedImagePath = imagePath
                },
                onStartRecording = {
                    taskRecordingViewModel.startRecording(context)
                },
                onStopRecording = {
                    taskRecordingViewModel.stopRecording()
                },
                onPauseResume = {
                    if (uiState.recordingState.isPaused) {
                        taskRecordingViewModel.resumeRecording()
                    } else {
                        taskRecordingViewModel.pauseRecording()
                    }
                },
                onPlayPause = {
                    if (uiState.recordingState.isPlaying) {
                        taskRecordingViewModel.pausePlayback()
                    } else {
                        taskRecordingViewModel.playAudio()
                    }
                },
                onStopPlayback = {
                    taskRecordingViewModel.stopPlayback()
                },
                onChecklistChange = { audible, clear, complete ->
                    taskRecordingViewModel.updateChecklist(audible, clear, complete)
                },
                onSubmit = suspend {
                    taskRecordingViewModel.submitTask(
                        taskType = TaskType.PHOTO_CAPTURE,
                        imagePath = capturedImagePath
                    )
                    navController.navigate(TaskSelectionScreen) {
                        popUpTo(TaskSelectionScreen) { inclusive = false }
                    }
                },
                onBack = { navController.navigateUp() }
            )
        }
        
        // Task History Screen
        composable<TaskHistoryScreen> {
            val uiState by taskHistoryViewModel.uiState.collectAsState()
            
            TaskHistoryScreen(
                uiState = uiState,
                onPlayTask = { task ->
                    taskHistoryViewModel.playTask(task)
                },
                onDeleteTask = { task ->
                    taskHistoryViewModel.deleteTask(task)
                },
                onBack = { navController.navigateUp() }
            )
        }
    }
}
