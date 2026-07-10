package com.example.vtext.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vtext.data.VoiceNote
import com.example.vtext.data.VoiceNoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResultViewModel(
    private val repository: VoiceNoteRepository
) : ViewModel() {

    private val _note = MutableStateFlow<VoiceNote?>(null)
    val note: StateFlow<VoiceNote?> = _note.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadNote(noteId: Long?) {
        if (noteId == null) {
            _error.value = "Invalid note ID"
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _note.value = repository.getNoteById(noteId)
            } catch (e: Exception) {
                _error.value = "Failed to load note: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveNote(note: VoiceNote) {
        viewModelScope.launch {
            try {
                if (note.id == 0L) {
                    repository.insertNote(note)
                } else {
                    repository.updateNote(note)
                }
            } catch (e: Exception) {
                _error.value = "Failed to save note: ${e.message}"
            }
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteNoteById(noteId)
            } catch (e: Exception) {
                _error.value = "Failed to delete note: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
