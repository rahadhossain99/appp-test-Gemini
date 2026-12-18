package com.lumi.ai.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

class GeminiApiClient {

    suspend fun generateReply(
        apiKey: String,
        model: LumiModel,
        history: List<ChatMessage>,
        systemPrompt: String = DEFAULT_SYSTEM_PROMPT
    ): ApiResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            return@withContext ApiResult.Failure(
                code = 401,
                userMessage = "API Key সেট করা হয়নি। Settings থেকে Gemini API Key যোগ করুন।"
            )
        }

        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/${model.apiModelId}:generateContent"
        var connection: HttpURLConnection? = null

        try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 35_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                // Send API key strictly in the header, never in the URL query string.
                setRequestProperty("x-goog-api-key", trimmedKey)
            }

            val payload = buildRequestPayload(history, systemPrompt)
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val body = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader ->
                    reader.readText()
                }
            }.orEmpty()

            if (responseCode in 200..299) {
                val text = extractTextFromResponse(body)
                if (text.isBlank()) {
                    ApiResult.Failure(
                        code = responseCode,
                        userMessage = "মডেল থেকে খালি উত্তর এসেছে। আবার চেষ্টা করুন।"
                    )
                } else {
                    ApiResult.Success(text)
                }
            } else {
                ApiResult.Failure(
                    code = responseCode,
                    userMessage = mapHttpError(responseCode, body)
                )
            }
        } catch (_: UnknownHostException) {
            ApiResult.Failure(
                code = null,
                userMessage = "ইন্টারনেট সংযোগ পাওয়া যায়নি। অফলাইন মোডে উত্তর দেওয়া হচ্ছে।",
                isOffline = true
            )
        } catch (_: SocketTimeoutException) {
            ApiResult.Failure(
                code = null,
                userMessage = "সার্ভার থেকে উত্তর আসতে বেশি সময় লাগছে। নেটওয়ার্ক চেক করে আবার চেষ্টা করুন।",
                isOffline = true
            )
        } catch (e: Exception) {
            ApiResult.Failure(
                code = null,
                userMessage = "নেটওয়ার্ক ত্রুটি: ${e.localizedMessage ?: "অজানা সমস্যা"}",
                isOffline = true
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun buildRequestPayload(
        history: List<ChatMessage>,
        systemPrompt: String
    ): JSONObject {
        val contents = JSONArray()
        history.takeLast(16).forEach { msg ->
            if (msg.content.isNotBlank() && !msg.isError) {
                val role = if (msg.role == MessageRole.USER) "user" else "model"
                contents.put(
                    JSONObject().apply {
                        put("role", role)
                        put("parts", JSONArray().put(JSONObject().put("text", msg.content)))
                    }
                )
            }
        }

        return JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt))
                )
            )
            put("contents", contents)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.7)
                    put("topP", 0.92)
                    put("maxOutputTokens", 2048)
                }
            )
        }
    }

    private fun extractTextFromResponse(rawJson: String): String {
        val root = JSONObject(rawJson)
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val first = candidates.optJSONObject(0) ?: return ""
        val content = first.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val builder = StringBuilder()
        for (i in 0 until parts.length()) {
            val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
            if (partText.isNotEmpty()) {
                if (builder.isNotEmpty()) builder.append("\n")
                builder.append(partText)
            }
        }
        return builder.toString().trim()
    }

    private fun mapHttpError(code: Int, errorBody: String): String {
        val apiDetail = runCatching {
            JSONObject(errorBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        val detailSuffix = if (apiDetail.isNotBlank()) " ($apiDetail)" else ""

        return when (code) {
            400 -> "HTTP 400: অনুরোধের ফরম্যাট বা মডেল প্যারামিটারে সমস্যা আছে$detailSuffix"
            401 -> "HTTP 401: আপনার API Key সঠিক নয়। Settings থেকে আবার যাচাই করুন।"
            403 -> "HTTP 403: এই API Key দিয়ে এই মডেলে অ্যাক্সেস অনুমোদিত নয়$detailSuffix"
            429 -> "HTTP 429: রেট লিমিট শেষ হয়ে গেছে। কিছুক্ষণ পরে আবার চেষ্টা করুন।"
            in 500..599 -> "HTTP $code: সার্ভার সাময়িকভাবে ব্যস্ত আছে। একটু পরে চেষ্টা করুন।"
            else -> "HTTP $code: অনুরোধ সম্পন্ন হয়নি$detailSuffix"
        }
    }

    companion object {
        private const val DEFAULT_SYSTEM_PROMPT =
            "You are Lumi AI, a warm, concise, and accurate assistant. " +
                "Respond in the user's language (Bengali or English). " +
                "Use clean Markdown formatting when helpful."
    }
}
