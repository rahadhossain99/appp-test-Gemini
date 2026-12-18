package com.lumi.ai.data

import java.util.UUID

enum class LumiModel(
    val displayName: String,
    val subtitleBn: String,
    val apiModelId: String
) {
    FAST(
        displayName = "Lumi Fast",
        subtitleBn = "দ্রুত ও হালকা উত্তর",
        apiModelId = "gemini-2.5-flash"
    ),
    DEEP(
        displayName = "Lumi Deep",
        subtitleBn = "গভীর বিশ্লেষণ ও কোডিং",
        apiModelId = "gemini-2.5-pro"
    )
}

enum class MessageRole {
    USER,
    ASSISTANT
}

enum class FeedbackState {
    NONE,
    LIKED,
    DISLIKED
}

enum class LumiPalette(
    val displayName: String,
    val displayNameBn: String,
    val previewColorHex: Long
) {
    MATCHA("Matcha", "মাচা সবুজ", 0xFF3E6A1C),
    SOLAR_AMBER("Solar Amber", "সোলার অ্যাম্বার", 0xFF7D5800),
    ROYAL_INDIGO("Royal Indigo", "রয়্যাল ইন্ডিগো", 0xFF3E52B8),
    DEEP_TEAL("Deep Teal", "ডিপ টিল", 0xFF006A6A),
    CORAL("Coral", "কোরাল", 0xFFB33849)
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val model: LumiModel = LumiModel.FAST,
    val feedback: FeedbackState = FeedbackState.NONE,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val isOfflineReply: Boolean = false
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "নতুন কথোপকথন",
    val updatedAt: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList()
)

data class PromptSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val prompt: String
)

data class AppSettings(
    val palette: LumiPalette = LumiPalette.MATCHA,
    val darkMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val selectedModel: LumiModel = LumiModel.FAST,
    val apiKey: String = ""
)

sealed class ApiResult {
    data class Success(val text: String) : ApiResult()
    data class Failure(
        val code: Int?,
        val userMessage: String,
        val isOffline: Boolean = false
    ) : ApiResult()
}
