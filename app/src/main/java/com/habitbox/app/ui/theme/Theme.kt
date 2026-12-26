package com.habitbox.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Calm, accessible pastel & slate palette (WCAG AA contrast compliant for text)
val LightBackground = Color(0xFFF5F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSubtle = Color(0xFFF8FAFD)
val LightBorder = Color(0xFFDDE3EF)

val SlateText = Color(0xFF1F2433)
val MutedText = Color(0xFF565E76) // Improved contrast over #7B809A

val PastelBlue = Color(0xFF3E8EBA)
val PastelBlueSoft = Color(0xFFEAF4FA)
val PastelGreen = Color(0xFF3D9A6B)
val PastelGreenSoft = Color(0xFFE9F6EF)
val PastelPink = Color(0xFFC96579)
val PastelAmber = Color(0xFFC98622)
val PastelLavender = Color(0xFF6B62C7)
val PastelLavenderSoft = Color(0xFFF0EFFB)

val DestructiveRed = Color(0xFFC63B3B)
val DestructiveRedSoft = Color(0xFFFDECEC)

private val SimpleTrackerColorScheme = lightColorScheme(
    primary = PastelBlue,
    onPrimary = Color.White,
    background = LightBackground,
    onBackground = SlateText,
    surface = LightSurface,
    onSurface = SlateText,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = MutedText
)

@Composable
fun HabitBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SimpleTrackerColorScheme,
        content = content
    )
}
