package com.habitbox.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF0A0A0E)
val DarkSurface = Color(0xFF14141B)
val DarkSurfaceVariant = Color(0xFF1E1E28)
val AccentPink = Color(0xFFFF2E93)

private val HabitBoxDarkColorScheme = darkColorScheme(
    primary = AccentPink,
    onPrimary = Color.White,
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB8B8C7)
)

@Composable
fun HabitBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HabitBoxDarkColorScheme,
        content = content
    )
}
