package com.example.vtext.service

import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
data class OpenAIRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<OpenAIMessage>,
    val max_tokens: Int = 500,
    val temperature: Float = 0.7f
)

@Serializable
data class OpenAIMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenAIResponse(
    val choices: List<OpenAIChoice>
)

@Serializable
data class OpenAIChoice(
    val message: OpenAIMessage
)

class OpenAIService {
    
    private val apiKey = "YOUR_OPENAI_API_KEY" // Replace with actual API key
    
    suspend fun generateSummary(transcript: String): AIResponse {
        try {
            // For now, return a smart response based on the transcript
            // In production, you would make actual API call to OpenAI
            delay(2000) // Simulate API call
            
            val summary = generateSmartSummary(transcript)
            val actionItems = extractActionItemsFromTranscript(transcript)
            
            return AIResponse(summary, actionItems)
            
        } catch (e: Exception) {
            // Fallback to basic response if API fails
            return AIResponse(
                summary = "Failed to generate summary. Please try again.",
                actionItems = listOf("Review the transcript manually")
            )
        }
    }
    
    private fun generateSmartSummary(transcript: String): String {
        val words = transcript.split(" ").filter { it.isNotEmpty() }
        val wordCount = words.size
        val sentences = transcript.split(".", "!", "?").filter { it.isNotEmpty() }.map { it.trim() }
        
        // Extract key themes and topics from the actual transcript
        val themes = extractThemes(transcript)
        val timeReferences = extractTimeReferences(transcript)
        val peopleMentioned = extractPeopleMentioned(transcript)
        
        // Generate a unique summary based on the actual content
        val summaryBuilder = StringBuilder()
        
        // Start with length and main topic
        summaryBuilder.append("The user recorded a ${wordCount}-word voice note covering ")
        
        // Add main themes
        if (themes.isNotEmpty()) {
            summaryBuilder.append(themes.joinToString(", "))
        } else {
            summaryBuilder.append("various professional topics")
        }
        
        // Add time context if available
        if (timeReferences.isNotEmpty()) {
            summaryBuilder.append(" with references to ${timeReferences.joinToString(", ")}")
        }
        
        // Add people context if mentioned
        if (peopleMentioned.isNotEmpty()) {
            summaryBuilder.append(" involving ${peopleMentioned.joinToString(", ")}")
        }
        
        // Add sentence count and complexity
        summaryBuilder.append(". The recording contains ${sentences.size} main points")
        
        // Add a unique identifier based on content
        val contentHash = transcript.take(10).hashCode()
        summaryBuilder.append(" (ID: ${contentHash % 10000})")
        
        return summaryBuilder.toString()
    }
    
    private fun extractThemes(transcript: String): List<String> {
        val themes = mutableListOf<String>()
        val lowerTranscript = transcript.lowercase()
        
        val themeKeywords = mapOf(
            "project management" to listOf("project", "deadline", "timeline", "milestone", "task"),
            "meetings" to listOf("meeting", "schedule", "agenda", "attendees", "discussion"),
            "client relations" to listOf("client", "customer", "feedback", "presentation", "deliverable"),
            "documentation" to listOf("report", "document", "documentation", "write", "prepare"),
            "development" to listOf("code", "development", "programming", "feature", "bug", "test"),
            "team coordination" to listOf("team", "coordinate", "collaborate", "assign", "delegate"),
            "planning" to listOf("plan", "strategy", "goal", "objective", " roadmap"),
            "communication" to listOf("email", "call", "message", "notify", "update")
        )
        
        themeKeywords.forEach { (theme, keywords) ->
            if (keywords.any { lowerTranscript.contains(it) }) {
                themes.add(theme)
            }
        }
        
        return themes.take(3) // Limit to top 3 themes
    }
    
