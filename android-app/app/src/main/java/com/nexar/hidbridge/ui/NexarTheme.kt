package com.nexar.hidbridge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexarColors = darkColorScheme(
    primary = Color(0xFF58D6BE),
    onPrimary = Color(0xFF00201B),
    secondary = Color(0xFF90CFC1),
    tertiary = Color(0xFFF4C77E),
    background = Color(0xFF080B10),
    surface = Color(0xFF111720),
    surfaceVariant = Color(0xFF1A232E),
    onBackground = Color(0xFFE7EEF2),
    onSurface = Color(0xFFE7EEF2),
    onSurfaceVariant = Color(0xFFABB9C2),
)

@Composable
fun NexarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NexarColors, content = content)
}