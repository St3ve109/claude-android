package com.claude.android.data.api

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

data class ApiMessage(val role: String, val content: String)

private data class MessagesRequest(
    val model: String,
    val messages: List<ApiMessage>,
    @SerializedName("max_tokens") val maxTokens: Int = 8096,
    val stream: Boolean = true,
    val system: String? = null,
)

private data class SseDelta(val type: String, val text: String?)
private data class SseEvent(val type: String, val delta: SseDelta?)

object AnthropicClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()
    private const val API_URL = "https://api.anthropic.com/v1/messages"
    private const val API_VERSION = "2023-06-01"

    fun stream(
        apiKey: String,
        messages: List<ApiMessage>,
        model: String = "claude-opus-4-7",
        systemPrompt: String? = null,
    ): Flow<String> = callbackFlow {
        val body = gson.toJson(MessagesRequest(model, messages, system = systemPrompt))
        val request = Request.Builder()
            .url(API_URL)
            .post(body.toRequestBody("application/json".toMediaType()))
            .header("x-api-key", apiKey)
            .header("anthropic-version", API_VERSION)
            .build()

        val call = http.newCall(request)
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    val errBody = runCatching { response.body?.string() }.getOrNull() ?: ""
                    close(Exception(friendlyError(response.code, errBody)))
                    return
                }
                try {
                    response.body?.source()?.use { src ->
                        while (!src.exhausted()) {
                            val line = src.readUtf8Line() ?: break
                            if (!line.startsWith("data: ")) continue
                            val data = line.removePrefix("data: ").trim()
                            if (data == "[DONE]") break
                            runCatching {
                                val evt = gson.fromJson(data, SseEvent::class.java)
                                evt?.delta?.text?.takeIf { it.isNotEmpty() }?.let { trySend(it) }
                            }
                        }
                    }
                    close()
                } catch (e: Exception) {
                    close(e)
                }
            }
        })

        awaitClose { call.cancel() }
    }

    private fun friendlyError(code: Int, body: String) = when (code) {
        401 -> "Invalid API key. Go to Settings and re-enter your key."
        429 -> "Rate limit reached. Please wait a moment and try again."
        529, 500 -> "Claude is temporarily overloaded. Please try again."
        else -> "API error $code. Please try again."
    }
}
