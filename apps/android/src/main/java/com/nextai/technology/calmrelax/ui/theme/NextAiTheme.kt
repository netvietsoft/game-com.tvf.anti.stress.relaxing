package com.nextai.technology.calmrelax.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NextAiBgDeepZen = Color(0xFF0F142C)
val NextAiBgSurfaceCard = Color(0xFF1A2142)
val NextAiBgSurfaceElevated = Color(0xFF242D57)
val NextAiPrimaryIndigo = Color(0xFF6952F5)
val NextAiSecondaryTeal = Color(0xFF00D2B8)
val NextAiAccentAmber = Color(0xFFFFCC00)
val NextAiSuccessEmerald = Color(0xFF24CA62)
val NextAiDangerCoral = Color(0xFFFF4D6D)
val NextAiTextPrimary = Color(0xFFF8FAFC)
val NextAiTextSecondary = Color(0xFF94A3B8)

val PopItRainbowColors = listOf(
    Color(0xFFFF5E97),
    Color(0xFFFF9F43),
    Color(0xFFFECA57),
    Color(0xFF1DD1A1),
    Color(0xFF48DBFB),
    Color(0xFF9B59B6)
)

private val NextAiColorScheme = darkColorScheme(
    primary = NextAiPrimaryIndigo,
    secondary = NextAiSecondaryTeal,
    tertiary = NextAiAccentAmber,
    background = NextAiBgDeepZen,
    surface = NextAiBgSurfaceCard,
    onPrimary = Color.White,
    onSecondary = NextAiBgDeepZen,
    onBackground = NextAiTextPrimary,
    onSurface = NextAiTextPrimary
)

@Composable
fun NextAiCalmRelaxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NextAiColorScheme,
        content = content
    )
}
