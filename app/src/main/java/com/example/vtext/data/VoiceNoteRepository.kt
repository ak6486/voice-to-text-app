package com.example.vtext.data

import kotlinx.coroutines.flow.Flow

class VoiceNoteRepository(private val voiceNoteDao: VoiceNoteDao) {
    
    val allNotes: Flow<List<VoiceNote>> = voiceNoteDao.getAllNotes()

    suspend fun getNoteById(id: Long): VoiceNote? {
        return voiceNoteDao.getNoteById(id)
    }

    suspend fun insertNote(note: VoiceNote): Long {
        return voiceNoteDao.insertNote(note)
    }

    suspend fun updateNote(note: VoiceNote) {
        voiceNoteDao.updateNote(note)
    }

    suspend fun deleteNote(note: VoiceNote) {
        voiceNoteDao.deleteNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        voiceNoteDao.deleteNoteById(id)
    }
}
