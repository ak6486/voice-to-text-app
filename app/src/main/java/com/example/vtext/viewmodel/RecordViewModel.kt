package com.example.vtext.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class RecordViewModel : ViewModel() {

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingTime = MutableStateFlow(0)
    val recordingTime: StateFlow<Int> = _recordingTime.asStateFlow()

    private val _audioPath = MutableStateFlow("")
    val audioPath: StateFlow<String> = _audioPath.asStateFlow()

    private val _recordingError = MutableStateFlow<String?>(null)
    val recordingError: StateFlow<String?> = _recordingError.asStateFlow()

    fun startRecording() {
        viewModelScope.launch {
            try {
                _isRecording.value = true
                _recordingTime.value = 0
                _recordingError.value = null
                
                // Generate unique audio file path
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val fileName = "voice_note_$timestamp.wav"
                _audioPath.value = File("/data/data/com.example.vtext/files", fileName).absolutePath
                
                // TODO: Implement actual audio recording logic
                // For now, we'll simulate recording
            } catch (e: Exception) {
                _recordingError.value = "Failed to start recording: ${e.message}"
                _isRecording.value = false
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            try {
                _isRecording.value = false
                // TODO: Implement actual stop recording logic
            } catch (e: Exception) {
                _recordingError.value = "Failed to stop recording: ${e.message}"
            }
        }
    }

    fun incrementRecordingTime() {
        _recordingTime.value += 1
    }

    fun clearError() {
        _recordingError.value = null
    }
}
