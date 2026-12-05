package com.manoffajr.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkNavy = Color(0xFF0A1128)
val NavySurface = Color(0xFF121E3D)
val NavyCard = Color(0xFF18284E)
val EmeraldGreen = Color(0xFF059669)
val EmeraldLight = Color(0xFF10B981)
val GoldAccent = Color(0xFFD4AF37)
val GoldSoft = Color(0xFFF3D27A)
val PureWhite = Color(0xFFFFFFFF)
val SoftWhite = Color(0xFFE2E8F0)
val MutedSlate = Color(0xFF94A3B8)

private val LuxuryIslamicColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = DarkNavy,
    secondary = EmeraldGreen,
    onSecondary = PureWhite,
    tertiary = EmeraldLight,
    background = DarkNavy,
    onBackground = PureWhite,
    surface = NavySurface,
    onSurface = PureWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SoftWhite
)

@Composable
fun ManOfFajrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxuryIslamicColorScheme,
        content = content
    )
}
