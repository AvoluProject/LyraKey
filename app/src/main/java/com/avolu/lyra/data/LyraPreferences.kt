package com.avolu.lyra.data

import android.content.Context

/**
 * SharedPreferences facade used by the settings UI and IME process.
 * LYRA never stores typed text in this file.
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

    fun dispersionEnabled(context: Context) = prefs(context).getBoolean("dispersion_enabled", true)
    fun setDispersionEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("dispersion_enabled", value).apply()

    fun keyHeight(context: Context) = prefs(context).getInt("key_height", 48).coerceIn(40, 58)
    fun setKeyHeight(context: Context, value: Int) =
        prefs(context).edit().putInt("key_height", value.coerceIn(40, 58)).apply()

    fun keyGap(context: Context) = prefs(context).getInt("key_gap", 4).coerceIn(2, 8)
    fun setKeyGap(context: Context, value: Int) =
        prefs(context).edit().putInt("key_gap", value.coerceIn(2, 8)).apply()

    fun keyCorner(context: Context) = prefs(context).getInt("key_corner", 10).coerceIn(4, 18)
    fun setKeyCorner(context: Context, value: Int) =
        prefs(context).edit().putInt("key_corner", value.coerceIn(4, 18)).apply()

    fun keyAnimationEnabled(context: Context) = prefs(context).getBoolean("key_animation", true)
    fun setKeyAnimationEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("key_animation", value).apply()

    fun motionSpeed(context: Context) = prefs(context).getInt("motion_speed", 65).coerceIn(0, 100)
    fun setMotionSpeed(context: Context, value: Int) =
        prefs(context).edit().putInt("motion_speed", value.coerceIn(0, 100)).apply()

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
