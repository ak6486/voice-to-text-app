package com.example.vtext.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.vtext.ui.screens.SplashScreen
import com.example.vtext.ui.screens.HomeScreen
import com.example.vtext.ui.screens.RecordScreen
import com.example.vtext.ui.screens.ProcessingScreen
import com.example.vtext.ui.screens.SpeechToTextScreen
import com.example.vtext.ui.screens.ResultScreen

@Composable
fun VoiceNoteNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(navController = navController)
        }
        
        composable("home") {
            HomeScreen(navController = navController)
        }
        
        composable("record") {
            RecordScreen(navController = navController)
        }
        
        composable("speech_to_text/{audioPath}") { backStackEntry ->
            val audioPath = backStackEntry.arguments?.getString("audioPath") ?: ""
            SpeechToTextScreen(
                navController = navController,
                audioPath = audioPath
            )
        }
        
        composable("processing/{audioPath}") { backStackEntry ->
            val audioPath = backStackEntry.arguments?.getString("audioPath") ?: ""
            ProcessingScreen(
                navController = navController,
                audioPath = audioPath
            )
        }
        
        composable("result/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toLongOrNull()
            ResultScreen(
                navController = navController,
                noteId = noteId
            )
        }
    }
}
