package com.sravan.xuv3xo.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF6671),
    onPrimary = Color(0xFF3D0005),
    primaryContainer = Color(0xFFB51F29),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFF6671),
    onSecondary = Color(0xFF3D0005),
    secondaryContainer = Color(0xFF4A1A1D),
    onSecondaryContainer = Color(0xFFFFDAD8),
    background = Color(0xFF101010),
    onBackground = Color(0xFFE5E1E1),
    surface = Color(0xFF101010),
    onSurface = Color(0xFFE5E1E1),
    surfaceVariant = Color(0xFF333030),
    onSurfaceVariant = Color(0xFFC8C5C5),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF2E2E2E),
    outline = Color(0xFF9A9292),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB51F29),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F7),
    surface = Color(0xFFFFF8F7),
)

@Composable
fun XuvTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
