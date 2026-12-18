package com.lumi.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class ChatHistoryStore(private val context: Context) {

    private val fileName = "lumi_sessions_v2.json"

    private fun storeFile(): File = File(context.filesDir, fileName)

    fun loadSessions(): List<ChatSession> {
        val file = storeFile()
        if (!file.exists()) return emptyList()

        return try {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val root = JSONArray(raw)
            val result = ArrayList<ChatSession>(root.length())
            for (i in 0 until root.length()) {
                val obj = root.optJSONObject(i) ?: continue
                val messagesJson = obj.optJSONArray("messages") ?: JSONArray()
                val messages = ArrayList<ChatMessage>(messagesJson.length())
                for (j in 0 until messagesJson.length()) {
                    val m = messagesJson.optJSONObject(j) ?: continue
                    val role = runCatching {
                        MessageRole.valueOf(m.optString("role", MessageRole.USER.name))
                    }.getOrDefault(MessageRole.USER)
                    val feedback = runCatching {
                        MessageFeedback.valueOf(m.optString("feedback", MessageFeedback.NONE.name))
                    }.getOrDefault(MessageFeedback.NONE)
                    messages.add(
                        ChatMessage(
                            id = m.optString("id"),
                            role = role,
                            content = m.optString("content"),
                            timestampMillis = m.optLong("timestampMillis", System.currentTimeMillis()),
                            isStreaming = false,
                            isError = m.optBoolean("isError", false),
                            feedback = feedback,
                            modelLabel = m.optString("modelLabel", "")
                        )
                    )
                }
                result.add(
                    ChatSession(
                        id = obj.optString("id"),
                        title = obj.optString("title", "New Chat"),
                        createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                        updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis()),
                        messages = messages
                    )
                )
            }
            result.sortedByDescending { it.updatedAtMillis }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun saveSessions(sessions: List<ChatSession>) {
        val array = JSONArray()
        for (session in sessions) {
            val obj = JSONObject()
            obj.put("id", session.id)
            obj.put("title", session.title)
            obj.put("createdAtMillis", session.createdAtMillis)
            obj.put("updatedAtMillis", session.updatedAtMillis)
            val messagesJson = JSONArray()
            for (msg in session.messages) {
                val m = JSONObject()
                m.put("id", msg.id)
                m.put("role", msg.role.name)
                m.put("content", msg.content)
                m.put("timestampMillis", msg.timestampMillis)
                m.put("isError", msg.isError)
                m.put("feedback", msg.feedback.name)
                m.put("modelLabel", msg.modelLabel)
                messagesJson.put(m)
            }
            obj.put("messages", messagesJson)
            array.put(obj)
        }

        val target = storeFile()
        val temp = File(context.filesDir, "$fileName.tmp")
        try {
            temp.writeText(array.toString(), Charsets.UTF_8)
            if (target.exists()) {
                target.delete()
            }
            if (!temp.renameTo(target)) {
                target.writeText(array.toString(), Charsets.UTF_8)
                temp.delete()
            }
        } catch (_: Throwable) {
            temp.delete()
        }
    }
}
