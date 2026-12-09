package com.aim.games.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Brand {
    val Bg = Color(0xFF0F172A)
    val Surface = Color(0xFF1E293B)
    val SurfaceHigh = Color(0xFF273449)
    val Gold = Color(0xFFD4AF37)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFF94A3B8)
    val Danger = Color(0xFF7F1D1D)
}

private val AimsColors = darkColorScheme(
    primary = Brand.Gold,
    onPrimary = Brand.Bg,
    secondary = Brand.Gold,
    background = Brand.Bg,
    onBackground = Brand.TextPrimary,
    surface = Brand.Surface,
    onSurface = Brand.TextPrimary,
    surfaceVariant = Brand.SurfaceHigh,
    onSurfaceVariant = Brand.TextMuted,
    outline = Brand.TextMuted
)

@Composable
fun AimsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AimsColors, content = content)
}
