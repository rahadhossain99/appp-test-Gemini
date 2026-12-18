package com.lumi.ai.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumi.ai.data.ApiResult
import com.lumi.ai.data.AppSettings
import com.lumi.ai.data.ChatHistoryStore
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.ChatSession
import com.lumi.ai.data.FeedbackState
import com.lumi.ai.data.GeminiApiClient
import com.lumi.ai.data.LumiModel
import com.lumi.ai.data.LumiPalette
import com.lumi.ai.data.MessageRole
import com.lumi.ai.data.PromptSuggestion
import com.lumi.ai.data.SmartReplyEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val sessions: List<ChatSession> = emptyList(),
    val activeSessionId: String = "",
    val settings: AppSettings = AppSettings(),
    val isGenerating: Boolean = false,
    val statusBanner: String? = null
) {
    val activeSession: ChatSession?
        get() = sessions.firstOrNull { it.id == activeSessionId }

    val messages: List<ChatMessage>
        get() = activeSession?.messages.orEmpty()
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val historyStore = ChatHistoryStore(application)
    private val apiClient = GeminiApiClient()
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var generationJob: Job? = null

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val suggestions: List<PromptSuggestion> = listOf(
        PromptSuggestion(
            id = "study",
            title = "স্টাডি প্ল্যান",
            subtitle = "৩ ঘণ্টার ফোকাসড রুটিন",
            prompt = "আমার পরীক্ষার জন্য একটি ৩ ঘণ্টার কার্যকর স্টাডি প্ল্যান বানিয়ে দাও।"
        ),
        PromptSuggestion(
            id = "kotlin",
            title = "Kotlin কোড",
            subtitle = "Compose বাটন উদাহরণ",
            prompt = "Jetpack Compose-এ একটি ক্লিন Material 3 পিল বাটনের Kotlin কোড দেখাও।"
        ),
        PromptSuggestion(
            id = "email",
            title = "ইমেইল ড্রাফট",
            subtitle = "সংক্ষিপ্ত ও ভদ্র খসড়া",
            prompt = "একটি ভদ্র ও সংক্ষিপ্ত বাংলা ইমেইল ড্রাফট লিখে দাও।"
        ),
        PromptSuggestion(
            id = "hello",
            title = "Lumi পরিচিতি",
            subtitle = "কী কী সাহায্য করতে পারি",
            prompt = "হ্যালো! তুমি কী কী বিষয়ে সাহায্য করতে পারো?"
        )
    )

    init {
        val loadedSettings = loadSettings()
        val loadedSessions = historyStore.loadSessions()
        if (loadedSessions.isEmpty()) {
            val fresh = ChatSession()
            _uiState.value = ChatUiState(
                sessions = listOf(fresh),
                activeSessionId = fresh.id,
                settings = loadedSettings
            )
        } else {
            _uiState.value = ChatUiState(
                sessions = loadedSessions,
                activeSessionId = loadedSessions.first().id,
                settings = loadedSettings
            )
        }
    }

    private fun loadSettings(): AppSettings {
        val paletteName = prefs.getString(KEY_PALETTE, LumiPalette.MATCHA.name)
        val modelName = prefs.getString(KEY_MODEL, LumiModel.FAST.name)
        return AppSettings(
            palette = runCatching { LumiPalette.valueOf(paletteName.orEmpty()) }
                .getOrDefault(LumiPalette.MATCHA),
            darkMode = prefs.getBoolean(KEY_DARK_MODE, false),
            reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false),
            selectedModel = runCatching { LumiModel.valueOf(modelName.orEmpty()) }
                .getOrDefault(LumiModel.FAST),
            apiKey = prefs.getString(KEY_API_KEY, "").orEmpty()
        )
    }

    private fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_PALETTE, settings.palette.name)
            .putBoolean(KEY_DARK_MODE, settings.darkMode)
            .putBoolean(KEY_REDUCED_MOTION, settings.reducedMotion)
            .putString(KEY_MODEL, settings.selectedModel.name)
            .putString(KEY_API_KEY, settings.apiKey.trim())
            .apply()
    }

    fun updatePalette(palette: LumiPalette) {
        _uiState.update { state ->
            val updated = state.settings.copy(palette = palette)
            saveSettings(updated)
            state.copy(settings = updated)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.update { state ->
            val updated = state.settings.copy(darkMode = enabled)
            saveSettings(updated)
            state.copy(settings = updated)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        _uiState.update { state ->
            val updated = state.settings.copy(reducedMotion = enabled)
            saveSettings(updated)
            state.copy(settings = updated)
        }
    }

    fun selectModel(model: LumiModel) {
        _uiState.update { state ->
            val updated = state.settings.copy(selectedModel = model)
            saveSettings(updated)
            state.copy(settings = updated)
        }
    }

    fun updateApiKey(key: String) {
        _uiState.update { state ->
            val updated = state.settings.copy(apiKey = key.trim())
            saveSettings(updated)
            state.copy(settings = updated, statusBanner = null)
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun createNewSession() {
        stopGeneration()
        val existingEmpty = _uiState.value.sessions.firstOrNull { it.messages.isEmpty() }
        if (existingEmpty != null) {
            _uiState.update { it.copy(activeSessionId = existingEmpty.id, statusBanner = null) }
            return
        }
        val fresh = ChatSession()
        _uiState.update { state ->
            val updated = listOf(fresh) + state.sessions
            persistSessions(updated)
            state.copy(
                sessions = updated,
                activeSessionId = fresh.id,
                statusBanner = null
            )
        }
    }

    fun selectSession(sessionId: String) {
        if (sessionId == _uiState.value.activeSessionId) return
        stopGeneration()
        _uiState.update { it.copy(activeSessionId = sessionId, statusBanner = null) }
    }

    fun deleteSession(sessionId: String) {
        if (sessionId == _uiState.value.activeSessionId) {
            stopGeneration()
        }
        _uiState.update { state ->
            val remaining = state.sessions.filterNot { it.id == sessionId }
            val nextList = remaining.ifEmpty { listOf(ChatSession()) }
            val nextActive = if (state.activeSessionId == sessionId) {
                nextList.first().id
            } else {
                state.activeSessionId
            }
            persistSessions(nextList)
            state.copy(sessions = nextList, activeSessionId = nextActive)
        }
    }

    fun clearAllHistory() {
        stopGeneration()
        historyStore.clearAll()
        val fresh = ChatSession()
        _uiState.update {
            it.copy(
                sessions = listOf(fresh),
                activeSessionId = fresh.id,
                statusBanner = "সব চ্যাট ইতিহাস মুছে ফেলা হয়েছে।"
            )
        }
    }

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _uiState.value.isGenerating) return

        val state = _uiState.value
        val sessionId = state.activeSessionId
        val model = state.settings.selectedModel

        val userMessage = ChatMessage(
            role = MessageRole.USER,
            content = text,
            model = model
        )
        val assistantPlaceholder = ChatMessage(
            role = MessageRole.ASSISTANT,
            content = "",
            model = model,
            isStreaming = true
        )

        val historyForApi = state.messages + userMessage
        _uiState.update { current ->
            val updatedSessions = current.sessions.map { session ->
                if (session.id == sessionId) {
                    val newTitle = if (session.messages.isEmpty()) {
                        text.replace('\n', ' ').take(38)
                    } else {
                        session.title
                    }
                    session.copy(
                        title = newTitle,
                        updatedAt = System.currentTimeMillis(),
                        messages = session.messages + userMessage + assistantPlaceholder
                    )
                } else {
                    session
                }
            }.sortedByDescending { it.updatedAt }
            persistSessions(updatedSessions)
            current.copy(
                sessions = updatedSessions,
                isGenerating = true,
                statusBanner = null
            )
        }

        launchReplyJob(
            sessionId = sessionId,
            assistantMessageId = assistantPlaceholder.id,
            prompt = text,
            historyForApi = historyForApi,
            model = model,
            apiKey = state.settings.apiKey
        )
    }

    fun regenerateFromMessage(assistantMessageId: String) {
        if (_uiState.value.isGenerating) return
        val state = _uiState.value
        val session = state.activeSession ?: return
        val index = session.messages.indexOfFirst { it.id == assistantMessageId }
        if (index <= 0) return

        val precedingUser = session.messages.take(index).lastOrNull { it.role == MessageRole.USER } ?: return
        val historyForApi = session.messages.take(index)
        val model = state.settings.selectedModel

        _uiState.update { current ->
            val updatedSessions = current.sessions.map { s ->
                if (s.id == session.id) {
                    s.copy(
                        updatedAt = System.currentTimeMillis(),
                        messages = s.messages.map { m ->
                            if (m.id == assistantMessageId) {
                                m.copy(
                                    content = "",
                                    model = model,
                                    feedback = FeedbackState.NONE,
                                    isStreaming = true,
                                    isError = false,
                                    isOfflineReply = false
                                )
                            } else m
                        }
                    )
                } else s
            }
            current.copy(sessions = updatedSessions, isGenerating = true, statusBanner = null)
        }

        launchReplyJob(
            sessionId = session.id,
            assistantMessageId = assistantMessageId,
            prompt = precedingUser.content,
            historyForApi = historyForApi,
            model = model,
            apiKey = state.settings.apiKey
        )
    }

    fun toggleFeedback(messageId: String, target: FeedbackState) {
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.id == state.activeSessionId) {
                    session.copy(
                        messages = session.messages.map { msg ->
                            if (msg.id == messageId) {
                                val next = if (msg.feedback == target) FeedbackState.NONE else target
                                msg.copy(feedback = next)
                            } else msg
                        }
                    )
                } else session
            }
            persistSessions(updatedSessions)
            state.copy(sessions = updatedSessions)
        }
    }

    fun stopGeneration() {
        generationJob?.cancel()
        generationJob = null
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                session.copy(
                    messages = session.messages.map { msg ->
                        if (msg.isStreaming) {
                            msg.copy(
                                isStreaming = false,
                                content = msg.content.ifBlank { "উত্তর তৈরি করা থামানো হয়েছে।" }
                            )
                        } else msg
                    }
                )
            }
            persistSessions(updatedSessions)
            state.copy(sessions = updatedSessions, isGenerating = false)
        }
    }

    private fun launchReplyJob(
        sessionId: String,
        assistantMessageId: String,
        prompt: String,
        historyForApi: List<ChatMessage>,
        model: LumiModel,
        apiKey: String
    ) {
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            try {
                val (finalText, isError, isOffline) = if (apiKey.isNotBlank()) {
                    when (val result = apiClient.generateReply(apiKey, model, historyForApi)) {
                        is ApiResult.Success -> Triple(result.text, false, false)
                        is ApiResult.Failure -> {
                            if (result.isOffline) {
                                val offlineText = SmartReplyEngine.generate(prompt, model)
                                _uiState.update { it.copy(statusBanner = result.userMessage) }
                                Triple(offlineText, false, true)
                            } else {
                                Triple(result.userMessage, true, false)
                            }
                        }
                    }
                } else {
                    delay(280)
                    Triple(SmartReplyEngine.generate(prompt, model), false, true)
                }

                streamWordByWord(
                    sessionId = sessionId,
                    messageId = assistantMessageId,
                    fullText = finalText,
                    isError = isError,
                    isOfflineReply = isOffline
                )
            } catch (_: CancellationException) {
                // Already finalized by stopGeneration()
            } finally {
                _uiState.update { it.copy(isGenerating = false) }
            }
        }
    }

    private suspend fun streamWordByWord(
        sessionId: String,
        messageId: String,
        fullText: String,
        isError: Boolean,
        isOfflineReply: Boolean
    ) {
        val tokens = fullText.split(Regex("(?<=\\s)"))
        val reducedMotion = _uiState.value.settings.reducedMotion

        if (reducedMotion || isError || tokens.size <= 3) {
            updateAssistantMessage(sessionId, messageId, fullText, isStreaming = false, isError = isError, isOfflineReply = isOfflineReply)
            return
        }

        val buffer = StringBuilder()
        val chunkSize = if (tokens.size > 90) 3 else 2
        var i = 0
        while (i < tokens.size) {
            val end = minOf(i + chunkSize, tokens.size)
            for (j in i until end) {
                buffer.append(tokens[j])
            }
            val done = end >= tokens.size
            updateAssistantMessage(
                sessionId = sessionId,
                messageId = messageId,
                content = buffer.toString(),
                isStreaming = !done,
                isError = false,
                isOfflineReply = isOfflineReply,
                persist = done
            )
            i = end
            if (!done) delay(28)
        }
    }

    private fun updateAssistantMessage(
        sessionId: String,
        messageId: String,
        content: String,
        isStreaming: Boolean,
        isError: Boolean,
        isOfflineReply: Boolean,
        persist: Boolean = true
    ) {
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.id == sessionId) {
                    session.copy(
                        messages = session.messages.map { msg ->
                            if (msg.id == messageId) {
                                msg.copy(
                                    content = content,
                                    isStreaming = isStreaming,
                                    isError = isError,
                                    isOfflineReply = isOfflineReply
                                )
                            } else msg
                        }
                    )
                } else session
            }
            if (persist) persistSessions(updatedSessions)
            state.copy(sessions = updatedSessions)
        }
    }

    private fun persistSessions(sessions: List<ChatSession>) {
        val toSave = sessions.filter { it.messages.isNotEmpty() }
        historyStore.saveSessions(toSave)
    }

    override fun onCleared() {
        generationJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val PREFS_NAME = "lumi_private_prefs"
        private const val KEY_PALETTE = "palette"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_REDUCED_MOTION = "reduced_motion"
        private const val KEY_MODEL = "selected_model"
        private const val KEY_API_KEY = "gemini_api_key"
    }
}
