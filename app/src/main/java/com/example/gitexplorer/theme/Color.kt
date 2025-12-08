package com.example.gitexplorer.theme

import androidx.compose.ui.graphics.Color

// GitHub-inspired Emerald & Graphite palette
val GhGreen = Color(0xFF1F883D)
val GhGreenDark = Color(0xFF3FB950)
val GhBlue = Color(0xFF0969DA)
val GhBlueDark = Color(0xFF58A6FF)

val LightBg = Color(0xFFF6F8FA)
val LightSurface = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFD8DEE4)
val LightText = Color(0xFF1F2328)
val LightTextMuted = Color(0xFF636C76)

val DarkBg = Color(0xFF0D1117)
val DarkSurface = Color(0xFF161B22)
val DarkBorder = Color(0xFF30363D)
val DarkText = Color(0xFFE6EDF3)
val DarkTextMuted = Color(0xFF8B949E)

fun languageColor(language: String): Color = when (language.lowercase()) {
    "kotlin" -> Color(0xFFA97BFF)
    "java" -> Color(0xFFB07219)
    "python" -> Color(0xFF3572A5)
    "javascript" -> Color(0xFFF1E05A)
    "typescript" -> Color(0xFF3178C6)
    "c++" -> Color(0xFFF34B7D)
    "go" -> Color(0xFF00ADD8)
    "rust" -> Color(0xFFDEA584)
    else -> Color(0xFF8B949E)
}
