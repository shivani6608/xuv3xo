package com.sravan.xuv3xo.core.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB3AE),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF92000D),
    onPrimaryContainer = Color(0xFFFFDAD6),
    background = Color(0xFF171315),
    surface = Color(0xFF171315),
    surfaceVariant = Color(0xFF514341),
    onSurface = Color(0xFFEDE0DF),
    onSurfaceVariant = Color(0xFFD8C2C0),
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
