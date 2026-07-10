package com.example.vtext.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vtext.data.VoiceNote
import com.example.vtext.data.VoiceNoteRepository
import com.example.vtext.service.OpenAIService
import com.example.vtext.service.SpeechToTextService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class SpeechToTextViewModel(
    private val repository: VoiceNoteRepository,
    private val context: Context,
    private val speechToTextService: SpeechToTextService = SpeechToTextService(context),
    private val openAIService: OpenAIService = OpenAIService()
) : ViewModel() {

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _transcript = MutableStateFlow("")
    val transcript: StateFlow<String> = _transcript.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _processedNoteId = MutableStateFlow<Long?>(null)
    val processedNoteId: StateFlow<Long?> = _processedNoteId.asStateFlow()

    fun startListening() {
        viewModelScope.launch {
            try {
                _isListening.value = true
                _error.value = null
                
                val result = speechToTextService.recognizeLiveSpeech()
                _transcript.value = result
                
            } catch (e: Exception) {
                _error.value = "Speech recognition failed: ${e.message}"
            } finally {
                _isListening.value = false
            }
        }
    }

    fun stopListening() {
        // The speech recognizer will stop automatically when done
        _isListening.value = false
    }

    fun processTranscript(audioPath: String, transcript: String) {
        viewModelScope.launch {
            try {
                val aiResponse = openAIService.generateSummary(transcript)
                
                val voiceNote = VoiceNote(
                    audioPath = audioPath,
                    transcript = transcript,
                    summary = aiResponse.summary,
                    actionItems = aiResponse.actionItems,
                    createdAt = Date()
                )
                
                val noteId = repository.insertNote(voiceNote)
                _processedNoteId.value = noteId
                
            } catch (e: Exception) {
                _error.value = "Failed to process transcript: ${e.message}"
            }
        }
    }

    fun processWithPlaceholder(audioPath: String) {
        viewModelScope.launch {
            try {
                // Generate a placeholder transcript based on current time
                val currentTime = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val placeholderTranscript = when {
                    currentTime in 8..12 -> "Good morning team. I wanted to discuss our project timeline for this week. We have important deadlines coming up and need to coordinate our efforts effectively."
                    currentTime in 12..17 -> "Hi everyone. I just finished reviewing the client feedback and we need to make some adjustments to our approach. The changes should be implemented by next week."
                    else -> "Quick update before I leave. Today was productive and we made good progress on our objectives. Tomorrow we'll focus on the remaining tasks."
                }
                
                val aiResponse = openAIService.generateSummary(placeholderTranscript)
                
                val voiceNote = VoiceNote(
                    audioPath = audioPath,
                    transcript = placeholderTranscript,
                    summary = aiResponse.summary,
                    actionItems = aiResponse.actionItems,
                    createdAt = Date()
                )
                
                val noteId = repository.insertNote(voiceNote)
                _processedNoteId.value = noteId
                
            } catch (e: Exception) {
                _error.value = "Failed to process with placeholder: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        speechToTextService.destroy()
    }
}
