package com.salyasumukogullari.odakcpt.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.AppScreen
import com.salyasumukogullari.odakcpt.ui.theme.StudioBlack
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorder
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorderStrong
import com.salyasumukogullari.odakcpt.ui.theme.StudioMuted
import com.salyasumukogullari.odakcpt.ui.theme.StudioObsidian
import com.salyasumukogullari.odakcpt.ui.theme.StudioSilver
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite
import com.salyasumukogullari.odakcpt.ui.theme.VoltLemon
import com.salyasumukogullari.odakcpt.ui.theme.VoltLemonBorder
import com.salyasumukogullari.odakcpt.ui.theme.VoltLemonSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * SAYIN STUDIO — Tek Çizgi Kalınlıklı (1.75 dp) Siyah • Beyaz • Elektrolit Volt Limon Alt Menü Simge Seti.
 */
@Composable
fun NavVectorIcon(
    screen: AppScreen,
    tint: Color,
    modifier: Modifier = Modifier.size(21.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val sw = 1.75.dp.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (screen) {
            AppScreen.TODAY -> {
                val r = w * 0.19f
                drawCircle(tint, r, Offset(cx, cy), style = stroke)
                for (i in 0 until 8) {
                    val a = (i * (PI / 4.0)).toFloat()
                    drawLine(
                        tint,
                        Offset(cx + cos(a) * (w * 0.29f), cy + sin(a) * (w * 0.29f)),
                        Offset(cx + cos(a) * (w * 0.42f), cy + sin(a) * (w * 0.42f)),
                        sw * 0.9f,
                        StrokeCap.Round
                    )
                }
            }

            AppScreen.FOCUS -> {
                drawCircle(tint, w * 0.34f, Offset(cx, cy + h * 0.04f), style = stroke)
                drawLine(tint, Offset(cx - w * 0.12f, h * 0.12f), Offset(cx + w * 0.12f, h * 0.12f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx, cy - w * 0.16f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx + w * 0.14f, cy + h * 0.04f), sw, StrokeCap.Round)
            }

            AppScreen.HOME -> {
                val r = w * 0.34f
                drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = stroke)
                drawCircle(color = tint, radius = w * 0.08f, center = Offset(cx, cy))
                val tick = w * 0.14f
                drawLine(tint, Offset(cx, cy - r - tick * 0.7f), Offset(cx, cy - r + tick * 0.25f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + r - tick * 0.25f), Offset(cx, cy + r + tick * 0.7f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx - r - tick * 0.7f, cy), Offset(cx - r + tick * 0.25f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx + r - tick * 0.25f, cy), Offset(cx + r + tick * 0.7f, cy), sw, StrokeCap.Round)
            }

            AppScreen.GAMES_GATE -> {
                val pad = w * 0.14f
                drawRoundRect(tint, Offset(pad, h * 0.23f), Size(w - pad * 2f, h * 0.54f), CornerRadius(w * 0.18f, w * 0.18f), style = stroke)
                drawLine(tint, Offset(w * 0.29f, cy), Offset(w * 0.43f, cy), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, cy - h * 0.07f), Offset(w * 0.36f, cy + h * 0.07f), sw * 0.9f, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.64f, cy - h * 0.055f))
                drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.71f, cy + h * 0.055f))
            }

            AppScreen.HISTORY -> {
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(w * 0.11f, w * 0.11f), style = stroke)
                drawLine(tint, Offset(w * 0.32f, h * 0.33f), Offset(w * 0.68f, h * 0.33f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.34f, h * 0.56f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.72f), Offset(w * 0.66f, h * 0.60f), sw, StrokeCap.Round)
            }

            else -> {
                val r = w * 0.38f
                val sides = 8
                val path = Path()
                for (i in 0 until sides) {
                    val a = (-PI / 2.0 + i * (2.0 * PI / sides)).toFloat()
                    val px = cx + cos(a) * r
                    val py = cy + sin(a) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = tint, style = stroke)
                val d = r * 0.34f
                val inner = Path().apply {
                    moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
                }
                drawPath(inner, color = tint)
            }
        }
    }
}

