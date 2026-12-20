package com.salyasumukogullari.odakcpt.ui.components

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

@Composable
fun OdakCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 16.dp,
    spacing: Dp = 10.dp,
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
                letterSpacing = 1.4.sp
            )
        }
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                color = VoltLemon,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OdakPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VoltLemon,
            contentColor = StudioBlack,
            disabledContainerColor = StudioSurfaceAlt,
            disabledContentColor = StudioMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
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
fun OdakSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    height: Dp = 44.dp
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (accent) VoltLemonBorder else StudioBorderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (accent) VoltLemonSurface else StudioObsidian,
            contentColor = if (accent) VoltLemon else StudioWhite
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
fun OdakPillChip(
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
            .background(bg, RoundedCornerShape(8.dp))
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
