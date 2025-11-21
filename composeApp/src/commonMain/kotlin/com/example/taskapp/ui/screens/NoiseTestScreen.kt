package com.example.taskapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskapp.ui.components.NoiseMeter
import com.example.taskapp.ui.components.PrimaryButton
import com.example.taskapp.ui.components.ScreenSubtitle
import com.example.taskapp.ui.components.ScreenTitle
import com.example.taskapp.viewmodel.NoiseTestUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoiseTestScreen(
    uiState: NoiseTestUiState,
    onStartTest: () -> Unit,
    onStopTest: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var testDuration by remember { mutableStateOf(0) }
    
    LaunchedEffect(uiState.isTestRunning) {
        if (uiState.isTestRunning) {
            testDuration = 0
            while (testDuration < 5) {
                delay(1000)
                testDuration++
            }
            onStopTest()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ambient Noise Test") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            ScreenTitle(
                text = "Test Ambient Noise",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ScreenSubtitle(
                text = "We'll measure the ambient noise level to ensure optimal recording conditions. Keep quiet during the test.",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Noise Meter
            NoiseMeter(
                currentLevel = uiState.currentLevel,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Test Status
            if (uiState.isTestRunning) {
                LinearProgressIndicator(
                    progress = testDuration / 5f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color(0xFF0A73E9)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Testing... $testDuration / 5 seconds",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Test Result
            uiState.testResult?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (result.isAcceptable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (result.isAcceptable) "✓ Environment OK" else "✗ Too Noisy",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (result.isAcceptable) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = result.message,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${result.averageDb.toInt()} dB",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Average",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${result.peakDb.toInt()} dB",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Peak",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Actions
            if (uiState.testResult != null) {
                if (uiState.testResult.isAcceptable) {
                    PrimaryButton(
                        text = "Continue to Tasks",
                        onClick = onContinue
                    )
                } else {
                    PrimaryButton(
                        text = "Test Again",
                        onClick = onStartTest
                    )
                }
            } else if (!uiState.isTestRunning) {
                PrimaryButton(
                    text = "Start Noise Test",
                    onClick = onStartTest
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
