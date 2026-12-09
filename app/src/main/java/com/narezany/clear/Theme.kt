package com.narezany.clear

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private fun hsl(h: Int, s: Int, l: Int): Color {
    val hue = ((h % 360) + 360) % 360
    return Color.hsl(hue.toFloat(), s / 100f, l / 100f)
}

fun clearScheme(hue: Int, dark: Boolean): ColorScheme =
    if (dark) darkColorScheme(
        primary = hsl(hue, 58, 78),
        onPrimary = hsl(hue, 62, 16),
        primaryContainer = hsl(hue, 40, 30),
        onPrimaryContainer = hsl(hue, 65, 90),
        secondary = hsl(hue + 28, 24, 76),
        onSecondary = hsl(hue, 30, 16),
        secondaryContainer = hsl(hue + 28, 20, 30),
        onSecondaryContainer = hsl(hue + 28, 55, 88),
        tertiary = hsl(hue + 60, 48, 74),
        onTertiary = hsl(hue, 50, 14),
        tertiaryContainer = hsl(hue + 60, 30, 28),
        onTertiaryContainer = hsl(hue + 60, 55, 88),
        background = hsl(hue, 20, 7),
        onBackground = hsl(hue, 14, 92),
        surface = hsl(hue, 20, 7),
        onSurface = hsl(hue, 14, 92),
        surfaceVariant = hsl(hue, 17, 14),
        onSurfaceVariant = hsl(hue, 10, 72),
        surfaceContainerLowest = hsl(hue, 18, 9),
        surfaceContainerLow = hsl(hue, 17, 10),
        surfaceContainer = hsl(hue, 17, 12),
        surfaceContainerHigh = hsl(hue, 16, 16),
        surfaceContainerHighest = hsl(hue, 14, 21),
        outline = hsl(hue, 8, 54),
        outlineVariant = hsl(hue, 12, 28)
    ) else lightColorScheme(
        primary = hsl(hue, 42, 38),
        onPrimary = Color.White,
        primaryContainer = hsl(hue, 62, 88),
        onPrimaryContainer = hsl(hue, 55, 18),
        secondary = hsl(hue + 28, 22, 44),
        onSecondary = Color.White,
        secondaryContainer = hsl(hue + 28, 40, 90),
        onSecondaryContainer = hsl(hue + 28, 50, 20),
        tertiary = hsl(hue + 60, 36, 46),
        onTertiary = Color.White,
        tertiaryContainer = hsl(hue + 60, 50, 90),
        onTertiaryContainer = hsl(hue + 60, 50, 20),
        background = hsl(hue, 30, 98),
        onBackground = hsl(hue, 18, 11),
        surface = hsl(hue, 30, 98),
        onSurface = hsl(hue, 18, 11),
        surfaceVariant = hsl(hue, 26, 92),
        onSurfaceVariant = hsl(hue, 10, 34),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = hsl(hue, 30, 97),
        surfaceContainer = hsl(hue, 28, 95),
        surfaceContainerHigh = hsl(hue, 26, 91),
        surfaceContainerHighest = hsl(hue, 22, 86),
        outline = hsl(hue, 10, 52),
        outlineVariant = hsl(hue, 14, 80)
    )

@Composable
fun ClearTheme(hue: Int, dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = clearScheme(hue, dark), content = content)
}
