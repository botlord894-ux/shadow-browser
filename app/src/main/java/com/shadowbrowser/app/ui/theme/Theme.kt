package com.shadowbrowser.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ShadowBlack = Color(0xFF000000)
val ShadowSurface = Color(0xFF121212)
val ShadowCard = Color(0xFF1C1C1E)
val ShadowMuted = Color(0xFF9A9AA0)

private val Scheme = darkColorScheme(
    primary = Color.White, onPrimary = Color.Black,
    background = ShadowBlack, onBackground = Color.White,
    surface = ShadowSurface, onSurface = Color.White,
    surfaceVariant = ShadowCard, onSurfaceVariant = ShadowMuted,
    outline = Color(0xFF3A3A3C),
)

@Composable
fun ShadowTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Scheme, content = content)
