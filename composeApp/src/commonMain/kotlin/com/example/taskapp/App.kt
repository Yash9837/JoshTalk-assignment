package com.example.taskapp

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.taskapp.ui.navigation.TaskAppNavigation
import com.example.taskapp.ui.theme.TaskAppTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    TaskAppTheme {
        TaskAppNavigation()
    }
}