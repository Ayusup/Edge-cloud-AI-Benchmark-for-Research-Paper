package com.thesis.edgecloud.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Palette ─────────────────────────────────────────────────────────────────
// Technical / research dashboard aesthetic:
// Deep navy background, cyan accents, amber for warnings/cloud, green for edge

val NavyDeep     = Color(0xFF0B0F1A)
val NavySurface  = Color(0xFF141928)
val NavyCard     = Color(0xFF1C2436)
val NavyBorder   = Color(0xFF2A3248)

val CyanAccent   = Color(0xFF00E5FF)
val CyanDim      = Color(0xFF00B8D4)
val GreenEdge    = Color(0xFF00E676)   // Edge inference accent
val AmberCloud   = Color(0xFFFFB300)   // Cloud inference accent
val RedError     = Color(0xFFFF5252)

val TextPrimary  = Color(0xFFECF0F8)
val TextSecond   = Color(0xFF8D96A8)
val TextHint     = Color(0xFF4A5568)

private val DarkColors = darkColorScheme(
    primary         = CyanAccent,
    onPrimary       = NavyDeep,
    primaryContainer = NavyCard,
    onPrimaryContainer = TextPrimary,
    secondary       = GreenEdge,
    onSecondary     = NavyDeep,
    tertiary        = AmberCloud,
    onTertiary      = NavyDeep,
    background      = NavyDeep,
    onBackground    = TextPrimary,
    surface         = NavySurface,
    onSurface       = TextPrimary,
    surfaceVariant  = NavyCard,
    onSurfaceVariant = TextSecond,
    error           = RedError,
    outline         = NavyBorder
)

@Composable
fun BenchmarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography(),
        content = content
    )
}