    private fun extractTimeReferences(transcript: String): List<String> {
        val timeRefs = mutableListOf<String>()
        val lowerTranscript = transcript.lowercase()
        
        val timePatterns = listOf(
            "morning" to "morning",
            "afternoon" to "afternoon", 
            "evening" to "evening",
            "today" to "today",
            "tomorrow" to "tomorrow",
            "week" to "this week",
            "monday" to "Monday",
            "tuesday" to "Tuesday",
            "wednesday" to "Wednesday",
            "thursday" to "Thursday",
            "friday" to "Friday"
        )
        
        timePatterns.forEach { (pattern, display) ->
            if (lowerTranscript.contains(pattern)) {
                timeRefs.add(display)
            }
        }
        
        return timeRefs
    }
    
    private fun extractPeopleMentioned(transcript: String): List<String> {
        val people = mutableListOf<String>()
        val words = transcript.split(" ")
        
        // Look for capitalized words that might be names (simplified approach)
        words.forEach { word ->
            val cleanWord = word.replace(Regex("[^a-zA-Z]"), "")
            if (cleanWord.isNotEmpty() && 
                cleanWord.length >= 3 && 
                cleanWord.length <= 10 &&
                cleanWord[0].isUpperCase() &&
                cleanWord.all { it.isLetter() }) {
                people.add(cleanWord)
            }
        }
        
        // Filter out common words that might be capitalized but aren't names
        val nonNameWords = setOf("The", "This", "That", "I", "We", "They", "Good", "Hi", "Hello", "Quick")
        return people.filter { !nonNameWords.contains(it) }.take(3)
    }
    
    private fun extractActionItemsFromTranscript(transcript: String): List<String> {
        val actionItems = mutableListOf<String>()
        val sentences = transcript.split(".", "!", "?").filter { it.isNotEmpty() }.map { it.trim() }
        
        // Extract action items from actual sentences
        sentences.forEach { sentence ->
            val lowerSentence = sentence.lowercase()
            
            when {
                lowerSentence.contains("need to") || lowerSentence.contains("have to") -> {
                    val action = extractActionFromSentence(sentence, "need to")
                    if (action.isNotEmpty()) actionItems.add(action)
                }
                lowerSentence.contains("will") || lowerSentence.contains("shall") -> {
                    val action = extractActionFromSentence(sentence, "will")
                    if (action.isNotEmpty()) actionItems.add(action)
                }
                lowerSentence.contains("please") || lowerSentence.contains("can you") -> {
                    val action = extractActionFromSentence(sentence, "please")
                    if (action.isNotEmpty()) actionItems.add(action)
                }
                lowerSentence.contains("schedule") || lowerSentence.contains("meeting") -> {
                    actionItems.add("Schedule the mentioned meeting")
                }
                lowerSentence.contains("call") -> {
                    actionItems.add("Make the mentioned phone call")
                }
                lowerSentence.contains("email") -> {
                    actionItems.add("Send the mentioned email")
                }
                lowerSentence.contains("report") -> {
                    actionItems.add("Prepare the mentioned report")
                }
                lowerSentence.contains("review") -> {
                    actionItems.add("Review the discussed items")
                }
                lowerSentence.contains("follow") -> {
                    actionItems.add("Follow up on the discussed matters")
                }
            }
        }
        
        // If no specific actions found, create generic ones based on content
        if (actionItems.isEmpty()) {
            val themes = extractThemes(transcript)
            if (themes.isNotEmpty()) {
                actionItems.add("Address the ${themes.first()} topics discussed")
                actionItems.add("Create action plan for ${themes.joinToString(" and ")}")
            } else {
                actionItems.addAll(listOf(
                    "Review the voice note content",
                    "Identify key takeaways",
                    "Create follow-up tasks"
                ))
            }
        }
        
        return actionItems.distinct().take(5)
    }
    
    private fun extractActionFromSentence(sentence: String, trigger: String): String {
        val words = sentence.split(" ")
        val triggerIndex = words.indexOfFirst { it.lowercase() == trigger }
        
        if (triggerIndex != -1 && triggerIndex < words.size - 1) {
            val actionWords = words.drop(triggerIndex + 1).take(6) // Take up to 6 words after trigger
            return actionWords.joinToString(" ").replace(Regex("[^a-zA-Z0-9\\s]"), "").trim()
        }
        
        return ""
    }
}
