package com.musicplayerpro.v2

import android.content.Context
import androidx.compose.ui.graphics.Color

data class PlayerTheme(
    val name: String,
    val primary: Color,
    val secondary: Color
)

object PlayerThemes {

    val themes = listOf(
        PlayerTheme("Neon Red", Color(0xFFFF1744), Color(0xFFFF5252)),
        PlayerTheme("Neon Green", Color(0xFF00FF45), Color(0xFF8DFF00)),
        PlayerTheme("Laser Blue", Color(0xFF00C8FF), Color(0xFF4D7DFF)),
        PlayerTheme("Cyber Purple", Color(0xFFA100FF), Color(0xFFED45FF)),
        PlayerTheme("Electric Pink", Color(0xFFFF007F), Color(0xFFFF4FD8)),
        PlayerTheme("Turbo Orange", Color(0xFFFF4B00), Color(0xFFFFB000)),
        PlayerTheme("Acid Yellow", Color(0xFFD8FF00), Color(0xFFA0FF00)),
        PlayerTheme("Neon Cyan", Color(0xFF00FFE1), Color(0xFF00AAFF)),
        PlayerTheme("Ruby Neon", Color(0xFFFF003C), Color(0xFFFF477E)),
        PlayerTheme("Arctic Ice", Color(0xFF55EAFF), Color(0xFFB5FFFF))
    )
}

class SettingsManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "music_player_settings",
        Context.MODE_PRIVATE
    )

    fun getThemeIndex(): Int =
        preferences.getInt("theme_index", 0)

    fun setThemeIndex(index: Int) {
        if (index in PlayerThemes.themes.indices) {
            preferences.edit()
                .putInt("theme_index", index)
                .apply()
        }
    }

    fun isDarkMode(): Boolean =
        preferences.getBoolean("dark_mode", true)

    fun setDarkMode(enabled: Boolean) {
        preferences.edit()
            .putBoolean("dark_mode", enabled)
            .apply()
    }

    fun getLanguage(): String =
        preferences.getString("language", "hr") ?: "hr"

    fun setLanguage(language: String) {
        if (language in listOf("hr", "de", "en")) {
            preferences.edit()
                .putString("language", language)
                .apply()
        }
    }
}
