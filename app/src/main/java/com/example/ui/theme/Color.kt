package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light palette - crisp editorial gallery
val LightBackground = Color(0xFFFAFAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF2F2F7)
val LightOnSurface = Color(0xFF141218)
val LightOnSurfaceVariant = Color(0xFF6B6A75)
val LightOutline = Color(0xFFE4E4EC)

// Dark palette - deep obsidian studio
val DarkBackground = Color(0xFF0C0B0F)
val DarkSurface = Color(0xFF14131A)
val DarkSurfaceVariant = Color(0xFF211F29)
val DarkOnSurface = Color(0xFFF6F5FA)
val DarkOnSurfaceVariant = Color(0xFFA09EAD)
val DarkOutline = Color(0xFF2B2836)

// Brand accents
val LumenCoral = Color(0xFFFF4D6D)
val LumenMagenta = Color(0xFFD62976)
val LumenViolet = Color(0xFF7B2CBF)
val LumenAmber = Color(0xFFFF9F1C)
val LumenSky = Color(0xFF0095F6)
val VerifiedBlue = Color(0xFF1DA1F2)
val OnlineGreen = Color(0xFF22C55E)

val StoryRingGradient = Brush.linearGradient(
    colors = listOf(
        LumenAmber,
        LumenCoral,
        LumenMagenta,
        LumenViolet
    )
)

val SeenRingBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFB5B4C0),
        Color(0xFFC9C8D3)
    )
)
