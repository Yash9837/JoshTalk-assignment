package com.example.taskapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskapp.ui.theme.CardBackground
import com.example.taskapp.ui.theme.PrimaryBlue
import kotlin.math.cos
import kotlin.math.sin



@Composable
fun AudioRecorderControls(
    isRecording: Boolean,
    isPaused: Boolean,
    duration: Int,
    onStartStop: () -> Unit,
    onPauseResume: () -> Unit,
    modifier: Modifier = Modifier,
    maxDuration: Int = 20
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Timer Display
            Text(
                text = formatDuration(duration),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (duration >= maxDuration) Color.Red else Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Duration Info
            Text(
                text = "$duration / $maxDuration seconds",
                fontSize = 14.sp,
                color = Color.Gray
            )
            
            if (duration < 10) {
                Text(
                    text = "Minimum 10 seconds required",
                    fontSize = 12.sp,
                    color = Color.Red
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pause/Resume Button (only when recording)
                if (isRecording) {
                    IconButton(
                        onClick = onPauseResume,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "Resume" else "Pause",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                // Record/Stop Button
                FilledIconButton(
                    onClick = onStartStop,
                    modifier = Modifier.size(80.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isRecording) Color.Red else PrimaryBlue
                    ),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecording) "Stop Recording" else "Start Recording",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (isRecording) {
                    if (isPaused) "Paused" else "Recording..."
                } else "Tap to start recording",
                fontSize = 14.sp,
                color = if (isRecording) Color.Red else Color.Gray,
                fontWeight = if (isRecording) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun AudioPlayerControls(
    isPlaying: Boolean,
    duration: Int,
    currentPosition: Int,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Time Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(currentPosition),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formatDuration(duration),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            LinearProgressIndicator(
                progress = if (duration > 0) currentPosition.toFloat() / duration else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = PrimaryBlue,
                trackColor = Color.LightGray
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Playback Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stop Button
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = Color.Red,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                // Play/Pause Button
                FilledIconButton(
                    onClick = onPlayPause,
                    modifier = Modifier.size(80.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = PrimaryBlue
                    ),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NoiseMeter(
    currentLevel: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Speedometer Gauge
            SpeedometerGauge(
                value = currentLevel.coerceIn(0f, 100f),
                modifier = Modifier.size(220.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Current Level Display
            Text(
                text = "${currentLevel.toInt()} dB",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    currentLevel < 30 -> Color(0xFF4CAF50)
                    currentLevel < 40 -> Color(0xFF8BC34A)
                    currentLevel < 50 -> Color(0xFFFF9800)
                    else -> Color(0xFFF44336)
                }
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = when {
                    currentLevel < 30 -> "Excellent - Very Quiet"
                    currentLevel < 40 -> "Good - Acceptable"
                    currentLevel < 50 -> "Fair - Slightly Noisy"
                    else -> "Poor - Too Loud"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = when {
                    currentLevel < 30 -> Color(0xFF4CAF50)
                    currentLevel < 40 -> Color(0xFF8BC34A)
                    currentLevel < 50 -> Color(0xFFFF9800)
                    else -> Color(0xFFF44336)
                }
            )
        }
    }
}

@Composable
fun SpeedometerGauge(
    value: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val centerX = canvasWidth / 2
        val centerY = canvasHeight * 0.75f
        val radius = (canvasWidth * 0.8f) / 2
        
        // Draw arc segments with gradient colors
        val segmentColors = listOf(
            Color(0xFF4CAF50), // Green - 0-30 dB
            Color(0xFF8BC34A), // Light Green - 30-40 dB
            Color(0xFFFFEB3B), // Yellow - 40-50 dB
            Color(0xFFFF9800), // Orange - 50-60 dB
            Color(0xFFF44336)  // Red - 60-100 dB
        )
        
        val startAngle = 180f
        val sweepAngle = 180f
        val segmentAngle = sweepAngle / segmentColors.size
        
        // Draw colored arc segments
        segmentColors.forEachIndexed { index, color ->
            drawArc(
                color = color,
                startAngle = startAngle + (index * segmentAngle),
                sweepAngle = segmentAngle,
                useCenter = false,
                style = Stroke(width = 25f, cap = StrokeCap.Round),
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2)
            )
        }
        
        // Draw white background arc (inner)
        drawArc(
            color = Color(0xFFF5F5F5),
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(width = 15f),
            topLeft = Offset(centerX - radius + 30, centerY - radius + 30),
            size = Size((radius - 30) * 2, (radius - 30) * 2)
        )
        
        // Draw scale marks
        for (i in 0..10) {
            val angle = startAngle + (i * sweepAngle / 10)
            val angleRad = Math.toRadians(angle.toDouble())
            val startRadius = radius - 15
            val endRadius = radius - 30
            
            val startX = centerX + (startRadius * cos(angleRad)).toFloat()
            val startY = centerY + (startRadius * sin(angleRad)).toFloat()
            val endX = centerX + (endRadius * cos(angleRad)).toFloat()
            val endY = centerY + (endRadius * sin(angleRad)).toFloat()
            
            drawLine(
                color = Color.White,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = if (i % 2 == 0) 3f else 2f
            )
        }
        
        // Calculate needle angle based on value (0-100 maps to 180-360 degrees)
        val needleAngle = startAngle + (value / 100f) * sweepAngle
        val needleRad = Math.toRadians(needleAngle.toDouble())
        val needleLength = radius - 40
        
        // Draw needle shadow
        val shadowOffset = 3f
        val needleEndXShadow = centerX + (needleLength * cos(needleRad)).toFloat() + shadowOffset
        val needleEndYShadow = centerY + (needleLength * sin(needleRad)).toFloat() + shadowOffset
        
        drawLine(
            color = Color.Black.copy(alpha = 0.2f),
            start = Offset(centerX + shadowOffset, centerY + shadowOffset),
            end = Offset(needleEndXShadow, needleEndYShadow),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        
        // Draw needle
        val needleEndX = centerX + (needleLength * cos(needleRad)).toFloat()
        val needleEndY = centerY + (needleLength * sin(needleRad)).toFloat()
        
        drawLine(
            color = Color(0xFF0A73E9),
            start = Offset(centerX, centerY),
            end = Offset(needleEndX, needleEndY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        
        // Draw center circle
        drawCircle(
            color = Color(0xFF0A73E9),
            radius = 12f,
            center = Offset(centerX, centerY)
        )
        
        // Draw center white dot
        drawCircle(
            color = Color.White,
            radius = 5f,
            center = Offset(centerX, centerY)
        )
    }
}

private fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
}

