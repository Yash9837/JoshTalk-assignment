package com.example.taskapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.taskapp.ui.components.ScreenSubtitle
import com.example.taskapp.ui.components.ScreenTitle
import com.example.taskapp.ui.components.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskSelectionScreen(
    onTextReadingTask: () -> Unit,
    onImageDescriptionTask: () -> Unit,
    onPhotoCaptureTask: () -> Unit,
    onViewHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Task Type") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onViewHistory) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Task History",
                            tint = Color(0xFF0A73E9)
                        )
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            ScreenTitle(
                text = "Choose a Task",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ScreenSubtitle(
                text = "Select one of the following task types to complete your recording.",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Text Reading Task
            TaskCard(
                title = "Text Reading",
                description = "Read the provided text aloud and record your voice for 10-20 seconds.",
                onClick = onTextReadingTask,
                icon = {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = "Text Reading",
                        tint = Color(0xFF0A73E9),
                        modifier = Modifier.size(32.dp)
                    )
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Image Description Task
            TaskCard(
                title = "Image Description",
                description = "View an image and verbally describe what you see in detail.",
                onClick = onImageDescriptionTask,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Image Description",
                        tint = Color(0xFF0A73E9),
                        modifier = Modifier.size(32.dp)
                    )
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Photo Capture Task
            TaskCard(
                title = "Photo Capture",
                description = "Take a photo and optionally record voice notes about it.",
                onClick = onPhotoCaptureTask,
                icon = {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Photo Capture",
                        tint = Color(0xFF0A73E9),
                        modifier = Modifier.size(32.dp)
                    )
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
