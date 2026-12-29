package com.skypulse.ai.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiRouter(context: Context) {

    private val prefs = context.getSharedPreferences("skypulse_ai_router", Context.MODE_PRIVATE)
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    fun getSelectedProvider(): ProviderId {
        val raw = prefs.getString("provider", ProviderId.GEMINI.name) ?: ProviderId.GEMINI.name
        return runCatching { ProviderId.valueOf(raw) }.getOrDefault(ProviderId.GEMINI)
    }

    fun setSelectedProvider(id: ProviderId) {
        prefs.edit().putString("provider", id.name).apply()
    }

    fun getApiKey(id: ProviderId): String = prefs.getString("key_${id.name}", "") ?: ""

    fun setApiKey(id: ProviderId, key: String) {
        prefs.edit().putString("key_${id.name}", key.trim()).apply()
    }

    fun getOllamaUrl(): String = prefs.getString("ollama_url", "http://127.0.0.1:11434") ?: "http://127.0.0.1:11434"

    fun setOllamaUrl(url: String) {
        prefs.edit().putString("ollama_url", url.trim().trimEnd('/')).apply()
    }

    suspend fun planCommand(command: String, persona: Persona, screenXmlSummary: String = ""): Result<String> =
        withContext(Dispatchers.IO) {
            val providerId = getSelectedProvider()
            val config = SkyPulseData.AI_PROVIDERS.first { it.id == providerId }
            val apiKey = getApiKey(providerId)

            if (config.requiresApiKey && apiKey.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("لا يوجد مفتاح API مضبوط لـ ${config.name} — يعمل حالياً بالوضع المحلي.")
                )
            }

            val sysPrompt = buildString {
                append("You are SkyPulse AI (نبض), a helpful Android automation assistant. ")
                append(persona.systemPromptHint)
                append(" Reply in 2 short lines max describing the next safe step.")
                if (screenXmlSummary.isNotBlank()) {
                    append("\nScreen nodes: ").append(screenXmlSummary.take(800))
                }
            }

            runCatching {
                when (providerId) {
                    ProviderId.GEMINI -> callGemini(config.defaultModel, apiKey, sysPrompt, command)
                    ProviderId.OLLAMA -> callOllama(config.defaultModel, sysPrompt, command)
                    ProviderId.CLAUDE -> callClaude(config.defaultModel, apiKey, sysPrompt, command)
                    ProviderId.OPENROUTER, ProviderId.GROQ, ProviderId.OPENAI ->
                        callOpenAiCompatible(config.baseUrl, config.defaultModel, apiKey, sysPrompt, command)
                }
            }
        }

    private fun callGemini(model: String, apiKey: String, sys: String, user: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val body = JSONObject()
            .put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", sys))))
            .put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", user)))))
            .toString()
        val req = Request.Builder().url(url).post(body.toRequestBody(jsonType)).build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Gemini HTTP ${resp.code}")
            val json = JSONObject(raw)
            return json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
        }
    }

    private fun callOllama(model: String, sys: String, user: String): String {
        val url = "${getOllamaUrl()}/api/chat"
        val body = JSONObject()
            .put("model", model)
            .put("stream", false)
            .put(
                "messages",
                JSONArray()
                    .put(JSONObject().put("role", "system").put("content", sys))
                    .put(JSONObject().put("role", "user").put("content", user))
            )
            .toString()
        val req = Request.Builder().url(url).post(body.toRequestBody(jsonType)).build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Ollama HTTP ${resp.code}")
            return JSONObject(raw).getJSONObject("message").getString("content").trim()
        }
    }

    private fun callOpenAiCompatible(baseUrl: String, model: String, apiKey: String, sys: String, user: String): String {
        val url = "${baseUrl.trimEnd('/')}/chat/completions"
        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 180)
            .put(
                "messages",
                JSONArray()
                    .put(JSONObject().put("role", "system").put("content", sys))
                    .put(JSONObject().put("role", "user").put("content", user))
            )
            .toString()
        val req = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body.toRequestBody(jsonType))
            .build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("AI HTTP ${resp.code}")
            return JSONObject(raw)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        }
    }

    private fun callClaude(model: String, apiKey: String, sys: String, user: String): String {
        val url = "https://api.anthropic.com/v1/messages"
        val body = JSONObject()
            .put("model", model)
            .put("max_tokens", 180)
            .put("system", sys)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", user)))
            .toString()
        val req = Request.Builder()
            .url(url)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .post(body.toRequestBody(jsonType))
            .build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Claude HTTP ${resp.code}")
            return JSONObject(raw)
                .getJSONArray("content")
                .getJSONObject(0)
                .getString("text")
                .trim()
        }
    }
}
