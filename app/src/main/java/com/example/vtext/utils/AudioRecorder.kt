package com.example.vtext.utils

import android.content.Context
import android.media.MediaRecorder
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class AudioRecorder(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false
    private var currentAudioPath: String? = null

    fun startRecording(): String? {
        if (isRecording) {
            return currentAudioPath
        }

        try {
            // Create audio file
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "voice_note_$timestamp.3gp"
            val audioFile = File(context.filesDir, fileName)
            
            currentAudioPath = audioFile.absolutePath
            
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(audioFile.absolutePath)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                
                prepare()
                start()
            }
            
            isRecording = true
            return currentAudioPath
            
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }
    }

    fun stopRecording() {
        if (!isRecording || mediaRecorder == null) {
            return
        }

        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaRecorder = null
            isRecording = false
        }
    }

    fun isCurrentlyRecording(): Boolean = isRecording

    fun getCurrentAudioPath(): String? = currentAudioPath

    fun cancelRecording() {
        if (isRecording) {
            stopRecording()
            // Delete the partially recorded file
            currentAudioPath?.let { path ->
                File(path).delete()
            }
            currentAudioPath = null
        }
    }
}
