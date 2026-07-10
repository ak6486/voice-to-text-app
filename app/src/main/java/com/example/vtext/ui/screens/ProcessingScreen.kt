package com.example.vtext.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vtext.VoiceNoteApplication
import com.example.vtext.viewmodel.ProcessingViewModel
import java.net.URLDecoder

@Composable
fun ProcessingScreen(
    navController: NavController,
    audioPath: String
) {
    val context = LocalContext.current
    val application = context.applicationContext as VoiceNoteApplication
    val viewModel: ProcessingViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ProcessingViewModel(application.repository, context) as T
            }
        }
    )

    val currentStep by viewModel.currentStep.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val processingError by viewModel.processingError.collectAsState()
    val processedNoteId by viewModel.processedNoteId.collectAsState()

    // Decode the audio path and start processing when screen loads
    val decodedAudioPath = URLDecoder.decode(audioPath, "UTF-8")
    println("DEBUG: ProcessingScreen received encoded path: $audioPath")
    println("DEBUG: ProcessingScreen decoded path: $decodedAudioPath")
    
    LaunchedEffect(Unit) {
        viewModel.processAudioFile(decodedAudioPath)
    }

    // Navigate to result screen when processing completes
    LaunchedEffect(processedNoteId) {
        processedNoteId?.let { noteId ->
            navController.navigate("result/$noteId") {
                popUpTo("home")
            }
        }
    }

    // Handle processing error
    processingError?.let { error ->
        LaunchedEffect(error) {
            // Show error and navigate back after delay
            kotlinx.coroutines.delay(3000)
            navController.popBackStack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Loading Animation
        CircularProgressIndicator(
            modifier = Modifier.size(80.dp),
            strokeWidth = 8.dp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Processing Your Voice Note",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = currentStep,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Progress Bar
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${(progress * 100).toInt()}% Complete",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Error message
        processingError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Cancel button
        OutlinedButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("Cancel")
        }
    }
}
