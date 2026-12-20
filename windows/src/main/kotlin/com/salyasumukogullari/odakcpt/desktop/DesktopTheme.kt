package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

// Semantic Accents
val StudioDanger = Color(0xFFFF3B4E)
val StudioDangerSurface = Color(0xFF24090D)
val StudioWarning = Color(0xFFFFB020)
val StudioCyan = Color(0xFF38BDF8)

val DesktopVoltColorScheme = darkColorScheme(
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
fun desktopTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = StudioWhite,
    unfocusedTextColor = StudioWhite,
    focusedBorderColor = VoltLemon,
    unfocusedBorderColor = StudioBorderStrong,
    focusedLabelColor = VoltLemon,
    unfocusedLabelColor = StudioMuted,
    cursorColor = VoltLemon,
    focusedContainerColor = StudioObsidian,
    unfocusedContainerColor = StudioObsidian,
    focusedPlaceholderColor = StudioMuted,
    unfocusedPlaceholderColor = StudioMuted
)

@Composable
fun desktopSliderColors() = SliderDefaults.colors(
    thumbColor = VoltLemon,
    activeTrackColor = VoltLemon,
    inactiveTrackColor = StudioBorder,
    activeTickColor = StudioBlack,
    inactiveTickColor = StudioBorderStrong
)

@Composable
fun desktopSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = StudioBlack,
    checkedTrackColor = VoltLemon,
    checkedBorderColor = VoltLemon,
    uncheckedThumbColor = StudioSilver,
    uncheckedTrackColor = StudioSurfaceAlt,
    uncheckedBorderColor = StudioBorderStrong
)

@Composable
fun desktopCheckboxColors() = CheckboxDefaults.colors(
    checkedColor = VoltLemon,
    checkmarkColor = StudioBlack,
    uncheckedColor = StudioBorderStrong
)

/**
 * Modern 2026 Glass-Edge Elevated Desktop Card.
 */
@Composable
fun DesktopCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 22.dp,
    spacing: Dp = 13.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(listOf(Color(0xFF1F2600), VoltLemonSurface))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF16161C), StudioSurface))
    }
    val borderBrush = if (highlighted) {
        Brush.verticalGradient(listOf(VoltLemon.copy(alpha = 0.65f), VoltLemonBorder))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.13f), StudioBorder))
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .border(1.1.dp, borderBrush, RoundedCornerShape(22.dp))
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

@Composable
fun DesktopSectionLabel(
    text: String,
    accentDot: Boolean = true,
    trailing: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (accentDot) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(VoltLemon))
            }
            Text(
                text = text,
                color = StudioMuted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp
            )
        }
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                color = VoltLemon,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .background(VoltLemonSurface, CircleShape)
                    .border(1.dp, VoltLemonBorder, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Modern Pill / Stadium Primary CTA Button with Volt Gradient + spring press.
 */
@Composable
fun DesktopPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 46.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium)
    )
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(listOf(VoltLemonBright, VoltLemon))
    } else {
        Brush.horizontalGradient(listOf(StudioSurfaceAlt, StudioSurfaceAlt))
    }
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(bgBrush)
            .border(1.dp, if (enabled) Color.White.copy(alpha = 0.25f) else StudioBorder, CircleShape)
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) StudioBlack else StudioMuted,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Modern Pill Secondary Button with glass border + spring press.
 */
@Composable
fun DesktopSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 42.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium)
    )
    val bg = when {
        danger -> StudioDangerSurface
        accent -> VoltLemonSurface
        else -> StudioSurfaceAlt
    }
    val border = when {
        danger -> StudioDanger.copy(alpha = 0.6f)
        accent -> VoltLemonBorder
        else -> Color.White.copy(alpha = 0.14f)
    }
    val fg = when {
        !enabled -> StudioMuted
        danger -> StudioDanger
        accent -> VoltLemon
        else -> StudioWhite
    }
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DesktopPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) VoltLemon else StudioObsidian)
            .border(1.dp, if (selected) VoltLemon else StudioBorderStrong, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) StudioBlack else StudioSilver,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DesktopStatusBadge(
    text: String,
    accent: Boolean = false,
    danger: Boolean = false
) {
    val bg = when {
        danger -> StudioDangerSurface
        accent -> VoltLemonSurface
        else -> StudioObsidian
    }
    val border = when {
        danger -> StudioDanger.copy(alpha = 0.55f)
        accent -> VoltLemonBorder
        else -> StudioBorder
    }
    val fg = when {
        danger -> StudioDanger
        accent -> VoltLemon
        else -> StudioSilver
    }
    Text(
        text = text,
        color = fg,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.5.sp,
        modifier = Modifier
            .background(bg, CircleShape)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Composable
fun DesktopMetricTile(
    label: String,
    value: String,
    sublabel: String = "",
    accent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (accent) {
        Brush.verticalGradient(listOf(Color(0xFF1F2600), VoltLemonSurface))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF17171E), StudioSurface))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(1.dp, if (accent) VoltLemonBorder else Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = if (accent) VoltLemon else StudioMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = if (accent) VoltLemon else StudioWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        if (sublabel.isNotBlank()) {
            Text(
                text = sublabel,
                color = StudioSilver,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
