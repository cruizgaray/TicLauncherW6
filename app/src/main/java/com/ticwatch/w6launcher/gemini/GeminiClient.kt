package com.ticwatch.w6launcher.gemini

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

data class ChatMessage(
    val role: String, // "user" or "model"
    val text: String,
)

class GeminiClient(private val configStore: GeminiConfigStore) {

    suspend fun ask(
        prompt: String,
        history: List<ChatMessage> = emptyList(),
    ): GeminiResult = withContext(Dispatchers.IO) {
        val apiKey = configStore.apiKey.trim()
        if (apiKey.isBlank()) {
            return@withContext GeminiResult.Error(
                "Falta la API Key de Gemini. Configúrala en Ajustes o en local.properties."
            )
        }

        val model = configStore.model.trim().ifBlank { "gemini-3.5-flash-lite" }
        val firstTry = executeRequest(apiKey, model, prompt, history, enableSearch = true)
        if (firstTry is GeminiResult.Success) {
            return@withContext firstTry
        }
        Log.w("GeminiClient", "google_search failed: ${(firstTry as GeminiResult.Error).message}")
        // Fallback automático si el modelo/cuenta no permite google_search
        executeRequest(apiKey, model, prompt, history, enableSearch = false)
    }

    private fun executeRequest(
        apiKey: String,
        model: String,
        prompt: String,
        history: List<ChatMessage>,
        enableSearch: Boolean,
    ): GeminiResult {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
        var conn: HttpURLConnection? = null
        try {
            val url = URL(endpoint)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            val contents = JSONArray()
            history.takeLast(6).forEach { msg ->
                contents.put(
                    JSONObject().apply {
                        put("role", msg.role)
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", msg.text))
                        )
                    }
                )
            }
            contents.put(
                JSONObject().apply {
                    put("role", "user")
                    put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                }
            )

            val languageName = Locale.getDefault().getDisplayLanguage(Locale.ENGLISH).ifBlank { "English" }
            val searchInstruction = if (enableSearch) {
                "You have live Google Search enabled. Always search for current weather, news or real-time facts and report the exact current value."
            } else {
                "Live web search is NOT available right now. Do NOT guess current temperatures, news or live values; briefly say real-time web data is unavailable."
            }
            val payload = JSONObject().apply {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are Gemini on a Wear OS smartwatch. $searchInstruction " +
                                    "ALWAYS reply in $languageName, briefly, clearly and directly " +
                                    "(maximum 2-3 short sentences, no markdown or long lists)."
                            )
                        )
                    )
                )
                put("contents", contents)
                if (enableSearch) {
                    put(
                        "tools",
                        JSONArray().put(
                            JSONObject().put("google_search", JSONObject())
                        )
                    )
                }
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.5)
                        put("maxOutputTokens", 220)
                    }
                )
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val rawBody = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                val apiMsg = runCatching {
                    JSONObject(rawBody).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty()
                return GeminiResult.Error(
                    if (apiMsg.isNotBlank()) "Error $code: $apiMsg" else "Error HTTP $code"
                )
            }

            val json = JSONObject(rawBody)
            val text = json.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.let { parts ->
                    buildString {
                        for (i in 0 until parts.length()) {
                            val chunk = parts.optJSONObject(i)?.optString("text").orEmpty()
                            if (chunk.isNotBlank()) {
                                if (isNotEmpty()) append(' ')
                                append(chunk.trim())
                            }
                        }
                    }
                }
                ?.trim()
                .orEmpty()

            return if (text.isBlank()) {
                GeminiResult.Error("Gemini no devolvió texto.")
            } else {
                GeminiResult.Success(text)
            }
        } catch (e: Exception) {
            return GeminiResult.Error("Sin conexión o error de red: ${e.localizedMessage ?: "desconocido"}")
        } finally {
            conn?.disconnect()
        }
    }
}
