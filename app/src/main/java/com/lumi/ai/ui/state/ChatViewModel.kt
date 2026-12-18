package com.lumi.ai.ui.state

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumi.ai.data.AppPreferences
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.ChatSession
import com.lumi.ai.data.GeminiApiClient
import com.lumi.ai.data.LocalPrefs
import com.lumi.ai.data.LumiModel
import com.lumi.ai.data.MessageFeedback
import com.lumi.ai.data.SmartReplyEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val preferences: AppPreferences = AppPreferences(),
    val sessions: List<ChatSession> = emptyList(),
    val activeSessionId: String? = null,
    val inputText: String = "",
    val isLoading: Boolean = false,
    val isStreaming: Boolean = false,
    val showSettings: Boolean = false,
    val showModelMenu: Boolean = false,
    val statusBanner: String? = null
) {
    val activeSession: ChatSession?
        get() = sessions.firstOrNull { it.id == activeSessionId }

    val messages: List<ChatMessage>
        get() = activeSession?.messages.orEmpty()
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsStore = LocalPrefs(application)
    private var streamJob: Job? = null
    private val toneGen = runCatching { ToneGenerator(AudioManager.STREAM_SYSTEM, 18) }.getOrNull()

    private val _uiState = MutableStateFlow(ChatUiState(preferences = prefsStore.load()))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChange(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun toggleSettings(show: Boolean) {
        _uiState.update { it.copy(showSettings = show) }
    }

    fun toggleModelMenu(show: Boolean) {
        _uiState.update { it.copy(showModelMenu = show) }
    }

    fun selectModel(model: LumiModel) {
        val next = _uiState.value.preferences.copy(selectedModel = model)
        prefsStore.save(next)
        _uiState.update { it.copy(preferences = next, showModelMenu = false) }
    }

    fun updatePreferences(next: AppPreferences) {
        prefsStore.save(next)
        _uiState.update { it.copy(preferences = next) }
    }

    fun showTransientBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        viewModelScope.launch {
            delay(2200)
            _uiState.update { if (it.statusBanner == message) it.copy(statusBanner = null) else it }
        }
    }

    fun startNewChat() {
        streamJob?.cancel()
        _uiState.update {
            it.copy(
                activeSessionId = null,
                inputText = "",
                isLoading = false,
                isStreaming = false
            )
        }
    }

    fun selectSession(sessionId: String) {
        streamJob?.cancel()
        _uiState.update {
            it.copy(activeSessionId = sessionId, isLoading = false, isStreaming = false)
        }
    }

    fun deleteSession(sessionId: String) {
        _uiState.update { state ->
            val updated = state.sessions.filterNot { it.id == sessionId }
            val nextActive = if (state.activeSessionId == sessionId) null else state.activeSessionId
            state.copy(sessions = updated, activeSessionId = nextActive)
        }
    }

    fun sendPrompt(overridePrompt: String? = null) {
        val prompt = (overridePrompt ?: _uiState.value.inputText).trim()
        if (prompt.isEmpty() || _uiState.value.isLoading || _uiState.value.isStreaming) return

        val model = _uiState.value.preferences.selectedModel
        val userMsg = ChatMessage(isUser = true, text = prompt, model = model)
        val currentSessionId = _uiState.value.activeSessionId

        val updatedSessions = if (currentSessionId == null) {
            val title = prompt.take(36) + if (prompt.length > 36) "…" else ""
            val created = ChatSession(title = title, messages = listOf(userMsg))
            listOf(created) + _uiState.value.sessions
        } else {
            _uiState.value.sessions.map { s ->
                if (s.id == currentSessionId) {
                    s.copy(messages = s.messages + userMsg, updatedAt = System.currentTimeMillis())
                } else s
            }
        }
        val targetId = currentSessionId ?: updatedSessions.first().id

        _uiState.update {
            it.copy(
                sessions = updatedSessions,
                activeSessionId = targetId,
                inputText = "",
                isLoading = true,
                isStreaming = false
            )
        }
        fetchAndStreamReply(sessionId = targetId, prompt = prompt, model = model)
    }

    fun regenerateMessage(messageId: String) {
        val session = _uiState.value.activeSession ?: return
        val idx = session.messages.indexOfFirst { it.id == messageId }
        if (idx <= 0) return
        val userPrompt = session.messages.subList(0, idx).lastOrNull { it.isUser }?.text ?: return
        val model = _uiState.value.preferences.selectedModel

        streamJob?.cancel()
        val trimmed = session.messages.take(idx)
        _uiState.update { state ->
            state.copy(
                sessions = state.sessions.map { s ->
                    if (s.id == session.id) s.copy(messages = trimmed) else s
                },
                isLoading = true,
                isStreaming = false
            )
        }
        fetchAndStreamReply(sessionId = session.id, prompt = userPrompt, model = model)
    }

    fun setFeedback(messageId: String, feedback: MessageFeedback) {
        _uiState.update { state ->
            val sid = state.activeSessionId ?: return@update state
            state.copy(
                sessions = state.sessions.map { session ->
                    if (session.id != sid) session else {
                        session.copy(
                            messages = session.messages.map { msg ->
                                if (msg.id == messageId) {
                                    msg.copy(feedback = if (msg.feedback == feedback) MessageFeedback.NONE else feedback)
                                } else msg
                            }
                        )
                    }
                }
            )
        }
    }

    private fun fetchAndStreamReply(sessionId: String, prompt: String, model: LumiModel) {
        streamJob?.cancel()
        streamJob = viewModelScope.launch {
            val apiKey = _uiState.value.preferences.geminiApiKey
            val minDelay = if (model == LumiModel.DEEP) 1150L else 750L
            val fullReply = if (apiKey.isNotBlank()) {
                val res = GeminiApiClient.generateContent(apiKey, prompt, model)
                res.getOrElse { err ->
                    "${err.message ?: "API সংযোগ ব্যর্থ হয়েছে।"}\n\n" +
                        SmartReplyEngine.generateReply(prompt, model)
                }
            } else {
                delay(minDelay)
                SmartReplyEngine.generateReply(prompt, model)
            }

            val aiMsg = ChatMessage(isUser = false, text = "", model = model, isStreaming = true)
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    isStreaming = true,
                    sessions = state.sessions.map { s ->
                        if (s.id == sessionId) s.copy(messages = s.messages + aiMsg) else s
                    }
                )
            }

            val tokens = fullReply.split(Regex("(?<=\\s)"))
            val builder = StringBuilder()
            val delayMs = if (model == LumiModel.FAST) 28L else 22L

            tokens.forEachIndexed { idx, token ->
                builder.append(token)
                val snapshot = builder.toString()
                if (_uiState.value.preferences.typingSoundEnabled && idx % 5 == 0) {
                    runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 8) }
                }
                _uiState.update { state ->
                    state.copy(
                        sessions = state.sessions.map { s ->
                            if (s.id != sessionId) s else {
                                s.copy(
                                    messages = s.messages.map { m ->
                                        if (m.id == aiMsg.id) m.copy(text = snapshot) else m
                                    }
                                )
                            }
                        }
                    )
                }
                delay(delayMs)
            }

            _uiState.update { state ->
                state.copy(
                    isStreaming = false,
                    sessions = state.sessions.map { s ->
                        if (s.id != sessionId) s else {
                            s.copy(
                                messages = s.messages.map { m ->
                                    if (m.id == aiMsg.id) m.copy(isStreaming = false) else m
                                }
                            )
                        }
                    }
                )
            }
        }
    }

    override fun onCleared() {
        toneGen?.release()
        super.onCleared()
    }
}
