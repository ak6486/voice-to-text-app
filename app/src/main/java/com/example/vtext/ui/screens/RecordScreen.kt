package com.example.vtext.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import java.net.URLEncoder
import com.example.vtext.VoiceNoteApplication
import com.example.vtext.utils.AudioRecorder
import com.example.vtext.viewmodel.RecordViewModel
import kotlinx.coroutines.delay
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RecordScreen(navController: NavController) {
    val audioPermissionState = rememberPermissionState(android.Manifest.permission.RECORD_AUDIO)

    when {
        audioPermissionState.status.isGranted -> {
            RecordScreenContent(navController = navController)
        }
        else -> {
            AudioPermissionScreen(
                onPermissionGranted = { /* Permission will be granted automatically */ },
                onPermissionDenied = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun RecordScreenContent(navController: NavController) {
    val context = LocalContext.current
    val viewModel: RecordViewModel = viewModel()
    val audioRecorder = remember { AudioRecorder(context) }
    
    val isRecording by viewModel.isRecording.collectAsState()
    val recordingTime by viewModel.recordingTime.collectAsState()
    val audioPath by viewModel.audioPath.collectAsState()
    val recordingError by viewModel.recordingError.collectAsState()

    // Timer for recording
    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000)
            viewModel.incrementRecordingTime()
        }
    }

    // Handle recording error
    recordingError?.let { error ->
        LaunchedEffect(error) {
            // Show error message (you could add a snackbar here)
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Voice Recording",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isRecording) "Recording in progress..." else "Tap the microphone to start recording",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Recording Timer
        if (isRecording) {
            Text(
                text = formatTime(recordingTime),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Microphone Button
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = {
                    try {
                        if (isRecording) {
                            // Stop recording
                            println("DEBUG: Stopping recording...")
                            audioRecorder.stopRecording()
                            viewModel.stopRecording()
                            
                            val path = audioRecorder.getCurrentAudioPath()
                            println("DEBUG: Audio path after stop: $path")
                            
                            if (path != null && path.isNotEmpty()) {
                                println("DEBUG: Navigating to processing with path: $path")
                                // Encode the path to avoid navigation issues with slashes
                                val encodedPath = URLEncoder.encode(path, "UTF-8")
                                navController.navigate("processing/$encodedPath")
                            } else {
                                println("DEBUG: No valid audio path found")
                                // Handle case where no audio was recorded
                                viewModel.clearError()
                            }
                        } else {
                            // Start recording
                            println("DEBUG: Starting recording...")
                            val path = audioRecorder.startRecording()
                            println("DEBUG: Recording started with path: $path")
                            
                            if (path != null) {
                                viewModel.startRecording()
                            } else {
                                println("DEBUG: Failed to start recording")
                            }
                        }
                    } catch (e: Exception) {
                        println("DEBUG: Error in recording button: ${e.message}")
                        e.printStackTrace()
                    }
                },
                modifier = Modifier.scale(1.2f)
            ) {
                if (isRecording) {
                    Text(
                        text = "⏹️",
                        fontSize = 48.sp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = "🎤",
                        fontSize = 48.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        if (isRecording) {
            Text(
                text = "Tap to stop recording",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Cancel button
        OutlinedButton(
            onClick = {
                if (isRecording) {
                    audioRecorder.cancelRecording()
                    viewModel.stopRecording()
                }
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Cancel")
        }
    }
}

private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
