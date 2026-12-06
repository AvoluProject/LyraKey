package com.avolu.lyra.data

import android.content.Context

/**
 * Small SharedPreferences facade used by both the Compose settings screen and the IME process.
 * No typed text is stored here.
 */
object LyraPreferences {
    private const val FILE = "lyra_preferences"
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun darkTheme(context: Context) = prefs(context).getBoolean("dark_theme", false)
    fun setDarkTheme(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("dark_theme", value).apply()

    fun blurEnabled(context: Context) = prefs(context).getBoolean("blur_enabled", true)
    fun setBlurEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("blur_enabled", value).apply()

    fun blurRadius(context: Context) = prefs(context).getInt("blur_radius", 28).coerceIn(0, 80)
    fun setBlurRadius(context: Context, value: Int) =
        prefs(context).edit().putInt("blur_radius", value.coerceIn(0, 80)).apply()

    fun suggestionsEnabled(context: Context) = prefs(context).getBoolean("suggestions_enabled", true)
    fun setSuggestionsEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("suggestions_enabled", value).apply()

    fun autocorrectEnabled(context: Context) = prefs(context).getBoolean("autocorrect_enabled", true)
    fun setAutocorrectEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("autocorrect_enabled", value).apply()

    fun numberRowEnabled(context: Context) = prefs(context).getBoolean("number_row", false)
    fun setNumberRowEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("number_row", value).apply()

    fun hapticsEnabled(context: Context) = prefs(context).getBoolean("haptics", true)
    fun setHapticsEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("haptics", value).apply()

    fun soundEnabled(context: Context) = prefs(context).getBoolean("sound", false)
    fun setSoundEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("sound", value).apply()

    fun language(context: Context) = prefs(context).getString("language", "id") ?: "id"
    fun setLanguage(context: Context, value: String) =
        prefs(context).edit().putString("language", value).apply()
}
