package com.example.taskapp.storage

import app.cash.sqldelight.db.SqlDriver
import com.example.taskapp.ui.navigation.PlatformContext

expect class DatabaseDriverFactory(context: PlatformContext) {
    fun createDriver(): SqlDriver
}
