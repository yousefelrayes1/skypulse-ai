package com.skypulse.ai.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class PcBridgeClient(context: Context) {

    private val prefs = context.getSharedPreferences("skypulse_bridge", Context.MODE_PRIVATE)
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    fun getBaseUrl(): String = prefs.getString("bridge_url", "http://127.0.0.1:8765") ?: "http://127.0.0.1:8765"
    fun setBaseUrl(url: String) = prefs.edit().putString("bridge_url", url.trim().trimEnd('/')).apply()

    fun getToken(): String = prefs.getString("bridge_token", "") ?: ""
    fun setToken(token: String) = prefs.edit().putString("bridge_token", token.trim()).apply()

    suspend fun checkHealth(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url("${getBaseUrl()}/health").get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Bridge HTTP ${resp.code}")
                val json = JSONObject(resp.body?.string().orEmpty())
                "متصل (${json.optString("os")} • v${json.optString("version")})"
            }
        }
    }

    suspend fun listFiles(subpath: String = ""): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("${getBaseUrl()}/files?subpath=$subpath")
                .addHeader("Authorization", "Bearer ${getToken()}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Bridge /files HTTP ${resp.code}")
                val arr = JSONObject(resp.body?.string().orEmpty()).getJSONArray("items")
                buildList {
                    for (i in 0 until arr.length()) {
                        add(arr.getJSONObject(i).optString("name"))
                    }
                }
            }
        }
    }

    suspend fun pushClipboard(text: String): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val body = JSONObject().put("text", text).put("source", "android").toString()
            val req = Request.Builder()
                .url("${getBaseUrl()}/clipboard")
                .addHeader("Authorization", "Bearer ${getToken()}")
                .post(body.toRequestBody(jsonType))
                .build()
            client.newCall(req).execute().use { resp -> resp.isSuccessful }
        }
    }
}
