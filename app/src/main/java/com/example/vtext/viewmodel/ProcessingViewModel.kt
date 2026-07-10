package com.example.vtext.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vtext.data.VoiceNote
import com.example.vtext.data.VoiceNoteRepository
import com.example.vtext.service.CleanOpenAIService
import com.example.vtext.service.SpeechToTextService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class ProcessingViewModel(
    private val repository: VoiceNoteRepository,
    private val context: android.content.Context,
    private val speechToTextService: SpeechToTextService = SpeechToTextService(context),
    private val cleanOpenAIService: CleanOpenAIService = CleanOpenAIService("YOUR_OPENAI_API_KEY")
) : ViewModel() {

    private val _currentStep = MutableStateFlow("Initializing...")
    val currentStep: StateFlow<String> = _currentStep.asStateFlow()

    private val _progress = MutableStateFlow(0.0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _processingError = MutableStateFlow<String?>(null)
    val processingError: StateFlow<String?> = _processingError.asStateFlow()

    private val _processedNoteId = MutableStateFlow<Long?>(null)
    val processedNoteId: StateFlow<Long?> = _processedNoteId.asStateFlow()

    fun processAudioFile(audioPath: String) {
        println("DEBUG: ProcessingViewModel.processAudioFile called with path: $audioPath")
        
        if (audioPath.isEmpty()) {
            println("DEBUG: Audio path is empty")
            _processingError.value = "No audio file provided"
            return
        }

        viewModelScope.launch {
            try {
                println("DEBUG: Starting processing...")
                _isProcessing.value = true
                _processingError.value = null
                _processedNoteId.value = null

                // Check if audio file exists
                val audioFile = java.io.File(audioPath)
                println("DEBUG: Checking if file exists: ${audioFile.absolutePath}")
                println("DEBUG: File exists: ${audioFile.exists()}")
                
                if (!audioFile.exists()) {
                    _processingError.value = "Audio file not found"
                    return@launch
                }

                // Step 1: Convert speech to text
                println("DEBUG: Starting speech-to-text conversion...")
                _currentStep.value = "Converting speech to text..."
                _progress.value = 0.3f
                val transcript = convertSpeechToText(audioPath)
                println("DEBUG: Transcript generated: $transcript")

                // Step 2: Generate summary and action items with real AI
                println("DEBUG: Starting AI summary generation...")
                _currentStep.value = "Generating summary and action items..."
                _progress.value = 0.6f
                val aiResponse = cleanOpenAIService.generateSummary(transcript)
                val summary = aiResponse.summary
                val actionItems = aiResponse.actionItems
                
                println("DEBUG: AI Response - Summary: $summary")
                println("DEBUG: AI Response - Action Items: $actionItems")

                // Step 3: Finalizing
                _currentStep.value = "Finalizing..."
                _progress.value = 0.9f

                // Step 4: Save to database
                _currentStep.value = "Saving note..."
                _progress.value = 1.0f
                
                val voiceNote = VoiceNote(
                    audioPath = audioPath,
                    transcript = transcript,
                    summary = summary,
                    actionItems = actionItems,
                    createdAt = Date()
                )
                
                val noteId = repository.insertNote(voiceNote)
                _processedNoteId.value = noteId
                
            } catch (e: Exception) {
                _processingError.value = "Processing failed: ${e.message}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    private suspend fun convertSpeechToText(audioPath: String): String {
        return try {
            _currentStep.value = "Transcribing audio with OpenAI Whisper..."
            _progress.value = 0.3f
            
            // Use real OpenAI Whisper API to transcribe audio
            val transcript = cleanOpenAIService.transcribeAudio(audioPath)
            
            _currentStep.value = "Transcription complete"
            _progress.value = 0.5f
            
            return transcript
            
        } catch (e: Exception) {
            _processingError.value = "Transcription failed: ${e.message}"
            return "Transcription failed"
        }
    }

    fun clearError() {
        _processingError.value = null
    }
}
