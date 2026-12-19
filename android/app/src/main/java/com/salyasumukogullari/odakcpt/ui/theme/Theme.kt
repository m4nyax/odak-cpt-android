package com.salyasumukogullari.odakcpt.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StudioBlack = Color(0xFF000000)
val StudioObsidian = Color(0xFF0A0A0A)
val StudioSurface = Color(0xFF141414)
val StudioSurfaceAlt = Color(0xFF1C1C1C)
val StudioBorder = Color(0xFF2B2B2B)
val StudioBorderStrong = Color(0xFF4A4A4A)
val StudioWhite = Color(0xFFFFFFFF)
val StudioSilver = Color(0xFFD4D4D8)
val StudioMuted = Color(0xFF8A8A93)

private val MonochromeScheme = darkColorScheme(
    primary = StudioWhite,
    onPrimary = StudioBlack,
    secondary = StudioSilver,
    onSecondary = StudioBlack,
    background = StudioBlack,
    onBackground = StudioWhite,
    surface = StudioSurface,
    onSurface = StudioWhite,
    outline = StudioBorder
)

@Composable
fun OdakCptTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MonochromeScheme, content = content)
}
