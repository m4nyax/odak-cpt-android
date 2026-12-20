package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DesktopNavIcon(screen: DesktopScreen, tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; val cx = w / 2f; val cy = h / 2f
        val sw = 1.75.dp.toPx()
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (screen) {
            DesktopScreen.TODAY -> {
                val r = w * 0.19f
                drawCircle(tint, r, Offset(cx, cy), style = stroke)
                for (i in 0 until 8) {
                    val a = (i * (PI / 4.0)).toFloat()
                    drawLine(
                        tint,
                        Offset(cx + cos(a) * (w * 0.28f), cy + sin(a) * (w * 0.28f)),
                        Offset(cx + cos(a) * (w * 0.40f), cy + sin(a) * (w * 0.40f)),
                        sw * 0.9f,
                        StrokeCap.Round
                    )
                }
            }
            DesktopScreen.FOCUS -> {
                val r = w * 0.34f
                drawCircle(tint, r, Offset(cx, cy + h * 0.04f), style = stroke)
                drawLine(tint, Offset(cx - w * 0.12f, h * 0.12f), Offset(cx + w * 0.12f, h * 0.12f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx, cy - r * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx + r * 0.42f, cy + h * 0.04f), sw, StrokeCap.Round)
            }
            DesktopScreen.HOME -> {
                val r = w * 0.34f
                drawCircle(tint, r, Offset(cx, cy), style = stroke)
                drawCircle(tint, w * 0.08f, Offset(cx, cy))
                val tick = w * 0.14f
                drawLine(tint, Offset(cx, cy - r - tick * 0.7f), Offset(cx, cy - r + tick * 0.25f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + r - tick * 0.25f), Offset(cx, cy + r + tick * 0.7f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx - r - tick * 0.7f, cy), Offset(cx - r + tick * 0.25f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx + r - tick * 0.25f, cy), Offset(cx + r + tick * 0.7f, cy), sw, StrokeCap.Round)
            }
            DesktopScreen.HISTORY -> {
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(w * 0.11f, w * 0.11f), style = stroke)
                drawLine(tint, Offset(w * 0.32f, h * 0.33f), Offset(w * 0.68f, h * 0.33f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.34f, h * 0.56f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.72f), Offset(w * 0.66f, h * 0.60f), sw, StrokeCap.Round)
            }
            else -> {
                val r = w * 0.38f; val sides = 8; val path = Path()
                for (i in 0 until sides) {
                    val a = (-PI / 2.0 + i * (2.0 * PI / sides)).toFloat()
                    val px = cx + cos(a) * r; val py = cy + sin(a) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, tint, style = stroke)
                val d = r * 0.34f
                val inner = Path().apply { moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close() }
                drawPath(inner, tint)
            }
        }
    }
}

