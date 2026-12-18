package com.lumi.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ChatHistoryStore(context: Context) {

    private val storageFile = File(context.filesDir, FILE_NAME)
    private val tempFile = File(context.filesDir, "$FILE_NAME.tmp")
    private val lock = Any()

    fun loadSessions(): List<ChatSession> = synchronized(lock) {
        if (!storageFile.exists()) return emptyList()
        return try {
            val raw = storageFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(parseSession(obj))
                }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSessions(sessions: List<ChatSession>) = synchronized(lock) {
        try {
            val array = JSONArray()
            sessions.sortedByDescending { it.updatedAt }.forEach { session ->
                array.put(serializeSession(session))
            }
            val payload = array.toString()
            tempFile.writeText(payload, Charsets.UTF_8)
            if (!tempFile.renameTo(storageFile)) {
                storageFile.writeText(payload, Charsets.UTF_8)
                tempFile.delete()
            }
        } catch (_: Exception) {
            // Preserve previous intact file if write fails
        }
    }

    fun clearAll() = synchronized(lock) {
        if (tempFile.exists()) tempFile.delete()
        if (storageFile.exists()) storageFile.delete()
    }

    private fun serializeSession(session: ChatSession): JSONObject = JSONObject().apply {
        put("id", session.id)
        put("title", session.title)
        put("updatedAt", session.updatedAt)
        val msgs = JSONArray()
        session.messages.forEach { msg ->
            msgs.put(JSONObject().apply {
                put("id", msg.id)
                put("role", msg.role.name)
                put("content", msg.content)
                put("timestamp", msg.timestamp)
                put("model", msg.model.name)
                put("feedback", msg.feedback.name)
                put("isError", msg.isError)
                put("isOfflineReply", msg.isOfflineReply)
            })
        }
        put("messages", msgs)
    }

    private fun parseSession(obj: JSONObject): ChatSession {
        val msgsArray = obj.optJSONArray("messages") ?: JSONArray()
        val messages = buildList(msgsArray.length()) {
            for (i in 0 until msgsArray.length()) {
                val m = msgsArray.optJSONObject(i) ?: continue
                add(
                    ChatMessage(
                        id = m.optString("id"),
                        role = runCatching { MessageRole.valueOf(m.optString("role")) }
                            .getOrDefault(MessageRole.ASSISTANT),
                        content = m.optString("content"),
                        timestamp = m.optLong("timestamp", System.currentTimeMillis()),
                        model = runCatching { LumiModel.valueOf(m.optString("model")) }
                            .getOrDefault(LumiModel.FAST),
                        feedback = runCatching { FeedbackState.valueOf(m.optString("feedback")) }
                            .getOrDefault(FeedbackState.NONE),
                        isStreaming = false,
                        isError = m.optBoolean("isError", false),
                        isOfflineReply = m.optBoolean("isOfflineReply", false)
                    )
                )
            }
        }
        return ChatSession(
            id = obj.optString("id"),
            title = obj.optString("title", "নতুন কথোপকথন"),
            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
            messages = messages
        )
    }

    companion object {
        private const val FILE_NAME = "lumi_sessions_v2.json"
    }
}
