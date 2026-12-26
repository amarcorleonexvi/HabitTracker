package com.habitbox.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val LightBackground = Color(0xFFF6F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFE3E6F0)
val SlateText = Color(0xFF2D3142)
val MutedText = Color(0xFF7B809A)

val PastelBlue = Color(0xFF72B5D8)
val PastelGreen = Color(0xFF7BC89C)
val PastelPink = Color(0xFFE88D9E)
val PastelAmber = Color(0xFFF3B755)
val PastelLavender = Color(0xFF9F96E8)

private val SimpleTrackerColorScheme = lightColorScheme(
    primary = PastelBlue,
    onPrimary = Color.White,
    background = LightBackground,
    onBackground = SlateText,
    surface = LightSurface,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFEDF0F7),
    onSurfaceVariant = MutedText
)

@Composable
fun HabitBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SimpleTrackerColorScheme,
        content = content
    )
}
