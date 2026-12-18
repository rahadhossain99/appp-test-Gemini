package com.lumi.ai.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Failure(val userMessage: String, val isOffline: Boolean = false) : GeminiResult()
}

object GeminiApiClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    suspend fun generateReply(
        apiKey: String,
        modelMode: LumiModelMode,
        history: List<ChatMessage>,
        latestUserPrompt: String
    ): GeminiResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            return@withContext GeminiResult.Failure(
                userMessage = "No Gemini API key configured.",
                isOffline = true
            )
        }

        val endpoint = "$BASE_URL/${modelMode.geminiModelId}:generateContent"
        var connection: HttpURLConnection? = null

        try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = if (modelMode == LumiModelMode.FAST) 90_000 else 300_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", trimmedKey)
            }

            val contentsArray = JSONArray()
            val contextWindow = history
                .filter { !it.isError && it.content.isNotBlank() }
                .takeLast(12)
                .dropWhile { it.role != MessageRole.USER }

            for (msg in contextWindow) {
                val roleStr = if (msg.role == MessageRole.USER) "user" else "model"
                val parts = JSONArray().put(JSONObject().put("text", msg.content))
                contentsArray.put(
                    JSONObject()
                        .put("role", roleStr)
                        .put("parts", parts)
                )
            }

            if (contextWindow.lastOrNull()?.role != MessageRole.USER) {
                val parts = JSONArray().put(JSONObject().put("text", latestUserPrompt))
                contentsArray.put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", parts)
                )
            }

            val body = JSONObject().apply {
                put("contents", contentsArray)
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are Lumi AI, a helpful, concise, bilingual (Bengali and English) assistant. Respond in the user's language using clean Markdown."
                            )
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                                                .put("maxOutputTokens", if (modelMode == LumiModelMode.FAST) 8192 else 32768)
                        .put(
                            "thinkingConfig",
                            JSONObject().put(
                                "thinkingLevel",
                                if (modelMode == LumiModelMode.FAST) "LOW" else "HIGH"
                            )
                        )
                )
            }

            connection.outputStream.use { os ->
                os.write(body.toString().toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code !in 200..299) {
                val apiError = runCatching {
                    JSONObject(responseText).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty()
                val readable = when (code) {
                    400 -> "Bad request (400). ${apiError.ifBlank { "Check your prompt or model." }}"
                    401, 403 -> "Invalid or unauthorized API key ($code). Please verify your key in Settings."
                    404 -> "Model not available (404). Try switching between Lumi Fast and Lumi Deep."
                    429 -> "Rate limit reached (429). Please wait a moment and try again."
                    else -> "Server error ($code). ${apiError.ifBlank { "Please try again." }}"
                }
                return@withContext GeminiResult.Failure(readable, isOffline = false)
            }

            val parsed = JSONObject(responseText)
            val candidates = parsed.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val parts = firstCandidate?.optJSONObject("content")?.optJSONArray("parts")
            val builder = StringBuilder()
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val text = parts.optJSONObject(i)?.optString("text").orEmpty()
                    if (text.isNotEmpty()) {
                        builder.append(text)
                    }
                }
            }

            val finalReply = builder.toString().trim()
            if (finalReply.isEmpty()) {
                GeminiResult.Failure("Received an empty response from Gemini.", isOffline = false)
            } else {
                GeminiResult.Success(finalReply)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: java.net.UnknownHostException) {
            GeminiResult.Failure("No internet connection. Switched to offline reply.", isOffline = true)
        } catch (_: java.net.SocketTimeoutException) {
            GeminiResult.Failure("Request timed out. Switched to offline reply.", isOffline = true)
        } catch (e: Exception) {
            GeminiResult.Failure("Network error: ${e.message ?: "Unable to connect"}.", isOffline = true)
        } finally {
            connection?.disconnect()
        }
    }
}
