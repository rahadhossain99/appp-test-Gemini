package com.lumi.ai.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumi.ai.data.ChatHistoryStore
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.ChatSession
import com.lumi.ai.data.GeminiApiClient
import com.lumi.ai.data.GeminiResult
import com.lumi.ai.data.LumiModelMode
import com.lumi.ai.data.LumiPalette
import com.lumi.ai.data.MessageFeedback
import com.lumi.ai.data.MessageRole
import com.lumi.ai.data.SmartReplyEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LumiUiState(
    val sessions: List<ChatSession> = emptyList(),
    val activeSessionId: String? = null,
    val inputText: String = "",
    val isGenerating: Boolean = false,
    val modelMode: LumiModelMode = LumiModelMode.FAST,
    val palette: LumiPalette = LumiPalette.MATCHA,
    val darkMode: Boolean = false,
    val reduceMotion: Boolean = false,
    val apiKey: String = "",
    val statusHint: String? = null
) {
    val activeSession: ChatSession?
        get() = sessions.firstOrNull { it.id == activeSessionId }

    val activeMessages: List<ChatMessage>
        get() = activeSession?.messages.orEmpty()
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("lumi_prefs", Context.MODE_PRIVATE)
    private val store = ChatHistoryStore(application)

    private val _uiState = MutableStateFlow(LumiUiState())
    val uiState: StateFlow<LumiUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null

    init {
        val loadedSessions = store.loadSessions()
        val savedPalette = runCatching {
            LumiPalette.valueOf(prefs.getString("palette", LumiPalette.MATCHA.name) ?: LumiPalette.MATCHA.name)
        }.getOrDefault(LumiPalette.MATCHA)
        val savedMode = runCatching {
            LumiModelMode.valueOf(prefs.getString("model_mode", LumiModelMode.FAST.name) ?: LumiModelMode.FAST.name)
        }.getOrDefault(LumiModelMode.FAST)
        val savedDark = prefs.getBoolean("dark_mode", false)
        val savedReduce = prefs.getBoolean("reduce_motion", false)
        val savedKey = prefs.getString("gemini_api_key", "").orEmpty()

        _uiState.value = LumiUiState(
            sessions = loadedSessions,
            activeSessionId = loadedSessions.firstOrNull()?.id,
            modelMode = savedMode,
            palette = savedPalette,
            darkMode = savedDark,
            reduceMotion = savedReduce,
            apiKey = savedKey
        )
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun clearStatusHint() {
        _uiState.update { it.copy(statusHint = null) }
    }

    fun setPalette(palette: LumiPalette) {
        prefs.edit().putString("palette", palette.name).apply()
        _uiState.update { it.copy(palette = palette) }
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        _uiState.update { it.copy(darkMode = enabled) }
    }

    fun setReduceMotion(enabled: Boolean) {
        prefs.edit().putBoolean("reduce_motion", enabled).apply()
        _uiState.update { it.copy(reduceMotion = enabled) }
    }

    fun setModelMode(mode: LumiModelMode) {
        prefs.edit().putString("model_mode", mode.name).apply()
        _uiState.update { it.copy(modelMode = mode) }
    }

    fun setApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString("gemini_api_key", clean).apply()
        _uiState.update { it.copy(apiKey = clean, statusHint = if (clean.isNotEmpty()) "API key saved" else "Using offline smart mode") }
    }

    fun startNewChat() {
        stopGeneration()
        _uiState.update { it.copy(activeSessionId = null, inputText = "", statusHint = null) }
    }

    fun selectSession(sessionId: String) {
        stopGeneration()
        _uiState.update { it.copy(activeSessionId = sessionId, statusHint = null) }
    }

    fun deleteSession(sessionId: String) {
        _uiState.update { state ->
            val updated = state.sessions.filterNot { it.id == sessionId }
            val nextActive = if (state.activeSessionId == sessionId) updated.firstOrNull()?.id else state.activeSessionId
            store.saveSessions(updated)
            state.copy(sessions = updated, activeSessionId = nextActive)
        }
    }

    fun clearAllHistory() {
        stopGeneration()
        store.saveSessions(emptyList())
        _uiState.update { it.copy(sessions = emptyList(), activeSessionId = null, statusHint = "History cleared") }
    }

    fun setFeedback(messageId: String, feedback: MessageFeedback) {
        _uiState.update { state ->
            val activeId = state.activeSessionId ?: return@update state
            val updated = state.sessions.map { session ->
                if (session.id != activeId) session else session.copy(
                    messages = session.messages.map { msg ->
                        if (msg.id == messageId) {
                            val next = if (msg.feedback == feedback) MessageFeedback.NONE else feedback
                            msg.copy(feedback = next)
                        } else msg
                    }
                )
            }
            store.saveSessions(updated)
            state.copy(sessions = updated)
        }
    }

    fun sendMessage(overridePrompt: String? = null) {
        val state = _uiState.value
        val prompt = (overridePrompt ?: state.inputText).trim()
        if (prompt.isEmpty() || state.isGenerating) return

        val now = System.currentTimeMillis()
        val userMsg = ChatMessage(
            role = MessageRole.USER,
            content = prompt,
            timestampMillis = now
        )

        val currentId = state.activeSessionId
        val updatedSessions: List<ChatSession>
        val targetSessionId: String

        if (currentId == null || state.sessions.none { it.id == currentId }) {
            val title = buildSessionTitle(prompt)
            val newSession = ChatSession(
                title = title,
                createdAtMillis = now,
                updatedAtMillis = now,
                messages = listOf(userMsg)
            )
            targetSessionId = newSession.id
            updatedSessions = listOf(newSession) + state.sessions
        } else {
            targetSessionId = currentId
            updatedSessions = state.sessions.map { session ->
                if (session.id == currentId) {
                    session.copy(
                        title = if (session.messages.isEmpty()) buildSessionTitle(prompt) else session.title,
                        updatedAtMillis = now,
                        messages = session.messages + userMsg
                    )
                } else session
            }.sortedByDescending { it.updatedAtMillis }
        }

        _uiState.update {
            it.copy(
                sessions = updatedSessions,
                activeSessionId = targetSessionId,
                inputText = "",
                isGenerating = true,
                statusHint = null
            )
        }
        store.saveSessions(updatedSessions)

        val historySnapshot = updatedSessions.firstOrNull { it.id == targetSessionId }?.messages.orEmpty()
        generateAssistantReply(
            sessionId = targetSessionId,
            prompt = prompt,
            history = historySnapshot,
            modelMode = state.modelMode,
            apiKey = state.apiKey
        )
    }

    fun regenerateLastReply() {
        val state = _uiState.value
        if (state.isGenerating) return
        val sessionId = state.activeSessionId ?: return
        val session = state.sessions.firstOrNull { it.id == sessionId } ?: return
        val lastUserMsg = session.messages.lastOrNull { it.role == MessageRole.USER } ?: return

        val trimmedMessages = if (session.messages.lastOrNull()?.role == MessageRole.ASSISTANT) {
            session.messages.dropLast(1)
        } else {
            session.messages
        }

        val updatedSessions = state.sessions.map { s ->
            if (s.id == sessionId) s.copy(messages = trimmedMessages, updatedAtMillis = System.currentTimeMillis()) else s
        }
        _uiState.update { it.copy(sessions = updatedSessions, isGenerating = true, statusHint = null) }
        store.saveSessions(updatedSessions)

        generateAssistantReply(
            sessionId = sessionId,
            prompt = lastUserMsg.content,
            history = trimmedMessages,
            modelMode = state.modelMode,
            apiKey = state.apiKey
        )
    }

    fun stopGeneration() {
        streamJob?.cancel()
        streamJob = null
        _uiState.update { state ->
            val updated = state.sessions.map { session ->
                if (session.id == state.activeSessionId) {
                    session.copy(messages = session.messages.map { it.copy(isStreaming = false) })
                } else session
            }
            if (state.isGenerating) store.saveSessions(updated)
            state.copy(sessions = updated, isGenerating = false)
        }
    }

    private fun generateAssistantReply(
        sessionId: String,
        prompt: String,
        history: List<ChatMessage>,
        modelMode: LumiModelMode,
        apiKey: String
    ) {
        val assistantMsg = ChatMessage(
            role = MessageRole.ASSISTANT,
            content = "",
            isStreaming = true,
            modelLabel = modelMode.displayName
        )

        _uiState.update { state ->
            val updated = state.sessions.map { s ->
                if (s.id == sessionId) s.copy(messages = s.messages + assistantMsg) else s
            }
            state.copy(sessions = updated)
        }

        streamJob?.cancel()
        streamJob = viewModelScope.launch {
            val fullText: String
            var isError = false
            var hint: String? = null

            if (apiKey.isNotBlank()) {
                when (val result = GeminiApiClient.generateReply(apiKey, modelMode, history, prompt)) {
                    is GeminiResult.Success -> fullText = result.text
                    is GeminiResult.Failure -> {
                        if (result.isOffline) {
                            hint = result.userMessage
                            fullText = SmartReplyEngine.generate(prompt, modelMode)
                        } else {
                            isError = true
                            fullText = result.userMessage
                        }
                    }
                }
            } else {
                delay(280)
                fullText = SmartReplyEngine.generate(prompt, modelMode)
            }

            if (_uiState.value.reduceMotion || fullText.length < 20) {
                updateAssistantMessage(sessionId, assistantMsg.id, fullText, isStreaming = false, isError = isError)
            } else {
                val chunkSize = if (fullText.length > 400) 6 else 4
                var cursor = 0
                while (cursor < fullText.length) {
                    cursor = (cursor + chunkSize).coerceAtMost(fullText.length)
                    updateAssistantMessage(
                        sessionId = sessionId,
                        messageId = assistantMsg.id,
                        text = fullText.substring(0, cursor),
                        isStreaming = cursor < fullText.length,
                        isError = isError
                    )
                    delay(16)
                }
            }

            _uiState.update { state ->
                store.saveSessions(state.sessions)
                state.copy(isGenerating = false, statusHint = hint)
            }
        }
    }

    private fun updateAssistantMessage(
        sessionId: String,
        messageId: String,
        text: String,
        isStreaming: Boolean,
        isError: Boolean
    ) {
        _uiState.update { state ->
            val updated = state.sessions.map { session ->
                if (session.id != sessionId) session else session.copy(
                    updatedAtMillis = System.currentTimeMillis(),
                    messages = session.messages.map { msg ->
                        if (msg.id == messageId) {
                            msg.copy(content = text, isStreaming = isStreaming, isError = isError)
                        } else msg
                    }
                )
            }
            state.copy(sessions = updated)
        }
    }

    private fun buildSessionTitle(prompt: String): String {
        val clean = prompt.replace("\n", " ").trim()
        return if (clean.length <= 36) clean else clean.take(36).trimEnd() + "…"
    }
}
