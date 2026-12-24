package com.ticwatch.w6launcher.gemini

import android.content.Context
import com.ticwatch.w6launcher.BuildConfig

class GeminiConfigStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, null)
            ?.takeIf { it.isNotBlank() }
            ?: BuildConfig.DEFAULT_GEMINI_API_KEY
        set(value) {
            prefs.edit().putString(KEY_API_KEY, value.trim()).apply()
        }

    var model: String
        get() = prefs.getString(KEY_MODEL, null)
            ?.takeIf { it.isNotBlank() }
            ?: BuildConfig.DEFAULT_GEMINI_MODEL
        set(value) {
            prefs.edit().putString(KEY_MODEL, value.trim()).apply()
        }

    var ttsEnabled: Boolean
        get() = prefs.getBoolean(KEY_TTS_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_TTS_ENABLED, value).apply()
        }

    fun hasApiKey(): Boolean = apiKey.isNotBlank()

    companion object {
        private const val PREFS_NAME = "ticlauncher_w6_gemini"
        private const val KEY_API_KEY = "gemini_api_key"
        private const val KEY_MODEL = "gemini_model"
        private const val KEY_TTS_ENABLED = "gemini_tts_enabled"
    }
}
