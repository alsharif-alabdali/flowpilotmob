package com.flowpilot.flowpilotmobile.api

import com.flowpilot.flowpilotmobile.BuildConfig
import com.flowpilot.flowpilotmobile.models.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object OpenAiClient {

    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun chat(messages: List<ChatMessage>): String {
        return withContext(Dispatchers.IO) {
            try {
                val msgsArray = JSONArray()
                msgsArray.put(JSONObject().apply {
                    put("role", "system")
                    put("content", "You are FlowPilot AI, a smart assistant specializing in data analysis, workflow automation, and financial insights. Be concise and helpful.")
                })
                messages.forEach { msg ->
                    msgsArray.put(JSONObject().apply {
                        put("role", if (msg.isUser) "user" else "assistant")
                        put("content", msg.content)
                    })
                }

                val bodyJson = JSONObject().apply {
                    put("model", "gpt-4o-mini")
                    put("messages", msgsArray)
                    put("max_tokens", 1000)
                }.toString().toRequestBody("application/json".toMediaType())

                val req = Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
                    .post(bodyJson)
                    .build()

                val resp = http.newCall(req).execute()
                val respBody = resp.body?.string() ?: return@withContext "No response received."

                if (!resp.isSuccessful) {
                    val err = JSONObject(respBody).optJSONObject("error")?.optString("message")
                    return@withContext "API Error: ${err ?: resp.message}"
                }

                JSONObject(respBody)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            } catch (e: Exception) {
                "Error: ${e.localizedMessage}"
            }
        }
    }

    suspend fun analyze(fileName: String, content: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val truncated = content.take(4000)
                val prompt = "Analyze this file named \"$fileName\" and provide:\n1. A brief summary\n2. Key insights or patterns\n3. Actionable recommendations\n\nFile content:\n\n$truncated"

                val msgsArray = JSONArray()
                msgsArray.put(JSONObject().apply {
                    put("role", "system")
                    put("content", "You are FlowPilot AI, an expert data analyst. Provide structured, actionable insights.")
                })
                msgsArray.put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })

                val bodyJson = JSONObject().apply {
                    put("model", "gpt-4o-mini")
                    put("messages", msgsArray)
                    put("max_tokens", 1500)
                }.toString().toRequestBody("application/json".toMediaType())

                val req = Request.Builder()
                    .url("https://api.openai.com/v1/chat/completions")
                    .addHeader("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
                    .post(bodyJson)
                    .build()

                val resp = http.newCall(req).execute()
                val respBody = resp.body?.string() ?: return@withContext "No response received."

                if (!resp.isSuccessful) {
                    val err = JSONObject(respBody).optJSONObject("error")?.optString("message")
                    return@withContext "API Error: ${err ?: resp.message}"
                }

                JSONObject(respBody)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            } catch (e: Exception) {
                "Error: ${e.localizedMessage}"
            }
        }
    }
}
