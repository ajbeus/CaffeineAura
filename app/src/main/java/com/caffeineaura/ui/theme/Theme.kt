package com.caffeineaura.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Aura {
    val Bg = Color(0xFF07040F)
    val Surface = Color(0xFF130C24)
    val Surface2 = Color(0xFF1D1336)
    val Violet = Color(0xFFA66BFF)
    val Magenta = Color(0xFFFF4FD8)
    val Cyan = Color(0xFF3EE6FF)
    val Text = Color(0xFFF1EBFF)
    val Muted = Color(0xFFA79BC7)
    val Outline = Color(0xFF3B2D5E)
    val Danger = Color(0xFFFF4D6D)
    val Warm = Color(0xFFFFB86B)

    val gradient = Brush.linearGradient(listOf(Violet, Magenta, Cyan))
}

private val scheme = darkColorScheme(
    primary = Aura.Violet,
    onPrimary = Color(0xFF14002E),
    primaryContainer = Color(0xFF3A1D6E),
    onPrimaryContainer = Aura.Text,
    secondary = Aura.Magenta,
    onSecondary = Color(0xFF2A0020),
    secondaryContainer = Color(0xFF3A1D6E),
    onSecondaryContainer = Aura.Text,
    tertiary = Aura.Cyan,
    background = Aura.Bg,
    onBackground = Aura.Text,
    surface = Aura.Surface,
    onSurface = Aura.Text,
    surfaceVariant = Aura.Surface2,
    onSurfaceVariant = Aura.Muted,
    surfaceContainerLowest = Aura.Bg,
    surfaceContainerLow = Aura.Surface,
    surfaceContainer = Aura.Surface2,
    surfaceContainerHigh = Aura.Surface2,
    surfaceContainerHighest = Aura.Surface2,
    outline = Aura.Outline,
    outlineVariant = Aura.Outline,
    error = Aura.Danger,
)

@Composable
fun AuraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
