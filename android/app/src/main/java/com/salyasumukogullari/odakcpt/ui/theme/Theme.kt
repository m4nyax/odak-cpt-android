package com.salyasumukogullari.odakcpt.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// KYKTagram & SAYIN STUDIO Ekosistemi: Siyah • Beyaz • Elektrolit Volt Limon
val StudioBlack = Color(0xFF000000)
val StudioObsidian = Color(0xFF09090B)
val StudioSurface = Color(0xFF121216)
val StudioSurfaceAlt = Color(0xFF1A1A21)
val StudioBorder = Color(0xFF26262F)
val StudioBorderStrong = Color(0xFF3E3E4C)
val StudioWhite = Color(0xFFFFFFFF)
val StudioSilver = Color(0xFFD4D4DC)
val StudioMuted = Color(0xFF8A8A98)

// Elektrolit Volt Limon (Primary Brand Accent)
val VoltLemon = Color(0xFFD4FF00)
val VoltLemonBright = Color(0xFFE6FF4D)
val VoltLemonDim = Color(0xFF9EBF00)
val VoltLemonSurface = Color(0xFF191F00)
val VoltLemonBorder = Color(0xFF566B00)

// Semantic Accents (used sparingly for warnings/errors)
val StudioDanger = Color(0xFFFF3B4E)
val StudioDangerSurface = Color(0xFF24090D)
val StudioWarning = Color(0xFFFFB020)

private val VoltStudioScheme = darkColorScheme(
    primary = VoltLemon,
    onPrimary = StudioBlack,
    primaryContainer = VoltLemonSurface,
    onPrimaryContainer = VoltLemon,
    secondary = StudioWhite,
    onSecondary = StudioBlack,
    secondaryContainer = StudioSurfaceAlt,
    onSecondaryContainer = StudioWhite,
    tertiary = VoltLemonDim,
    onTertiary = StudioBlack,
    background = StudioBlack,
    onBackground = StudioWhite,
    surface = StudioSurface,
    onSurface = StudioWhite,
    surfaceVariant = StudioSurfaceAlt,
    onSurfaceVariant = StudioSilver,
    outline = StudioBorder,
    outlineVariant = StudioBorderStrong,
    error = StudioDanger,
    onError = StudioWhite
)

@Composable
fun OdakCptTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VoltStudioScheme, content = content)
}
