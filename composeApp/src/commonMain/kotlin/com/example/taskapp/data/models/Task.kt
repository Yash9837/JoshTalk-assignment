package com.example.taskapp.data.models

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Long = 0,
    val taskType: TaskType,
    val text: String? = null,
    val imagePath: String? = null,
    val audioPath: String? = null,
    val durationSec: Int,
    val timestamp: String
)

@Serializable
enum class TaskType {
    TEXT_READING,
    IMAGE_DESCRIPTION,
    PHOTO_CAPTURE
}

data class TaskWithAudio(
    val task: Task,
    val audioFile: String? = null
)
