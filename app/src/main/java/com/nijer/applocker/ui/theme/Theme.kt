package com.nijer.applocker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF00695C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    secondary = Color(0xFF00796B),
    background = Color(0xFFF7F9F7),
    surface = Color.White,
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF80CBC4),
    onPrimary = Color(0xFF003730),
    primaryContainer = Color(0xFF004D40),
    secondary = Color(0xFF80CBC4),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFFFB4AB)
)

@Composable
fun AppLockerTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    // v1: হালকা থিমই মূল থিম। darkTheme=true দিলে গাঢ় থিম ব্যবহার হবে।
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
