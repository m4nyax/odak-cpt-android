package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun DesktopCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 20.dp,
    spacing: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (highlighted) VoltLemonSurface else StudioSurface, RoundedCornerShape(18.dp))
            .border(
                width = if (highlighted) 1.4.dp else 1.dp,
                color = if (highlighted) VoltLemonBorder else StudioBorder,
                shape = RoundedCornerShape(18.dp)
            )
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
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
        }
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                color = VoltLemon,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DesktopPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VoltLemon,
            contentColor = StudioBlack,
            disabledContainerColor = StudioSurfaceAlt,
            disabledContentColor = StudioMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            letterSpacing = 0.6.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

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
    val bg = when {
        danger -> StudioDangerSurface
        accent -> VoltLemonSurface
        else -> StudioObsidian
    }
    val border = when {
        danger -> StudioDanger.copy(alpha = 0.55f)
        accent -> VoltLemonBorder
        else -> StudioBorderStrong
    }
    val fg = when {
        danger -> StudioDanger
        accent -> VoltLemon
        else -> StudioWhite
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bg,
            contentColor = fg
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) VoltLemon else StudioObsidian)
            .border(1.dp, if (selected) VoltLemon else StudioBorderStrong, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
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
            .background(bg, RoundedCornerShape(8.dp))
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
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
    Column(
        modifier = modifier
            .background(if (accent) VoltLemonSurface else StudioSurface, RoundedCornerShape(14.dp))
            .border(1.dp, if (accent) VoltLemonBorder else StudioBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = if (accent) VoltLemon else StudioMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = if (accent) VoltLemon else StudioWhite,
            fontSize = 22.sp,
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
