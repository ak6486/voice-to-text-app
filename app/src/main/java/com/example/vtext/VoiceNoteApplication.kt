package com.example.vtext

import android.app.Application
import com.example.vtext.data.AppDatabase
import com.example.vtext.data.VoiceNoteRepository

class VoiceNoteApplication : Application() {
    
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { VoiceNoteRepository(database.voiceNoteDao()) }
}
