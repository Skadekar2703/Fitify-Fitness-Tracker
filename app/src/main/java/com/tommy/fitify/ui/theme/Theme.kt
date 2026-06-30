package com.tommy.fitify.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CoralPrimary = Color(0xFFFF6B00)
val CoralDark = Color(0xFFCC5200)
val CoralLight = Color(0xFFFF8933)
val DarkBackground = Color(0xFF0F0F0F)
val DarkSurface = Color(0xFF1A1A1A)
val DarkSurfaceVariant = Color(0xFF262626)
val OnDarkPrimary = Color.White
val OnDarkBackground = Color(0xFFF0F0F0)
val OnDarkSurface = Color(0xFFE5E5E5)
val GoldGlow = Color(0xFFFFD700)
val SilverGlow = Color(0xFFC0C0C0)
val BronzeGlow = Color(0xFFCD7F32)

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimary,
    secondary = CoralLight,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = OnDarkPrimary,
    onBackground = OnDarkBackground,
    onSurface = OnDarkSurface
)

@Composable
fun FitifyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
