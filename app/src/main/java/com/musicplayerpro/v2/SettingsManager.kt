package com.musicplayerpro.v2

import android.content.Context
import androidx.compose.ui.graphics.Color

data class PlayerTheme(
    val name: String,
    val color: Color
)

object SettingsManager {

    val themes = listOf(
        PlayerTheme("Neon Red", Color(0xFFFF2020)),
        PlayerTheme("Neon Green", Color(0xFF00E676)),
        PlayerTheme("Neon Blue", Color(0xFF2979FF)),
        PlayerTheme("Neon Purple", Color(0xFFB388FF)),
        PlayerTheme("Neon Pink", Color(0xFFFF4081)),
        PlayerTheme("Neon Orange", Color(0xFFFF9100)),
        PlayerTheme("Neon Yellow", Color(0xFFFFFF00)),
        PlayerTheme("Neon Cyan", Color(0xFF00E5FF)),
        PlayerTheme("Ruby", Color(0xFFE0115F)),
        PlayerTheme("Arctic Ice", Color(0xFF80D8FF))
    )

    private const val PREFS = "player_settings"
    private const val THEME = "theme_index"
    private const val DARK_MODE = "dark_mode"
    private const val LANGUAGE = "language"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getThemeIndex(context: Context): Int {
        return prefs(context).getInt(THEME, 0)
            .coerceIn(themes.indices)
    }

    fun setThemeIndex(context: Context, index: Int) {
        prefs(context).edit()
            .putInt(THEME, index.coerceIn(themes.indices))
            .apply()
    }

    fun getTheme(context: Context): PlayerTheme {
        return themes[getThemeIndex(context)]
    }

    fun isDarkMode(context: Context): Boolean {
        return prefs(context).getBoolean(DARK_MODE, true)
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        prefs(context).edit()
            .putBoolean(DARK_MODE, enabled)
            .apply()
    }

    fun getLanguage(context: Context): String {
        return prefs(context).getString(LANGUAGE, "hr") ?: "hr"
    }

    fun setLanguage(context: Context, language: String) {
        val validLanguage = when (language.lowercase()) {
            "hr", "de", "en" -> language.lowercase()
            else -> "hr"
        }

        prefs(context).edit()
            .putString(LANGUAGE, validLanguage)
            .apply()
    }
}