@Composable
fun DesktopBottomNavBar(current: DesktopScreen, onSelect: (DesktopScreen) -> Unit) {
    val items = listOf(
        DesktopScreen.TODAY to "Bugün",
        DesktopScreen.FOCUS to "Odaklan",
        DesktopScreen.HOME to "Test",
        DesktopScreen.HISTORY to "Arşiv",
        DesktopScreen.STUDIO to "Stüdyo"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (target, label) ->
            val selected = current == target ||
                (target == DesktopScreen.HOME && (current == DesktopScreen.GAMES_GATE || current == DesktopScreen.DISTRACTOR_LAB)) ||
                (target == DesktopScreen.HISTORY && current == DesktopScreen.TRENDS)
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.05f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(if (selected) StudioWhite else Color.Transparent, RoundedCornerShape(12.dp))
                    .clickable { onSelect(target) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                DesktopNavIcon(
                    screen = target,
                    tint = if (selected) StudioBlack else StudioMuted,
                    modifier = Modifier.size(20.dp).graphicsLayer { scaleX = scale; scaleY = scale }
                )
                Text(
                    label,
                    color = if (selected) StudioBlack else StudioSilver,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun DesktopStimulusCard(symbol: DesktopStimulus, cardSize: Dp = 220.dp) {
    Box(
        modifier = Modifier
            .size(cardSize)
            .background(StudioWhite, RoundedCornerShape(24.dp))
            .border(2.dp, StudioBorderStrong, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(cardSize * 0.62f)) {
            val w = size.width; val h = size.height; val cx = w / 2f; val cy = h / 2f
            val r = minOf(w, h) * 0.44f
            val sw = 8f
            val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val fg = Color.Black

            fun polygonPath(sides: Int, radius: Float, startAngle: Double = -PI / 2.0): Path {
                val p = Path()
                for (i in 0 until sides) {
                    val a = (startAngle + i * (2.0 * PI / sides)).toFloat()
                    val x = cx + cos(a) * radius; val y = cy + sin(a) * radius
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close(); return p
            }

            fun starPath(points: Int, outerR: Float, innerR: Float): Path {
                val p = Path()
                for (i in 0 until points * 2) {
                    val rad = if (i % 2 == 0) outerR else innerR
                    val a = (-PI / 2.0 + i * (PI / points)).toFloat()
                    val x = cx + cos(a) * rad; val y = cy + sin(a) * rad
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close(); return p
            }

            when (symbol) {
                DesktopStimulus.SOLID_STAR -> drawPath(starPath(5, r, r * 0.45f), fg)
                DesktopStimulus.EMPTY_STAR -> drawPath(starPath(5, r, r * 0.45f), fg, style = stroke)
                DesktopStimulus.SOLID_DIAMOND -> drawPath(polygonPath(4, r), fg)
                DesktopStimulus.HOLLOW_DIAMOND -> drawPath(polygonPath(4, r), fg, style = stroke)
                DesktopStimulus.SOLID_HEXAGON -> drawPath(polygonPath(6, r), fg)
                DesktopStimulus.HOLLOW_HEXAGON -> drawPath(polygonPath(6, r), fg, style = stroke)
                DesktopStimulus.SOLID_TRIANGLE -> drawPath(polygonPath(3, r), fg)
                DesktopStimulus.HOLLOW_TRIANGLE -> drawPath(polygonPath(3, r), fg, style = stroke)
                DesktopStimulus.SOLID_CIRCLE -> drawCircle(fg, r, Offset(cx, cy))
                DesktopStimulus.HOLLOW_CIRCLE -> drawCircle(fg, r, Offset(cx, cy), style = stroke)
                DesktopStimulus.SOLID_SQUARE -> drawRoundRect(fg, Offset(cx - r * 0.85f, cy - r * 0.85f), Size(r * 1.7f, r * 1.7f), CornerRadius(12f, 12f))
                DesktopStimulus.HOLLOW_SQUARE -> drawRoundRect(fg, Offset(cx - r * 0.85f, cy - r * 0.85f), Size(r * 1.7f, r * 1.7f), CornerRadius(12f, 12f), style = stroke)
                DesktopStimulus.CROSSED_CIRCLE -> {
                    drawCircle(fg, r, Offset(cx, cy), style = stroke)
                    drawLine(fg, Offset(cx - r * 0.7f, cy - r * 0.7f), Offset(cx + r * 0.7f, cy + r * 0.7f), sw, StrokeCap.Round)
                }
                DesktopStimulus.CROSSED_SQUARE -> {
                    drawRect(fg, Offset(cx - r * 0.82f, cy - r * 0.82f), Size(r * 1.64f, r * 1.64f), style = stroke)
                    drawLine(fg, Offset(cx - r * 0.7f, cy - r * 0.7f), Offset(cx + r * 0.7f, cy + r * 0.7f), sw, StrokeCap.Round)
                }
                DesktopStimulus.RING_DOT -> {
                    drawCircle(fg, r, Offset(cx, cy), style = stroke)
                    drawCircle(fg, r * 0.28f, Offset(cx, cy))
                }
                DesktopStimulus.DOUBLE_BAR -> {
                    drawLine(fg, Offset(cx - r * 0.8f, cy - r * 0.34f), Offset(cx + r * 0.8f, cy - r * 0.34f), sw * 1.5f, StrokeCap.Round)
                    drawLine(fg, Offset(cx - r * 0.8f, cy + r * 0.34f), Offset(cx + r * 0.8f, cy + r * 0.34f), sw * 1.5f, StrokeCap.Round)
                }
                DesktopStimulus.SOLID_HEART -> {
                    val p = Path().apply {
                        moveTo(cx, cy + r * 0.82f)
                        cubicTo(cx - r * 1.1f, cy + r * 0.2f, cx - r * 0.9f, cy - r * 0.82f, cx, cy - r * 0.25f)
                        cubicTo(cx + r * 0.9f, cy - r * 0.82f, cx + r * 1.1f, cy + r * 0.2f, cx, cy + r * 0.82f)
                        close()
                    }
                    drawPath(p, fg)
                }
                DesktopStimulus.SOLID_PLUS -> {
                    val t = r * 0.34f
                    drawRect(fg, Offset(cx - t, cy - r * 0.88f), Size(t * 2, r * 1.76f))
                    drawRect(fg, Offset(cx - r * 0.88f, cy - t), Size(r * 1.76f, t * 2))
                }
                DesktopStimulus.SOLID_SHIELD -> {
                    val p = Path().apply {
                        moveTo(cx, cy - r * 0.92f)
                        lineTo(cx + r * 0.82f, cy - r * 0.56f)
                        lineTo(cx + r * 0.68f, cy + r * 0.28f)
                        lineTo(cx, cy + r * 0.95f)
                        lineTo(cx - r * 0.68f, cy + r * 0.28f)
                        lineTo(cx - r * 0.82f, cy - r * 0.56f)
                        close()
                    }
                    drawPath(p, fg)
                }
                DesktopStimulus.SOLID_CROWN -> {
                    val p = Path().apply {
                        moveTo(cx - r * 0.88f, cy + r * 0.6f)
                        lineTo(cx - r * 0.88f, cy - r * 0.45f)
                        lineTo(cx - r * 0.34f, cy + r * 0.05f)
                        lineTo(cx, cy - r * 0.72f)
                        lineTo(cx + r * 0.34f, cy + r * 0.05f)
                        lineTo(cx + r * 0.88f, cy - r * 0.45f)
                        lineTo(cx + r * 0.88f, cy + r * 0.6f)
                        close()
                    }
                    drawPath(p, fg)
                }
            }
        }
    }
}
