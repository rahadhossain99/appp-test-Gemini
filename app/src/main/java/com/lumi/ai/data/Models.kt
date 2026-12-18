package com.lumi.ai.data

import java.util.UUID

enum class MessageRole {
    USER,
    ASSISTANT
}

enum class MessageFeedback {
    NONE,
    LIKED,
    DISLIKED
}

enum class LumiModelMode(
    val displayName: String,
    val subtitle: String,
    val geminiModelId: String
) {
    FAST(
        displayName = "Lumi Fast",
        subtitle = "Gemini 2.5 Flash-Lite · fastest replies",
        geminiModelId = "gemini-2.5-flash-lite"
    ),
    DEEP(
        displayName = "Lumi Deep",
        subtitle = "Gemini 4 Hydrogen · smarter replies",
        geminiModelId = "gemini-4-hydrogen"
    )
}

enum class LumiPalette(
    val label: String,
    val previewHex: Long
) {
    MATCHA("Matcha", 0xFF2E6B3E),
    SOLAR_AMBER("Solar Amber", 0xFF9C5D00),
    ROYAL_INDIGO("Royal Indigo", 0xFF3E4EB8),
    DEEP_TEAL("Deep Teal", 0xFF006A6A),
    CORAL("Coral", 0xFFBA453B)
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val feedback: MessageFeedback = MessageFeedback.NONE,
    val modelLabel: String = ""
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New Chat",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList()
)

data class SuggestionPrompt(
    val title: String,
    val subtitle: String,
    val prompt: String
)
