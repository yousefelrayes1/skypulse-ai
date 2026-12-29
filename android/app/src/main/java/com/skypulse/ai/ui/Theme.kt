package com.skypulse.ai.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SkyBg = Color(0xFF0B1120)
val SkyCard = Color(0xFF111827)
val SkyContent = Color(0xFF0F172A)
val SkyBorder = Color(0xFF1F2937)
val SkyPrimary = Color(0xFF38BDF8)
val SkyAccent = Color(0xFF8B5CF6)
val SkySuccess = Color(0xFF22C55E)
val SkyWarning = Color(0xFFF59E0B)
val SkyError = Color(0xFFEF4444)
val SkyText = Color(0xFFF1F5F9)
val SkyMuted = Color(0xFF94A3B8)

private val SkyColorScheme = darkColorScheme(
    primary = SkyPrimary,
    onPrimary = Color(0xFF062033),
    secondary = SkyAccent,
    onSecondary = Color.White,
    background = SkyBg,
    onBackground = SkyText,
    surface = SkyCard,
    onSurface = SkyText,
    surfaceVariant = SkyContent,
    onSurfaceVariant = SkyMuted,
    error = SkyError,
    outline = SkyBorder
)

@Composable
fun SkyPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkyColorScheme,
        content = content
    )
}
