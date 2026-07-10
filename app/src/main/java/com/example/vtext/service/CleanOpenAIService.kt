package com.example.vtext.service

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Url
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit

data class AIResponse(
    val summary: String,
    val actionItems: List<String>
)

data class WhisperRequest(
    val file: ByteArray,
    val model: String = "whisper-1"
)

data class WhisperResponse(
    val text: String
)

data class ChatRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<ChatMessage>,
    val max_tokens: Int = 500,
    val temperature: Float = 0.3f
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<ChatChoice>
)

data class ChatChoice(
    val message: ChatMessage
)

interface OpenAIRetrofitService {
    @Multipart
    @POST("audio/transcriptions")
    suspend fun transcribeAudio(
        @Header("Authorization") authorization: String,
        @Part file: MultipartBody.Part
    ): WhisperResponse
    
    @POST("chat/completions")
    suspend fun generateSummary(
        @Header("Authorization") authorization: String,
        @Body request: ChatRequest
    ): ChatResponse
}

class CleanOpenAIService(private val apiKey: String) {
    
    private val retrofit: OpenAIRetrofitService
    
    init {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
        
        retrofit = Retrofit.Builder()
            .baseUrl("https://api.openai.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAIRetrofitService::class.java)
    }
    
    suspend fun transcribeAudio(audioPath: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val audioFile = File(audioPath)
                if (!audioFile.exists()) {
                    "Audio file not found at: $audioPath"
                } else {
                    val audioData = Files.readAllBytes(audioFile.toPath())
                    val requestFile = RequestBody.create("audio/mpeg".toMediaType(), audioData)
                    val filePart = MultipartBody.Part.createFormData("file", audioFile.name, requestFile)
                    
                    val response = retrofit.transcribeAudio(
                        authorization = "Bearer $apiKey",
                        file = filePart
                    )
                    
                    response.text ?: "Transcription failed"
                }
                
            } catch (e: Exception) {
                "Transcription error: ${e.message}"
            }
        }
    }
    
    suspend fun generateSummary(transcript: String): AIResponse {
        return withContext(Dispatchers.IO) {
            try {
                val chatRequest = ChatRequest(
                    model = "gpt-4o-mini",
                    messages = listOf(
                        ChatMessage(
                            role = "system",
                            content = "You are a professional assistant that converts voice notes into structured summaries. Convert this voice note into: 1) A short summary (2-3 sentences), 2) Bullet points of key information, 3) Action items (max 5). Be concise and professional."
                        ),
                        ChatMessage(
                            role = "user",
                            content = "Convert this voice note into a structured format:\n\nTranscript: $transcript\n\nPlease provide:\n1. Summary (2-3 sentences)\n2. Bullet points of key information\n3. Action items (max 5, starting with verbs)"
                        )
                    ),
                    max_tokens = 500,
                    temperature = 0.3f
                )
                
                val response = retrofit.generateSummary(
                    authorization = "Bearer $apiKey",
                    request = chatRequest
                )
                
                val choices = response.choices
                val aiText = if (choices.isNotEmpty()) {
                    choices[0].message.content ?: "Failed to generate summary"
                } else {
                    "Failed to generate summary"
                }
                
                parseAIResponse(aiText)
                
            } catch (e: Exception) {
                AIResponse(
                    summary = "AI processing failed: ${e.message}",
                    actionItems = listOf("Review transcript manually")
                )
            }
        }
    }
    
    private fun parseAIResponse(aiText: String): AIResponse {
        try {
            val lines = aiText.split("\n").filter { it.isNotBlank() }
            
            var summary = ""
            val bulletPoints = mutableListOf<String>()
            val actionItems = mutableListOf<String>()
            
            var currentSection = ""
            
            for (line in lines) {
                when {
                    line.contains("Summary:") || line.contains("summary:") -> {
                        currentSection = "summary"
                    }
                    line.contains("Bullet") || line.contains("Key") || line.contains("Information") -> {
                        currentSection = "bullets"
                    }
                    line.contains("Action") || line.contains("Items") -> {
                        currentSection = "actions"
                    }
                    else -> {
                        when (currentSection) {
                            "summary" -> {
                                if (line.trim().isNotEmpty() && !line.contains("Summary:")) {
                                    summary += line.trim() + " "
                                }
                            }
                            "bullets" -> {
                                val cleanLine = line.trim().replace(Regex("^[-*•]\\s*"), "")
                                if (cleanLine.isNotEmpty()) {
                                    bulletPoints.add(cleanLine)
                                }
                            }
                            "actions" -> {
                                val cleanLine = line.trim().replace(Regex("^[-*•]\\s*"), "")
                                if (cleanLine.isNotEmpty()) {
                                    actionItems.add(cleanLine)
                                }
                            }
                        }
                    }
                }
            }
            
            // Clean up and format
            summary = summary.trim().replace(Regex("^Summary:\\s*"), "")
            
            // Ensure we have content
            if (summary.isEmpty()) {
                summary = "Voice note processed successfully"
            }
            
            if (bulletPoints.isEmpty()) {
                bulletPoints.add("Key information extracted from transcript")
            }
            
            if (actionItems.isEmpty()) {
                actionItems.add("Review voice note content")
            }
            
            return AIResponse(
                summary = summary,
                actionItems = actionItems.take(5)
            )
            
        } catch (e: Exception) {
            return AIResponse(
                summary = "Failed to parse AI response",
                actionItems = listOf("Review transcript manually")
            )
        }
    }
}

// Factory function to create service with API key
fun createCleanOpenAIService(context: Context): CleanOpenAIService {
    // In production, you would get this from secure storage
    val apiKey = "YOUR_OPENAI_API_KEY" // Replace with actual API key
    return CleanOpenAIService(apiKey)
}
