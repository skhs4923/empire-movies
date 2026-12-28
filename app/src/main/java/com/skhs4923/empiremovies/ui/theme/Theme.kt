package com.skhs4923.empiremovies.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmpireBg = Color(0xFF070709)
val EmpireSurface = Color(0xFF111116)
val EmpireElevated = Color(0xFF18181F)
val EmpireAmber = Color(0xFFF59E0B)
val EmpireEmerald = Color(0xFF10B981)
val EmpireText = Color(0xFFF4F4F5)
val EmpireMuted = Color(0xFFA1A1AA)

private val EmpireDarkColors = darkColorScheme(
    primary = EmpireAmber,
    onPrimary = Color(0xFF0B0B10),
    secondary = EmpireEmerald,
    onSecondary = Color(0xFF052E16),
    background = EmpireBg,
    onBackground = EmpireText,
    surface = EmpireSurface,
    onSurface = EmpireText,
    surfaceVariant = EmpireElevated,
    onSurfaceVariant = EmpireMuted,
)

@Composable
fun EmpireMoviesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EmpireDarkColors,
        content = content,
    )
}
