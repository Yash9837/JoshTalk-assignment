package com.example.taskapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object StartScreen

@Serializable
object NoiseTestScreen

@Serializable
object TaskSelectionScreen

@Serializable
data class TextReadingTaskScreen(val taskText: String = "")

@Serializable
data class ImageDescriptionTaskScreen(
    val imageUrl: String = "",
    val productName: String = ""
)

@Serializable
object PhotoCaptureTaskScreen

@Serializable
object TaskHistoryScreen
