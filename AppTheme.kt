package com.musicplayerpro.v2

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AppTheme(
    darkMode: Boolean = true,
    accentColor: Color = Color(0xFFFF2020),
    content: @Composable () -> Unit
) {
    val darkScheme = darkColorScheme(
        primary = accentColor,
        secondary = accentColor,
        background = Color(0xFF080808),
        surface = Color(0xFF181818),
        onPrimary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )

    val lightScheme = lightColorScheme(
        primary = accentColor,
        secondary = accentColor,
        background = Color.White,
        surface = Color(0xFFF2F2F2),
        onPrimary = Color.White,
        onBackground = Color.Black,
        onSurface = Color.Black
    )

    MaterialTheme(
        colorScheme = if (darkMode) darkScheme else lightScheme,
        content = content
    )
}
