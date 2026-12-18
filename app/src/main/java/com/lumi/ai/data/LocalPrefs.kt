package com.lumi.ai.data

import android.content.Context

class LocalPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("lumi_ai_prefs", Context.MODE_PRIVATE)

    fun load(): AppPreferences = AppPreferences(
        palette = LumiPalette.fromId(prefs.getString(KEY_PALETTE, LumiPalette.MATCHA.id)),
        darkMode = prefs.getBoolean(KEY_DARK_MODE, false),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        typingSoundEnabled = prefs.getBoolean(KEY_SOUND, false),
        selectedModel = runCatching {
            LumiModel.valueOf(prefs.getString(KEY_MODEL, LumiModel.FAST.name) ?: LumiModel.FAST.name)
        }.getOrDefault(LumiModel.FAST),
        geminiApiKey = prefs.getString(KEY_API_KEY, "") ?: ""
    )

    fun save(p: AppPreferences) {
        prefs.edit()
            .putString(KEY_PALETTE, p.palette.id)
            .putBoolean(KEY_DARK_MODE, p.darkMode)
            .putBoolean(KEY_HAPTICS, p.hapticsEnabled)
            .putBoolean(KEY_SOUND, p.typingSoundEnabled)
            .putString(KEY_MODEL, p.selectedModel.name)
            .putString(KEY_API_KEY, p.geminiApiKey.trim())
            .apply()
    }

    private companion object {
        const val KEY_PALETTE = "palette_id"
        const val KEY_DARK_MODE = "dark_mode"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_SOUND = "typing_sound_enabled"
        const val KEY_MODEL = "selected_model"
        const val KEY_API_KEY = "gemini_api_key"
    }
}
