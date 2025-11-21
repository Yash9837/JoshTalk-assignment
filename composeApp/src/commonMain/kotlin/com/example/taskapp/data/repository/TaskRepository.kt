package com.example.taskapp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.taskapp.data.models.Task
import com.example.taskapp.data.models.TaskType
import com.example.taskapp.database.TaskDatabase
import com.example.taskapp.storage.DatabaseDriverFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TaskRepository(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = TaskDatabase(databaseDriverFactory.createDriver())
    private val queries = database.taskQueries
    
    fun getAllTasks(): Flow<List<Task>> {
        return queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entities ->
                entities.map { entity ->
                    Task(
                        id = entity.id,
                        taskType = TaskType.valueOf(entity.taskType),
                        text = entity.text,
                        imagePath = entity.imagePath,
                        audioPath = entity.audioPath,
                        durationSec = entity.durationSec.toInt(),
                        timestamp = entity.timestamp
                    )
                }
            }
    }
    
    suspend fun getTaskById(id: Long): Task? = withContext(Dispatchers.Default) {
        queries.selectById(id).executeAsOneOrNull()?.let { entity ->
            Task(
                id = entity.id,
                taskType = TaskType.valueOf(entity.taskType),
                text = entity.text,
                imagePath = entity.imagePath,
                audioPath = entity.audioPath,
                durationSec = entity.durationSec.toInt(),
                timestamp = entity.timestamp
            )
        }
    }
    
    suspend fun insertTask(task: Task): Long = withContext(Dispatchers.Default) {
        queries.insert(
            taskType = task.taskType.name,
            text = task.text,
            imagePath = task.imagePath,
            audioPath = task.audioPath,
            durationSec = task.durationSec.toLong(),
            timestamp = task.timestamp
        )
        queries.selectAll().executeAsList().lastOrNull()?.id ?: 0L
    }
    
    suspend fun deleteTask(id: Long) = withContext(Dispatchers.Default) {
        queries.deleteById(id)
    }
    
    suspend fun deleteAllTasks() = withContext(Dispatchers.Default) {
        queries.deleteAll()
    }
}
