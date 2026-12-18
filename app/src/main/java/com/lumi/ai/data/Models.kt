package com.lumi.ai.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class LumiModel(val title: String, val subtitle: String) {
    FAST("Lumi Fast", "দ্রুত ও সাবলীল উত্তর"),
    DEEP("Lumi Deep", "গভীর বিশ্লেষণ ও কোডিং")
}

enum class LumiPalette(
    val id: String,
    val label: String,
    val labelBn: String,
    val primary: Color,
    val gradientEnd: Color,
    val surface: Color,
    val highlight: Color,
    val navTint: Color,
    val container: Color,
    val containerHigh: Color
) {
    MATCHA(
        id = "matcha",
        label = "Matcha",
        labelBn = "মাচা",
        primary = Color(0xFF2E8B22),
        gradientEnd = Color(0xFFDCE060),
        surface = Color(0xFFF5F8F3),
        highlight = Color(0xFFFBF1B3),
        navTint = Color(0xFFE3EFE0),
        container = Color(0xFFEAF2E7),
        containerHigh = Color(0xFFDDE9D8)
    ),
    SOLAR_AMBER(
        id = "solar_amber",
        label = "Solar Amber",
        labelBn = "সোলার অ্যাম্বার",
        primary = Color(0xFFD64D00),
        gradientEnd = Color(0xFFFBC02D),
        surface = Color(0xFFFFF7EE),
        highlight = Color(0xFFFFE8A3),
        navTint = Color(0xFFF8E6CF),
        container = Color(0xFFFBF0E1),
        containerHigh = Color(0xFFF5E1C8)
    ),
    ROYAL_INDIGO(
        id = "royal_indigo",
        label = "Royal Indigo",
        labelBn = "রয়্যাল ইন্ডিগো",
        primary = Color(0xFF3949AB),
        gradientEnd = Color(0xFF9FA8DA),
        surface = Color(0xFFF4F5FC),
        highlight = Color(0xFFFFE8B3),
        navTint = Color(0xFFE4E7F7),
        container = Color(0xFFECEEF9),
        containerHigh = Color(0xFFDFE2F4)
    ),
    DEEP_TEAL(
        id = "deep_teal",
        label = "Deep Teal",
        labelBn = "ডিপ টিল",
        primary = Color(0xFF0F766E),
        gradientEnd = Color(0xFF99F6E4),
        surface = Color(0xFFF1FAF9),
        highlight = Color(0xFFFEF0C3),
        navTint = Color(0xFFDCF1EE),
        container = Color(0xFFE5F4F2),
        containerHigh = Color(0xFFD5EBE8)
    ),
    CORAL(
        id = "coral",
        label = "Coral",
        labelBn = "কোরাল",
        primary = Color(0xFFD94A38),
        gradientEnd = Color(0xFFF7C278),
        surface = Color(0xFFFFF6F4),
        highlight = Color(0xFFEDE2FF),
        navTint = Color(0xFFF7E3DE),
        container = Color(0xFFFAECE8),
        containerHigh = Color(0xFFF3DDD7)
    );

    companion object {
        fun fromId(id: String?): LumiPalette = entries.firstOrNull { it.id == id } ?: MATCHA
    }
}

enum class MessageFeedback {
    NONE, LIKED, DISLIKED
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val model: LumiModel = LumiModel.FAST,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val feedback: MessageFeedback = MessageFeedback.NONE
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val messages: List<ChatMessage> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class AppPreferences(
    val palette: LumiPalette = LumiPalette.MATCHA,
    val darkMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val typingSoundEnabled: Boolean = false,
    val selectedModel: LumiModel = LumiModel.FAST,
    val geminiApiKey: String = ""
)

data class SuggestionCardData(
    val id: String,
    val title: String,
    val subtitle: String,
    val prompt: String
)
