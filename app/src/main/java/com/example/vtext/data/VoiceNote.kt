package com.example.vtext.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.Date

@Entity(tableName = "voice_notes")
data class VoiceNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val audioPath: String,
    val transcript: String,
    val summary: String,
    val actionItems: List<String>,
    val createdAt: Date,
    val title: String = transcript.takeIf { it.isNotBlank() }?.substringBefore("\n")?.take(50) ?: "Untitled Note"
)