@Composable
fun StudioAppBadgeIcon(
    appKey: String,
    sizeDp: Dp = 44.dp
) {
    val accent = appKey == "odak_cpt" || appKey == "kyktagram"
    Canvas(
        modifier = Modifier
            .size(sizeDp)
            .background(if (accent) VoltLemonSurface else StudioBlack, RoundedCornerShape(12.dp))
            .border(1.dp, if (accent) VoltLemonBorder else StudioBorderStrong, RoundedCornerShape(12.dp))
            .padding(9.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val sw = 1.9.dp.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val c = if (accent) VoltLemon else StudioWhite

        when (appKey) {
            "odak_cpt" -> {
                drawCircle(c, w * 0.36f, Offset(cx, cy), style = stroke)
                drawCircle(c, w * 0.11f, Offset(cx, cy))
                drawLine(c, Offset(cx, 0f), Offset(cx, h * 0.18f), sw, StrokeCap.Round)
                drawLine(c, Offset(cx, h * 0.82f), Offset(cx, h), sw, StrokeCap.Round)
            }
            "kyktagram" -> {
                drawRoundRect(c, Offset(w * 0.10f, h * 0.10f), Size(w * 0.80f, h * 0.80f), CornerRadius(w * 0.22f, w * 0.22f), style = stroke)
                drawCircle(c, w * 0.18f, Offset(cx, cy), style = stroke)
                drawCircle(VoltLemon, w * 0.065f, Offset(w * 0.72f, h * 0.28f))
            }
            "salyakasa" -> {
                drawRoundRect(c, Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.62f), CornerRadius(w * 0.12f, w * 0.12f), style = stroke)
                drawLine(c, Offset(w * 0.10f, h * 0.42f), Offset(w * 0.90f, h * 0.42f), sw, StrokeCap.Round)
                drawCircle(c, w * 0.06f, Offset(w * 0.70f, h * 0.62f))
            }
            "salyadpi" -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.08f); lineTo(w * 0.86f, h * 0.26f); lineTo(w * 0.80f, h * 0.64f)
                    lineTo(cx, h * 0.92f); lineTo(w * 0.20f, h * 0.64f); lineTo(w * 0.14f, h * 0.26f); close()
                }
                drawPath(p, c, style = stroke)
                drawCircle(c, w * 0.08f, Offset(cx, cy))
            }
            "vara" -> {
                val p = Path().apply { moveTo(w * 0.16f, h * 0.22f); lineTo(cx, h * 0.82f); lineTo(w * 0.84f, h * 0.22f) }
                drawPath(p, c, style = stroke)
                drawLine(c, Offset(w * 0.34f, h * 0.22f), Offset(cx, h * 0.56f), sw * 0.8f, StrokeCap.Round)
            }
            "spotlog" -> {
                drawLine(c, Offset(w * 0.16f, h * 0.78f), Offset(w * 0.16f, h * 0.46f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.40f, h * 0.78f), Offset(w * 0.40f, h * 0.22f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.64f, h * 0.78f), Offset(w * 0.64f, h * 0.38f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.86f, h * 0.78f), Offset(w * 0.86f, h * 0.16f), sw, StrokeCap.Round)
            }
            "salyabelge" -> {
                drawRoundRect(c, Offset(w * 0.18f, h * 0.08f), Size(w * 0.64f, h * 0.84f), CornerRadius(w * 0.10f, w * 0.10f), style = stroke)
                drawLine(c, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.68f, h * 0.34f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.32f, h * 0.52f), Offset(w * 0.68f, h * 0.52f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.32f, h * 0.70f), Offset(w * 0.56f, h * 0.70f), sw * 0.85f, StrokeCap.Round)
            }
            else -> drawCircle(c, w * 0.34f, Offset(cx, cy), style = stroke)
        }
    }
}

/**
 * 5 Sekmeli Siyah • Beyaz • Elektrolit Volt Limon Alt Gezinme Çubuğu.
 */
@Composable
fun StudioBottomNavBarV1(
    currentScreen: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val items = listOf(
        AppScreen.TODAY to "Bugün",
        AppScreen.FOCUS to "Odaklan",
        AppScreen.HOME to "Test",
        AppScreen.HISTORY to "Arşiv",
        AppScreen.OTHER_APPS to "Stüdyo"
    )
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioBlack)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(StudioObsidian)
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.CircleShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (target, label) ->
                val selected = currentScreen == target ||
                    (target == AppScreen.HOME && (currentScreen == AppScreen.GAMES_GATE || currentScreen == AppScreen.DISTRACTOR_LAB)) ||
                    (target == AppScreen.HISTORY && currentScreen == AppScreen.TRENDS)
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "nav_scale_$label"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (selected) VoltLemon else Color.Transparent)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onSelect(target) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    NavVectorIcon(
                        screen = target,
                        tint = if (selected) StudioBlack else StudioMuted,
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                    )
                    Text(
                        text = label,
                        color = if (selected) StudioBlack else StudioSilver,
                        fontSize = 9.5.sp,
                        fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}
