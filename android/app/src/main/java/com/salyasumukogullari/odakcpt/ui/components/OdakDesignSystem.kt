package com.salyasumukogullari.odakcpt.ui.components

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
import com.salyasumukogullari.odakcpt.ui.theme.*

@Composable
fun odakTextFieldColors() = OutlinedTextFieldDefaults.colors(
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
fun odakSliderColors() = SliderDefaults.colors(
    thumbColor = VoltLemon,
    activeTrackColor = VoltLemon,
    inactiveTrackColor = StudioBorder,
    activeTickColor = StudioBlack,
    inactiveTickColor = StudioBorderStrong
)

@Composable
fun odakSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = StudioBlack,
    checkedTrackColor = VoltLemon,
    checkedBorderColor = VoltLemon,
    uncheckedThumbColor = StudioSilver,
    uncheckedTrackColor = StudioSurfaceAlt,
    uncheckedBorderColor = StudioBorderStrong
)

@Composable
fun odakCheckboxColors() = CheckboxDefaults.colors(
    checkedColor = VoltLemon,
    checkmarkColor = StudioBlack,
    uncheckedColor = StudioBorderStrong
)

/**
 * Modern 2026 Glass-Edge Elevated Card (top-lit metallic rim + 22dp organic radius).
 */
@Composable
fun OdakCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 18.dp,
    spacing: Dp = 12.dp,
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
fun OdakSectionLabel(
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
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (accentDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(VoltLemon)
                )
            }
            Text(
                text = text,
                color = StudioMuted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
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
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Modern Pill / Stadium Primary CTA Button with Volt Lemon Gradient + tactile spring press.
 */
@Composable
fun OdakPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "btn_scale"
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
            .padding(horizontal = 20.dp),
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
 * Modern Pill Secondary Button with glass sheen + tactile press.
 */
@Composable
fun OdakSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    height: Dp = 44.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "sec_btn_scale"
    )
    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (accent) VoltLemonSurface else StudioSurfaceAlt)
            .border(1.dp, if (accent) VoltLemonBorder else Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (accent) VoltLemon else StudioWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Modern Capsule Filter / Selector Chip.
 */
@Composable
fun OdakPillChip(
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
            .padding(horizontal = 12.dp, vertical = 9.dp),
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
fun OdakStatusBadge(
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
        letterSpacing = 0.4.sp,
        modifier = Modifier
            .background(bg, CircleShape)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}
