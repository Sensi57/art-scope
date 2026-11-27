package com.artscope.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** "Museum at night" palette: warm black walls, gold frames, ivory labels. */
object ArtColors {
    val Ink = Color(0xFF0F0E0D)
    val Surface = Color(0xFF1A1816)
    val SurfaceHigh = Color(0xFF24211E)
    val Gold = Color(0xFFD8B36A)
    val Ivory = Color(0xFFF2EBDD)
    val Muted = Color(0xFF9C9488)
    val Outline = Color(0xFF3A352F)
    val Scrim = Color(0xE6090807)
}

private val ArtColorScheme = darkColorScheme(
    primary = ArtColors.Gold,
    onPrimary = ArtColors.Ink,
    background = ArtColors.Ink,
    onBackground = ArtColors.Ivory,
    surface = ArtColors.Surface,
    onSurface = ArtColors.Ivory,
    surfaceVariant = ArtColors.SurfaceHigh,
    onSurfaceVariant = ArtColors.Muted,
    outline = ArtColors.Outline,
)

@Composable
fun ArtScopeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArtColorScheme,
        typography = ArtTypography,
        content = content,
    )
}
