package com.salyasumukogullari.odakcpt.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.salyasumukogullari.odakcpt.model.StimulusSymbol
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorderStrong
import com.salyasumukogullari.odakcpt.ui.theme.StudioSurface
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite
import com.salyasumukogullari.odakcpt.ui.theme.VoltLemon
import kotlin.math.*

/**
 * Odak-CPT v5.4 — 20 Şekilli Stüdyo Kalitesinde Uyaran Kartı.
 * 10 Dolu Hedef Şekil (Yıldız, Kalp, Hilal, Altıgen, Elmas, Şimşek, Taç, Yaprak, Kalkan, Hedef)
 * 10 Boş/Çizgili Hedef-Dışı Şekil (yüksek görsel ayrım ve net silüet).
 */
@Composable
fun StimulusCardView(
    symbol: StimulusSymbol,
    cardSize: Dp = 204.dp,
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false
) {
    Box(
        modifier = modifier
            .size(cardSize)
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1A1A20), StudioSurface, Color(0xFF0A0A0D))
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .border(2.2.dp, if (highlightBorder) VoltLemon else StudioBorderStrong, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(cardSize * 0.68f)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = min(cx, cy) * 0.88f
            val strokeThin = Stroke(width = r * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val strokeMed = Stroke(width = r * 0.115f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val solidBrush = Brush.verticalGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFE5E5E5)),
                startY = cy - r,
                endY = cy + r
            )

            // İnce arka plan çerçeve halkası (görsel denge)
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r * 1.12f,
                center = Offset(cx, cy)
            )

            when (symbol) {
                // ========== 10 HEDEF (DOLU / SOLID) ŞEKİL ==========
                StimulusSymbol.TARGET_FILLED_STAR -> {
                    val star = buildStarPath(cx, cy, r * 1.02f, r * 0.44f, 5)
                    drawPath(star, solidBrush)
                    drawPath(star, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_HEART -> {
                    val heart = Path().apply {
                        moveTo(cx, cy + r * 0.78f)
                        cubicTo(cx - r * 1.18f, cy + r * 0.12f, cx - r * 0.96f, cy - r * 0.86f, cx, cy - r * 0.24f)
                        cubicTo(cx + r * 0.96f, cy - r * 0.86f, cx + r * 1.18f, cy + r * 0.12f, cx, cy + r * 0.78f)
                        close()
                    }
                    drawPath(heart, solidBrush)
                    drawPath(heart, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_MOON -> {
                    val outer = Path().apply {
                        addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f))
                    }
                    val cut = Path().apply {
                        addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.42f, cy - r * 1.02f, cx + r * 1.16f, cy + r * 0.62f))
                    }
                    val moon = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, outer, cut)
                    drawPath(moon, solidBrush)
                    drawPath(moon, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_HEXAGON -> {
                    val hex = buildPolygonPath(cx, cy, r * 0.96f, 6, -90.0)
                    drawPath(hex, solidBrush)
                    drawPath(hex, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_DIAMOND -> {
                    val d = Path().apply {
                        moveTo(cx, cy - r * 0.98f)
                        lineTo(cx + r * 0.80f, cy)
                        lineTo(cx, cy + r * 0.98f)
                        lineTo(cx - r * 0.80f, cy)
                        close()
                    }
                    drawPath(d, solidBrush)
                    drawPath(d, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_BOLT -> {
                    val bolt = Path().apply {
                        moveTo(cx + r * 0.16f, cy - r * 0.96f)
                        lineTo(cx - r * 0.56f, cy + r * 0.10f)
                        lineTo(cx - r * 0.02f, cy + r * 0.10f)
                        lineTo(cx - r * 0.24f, cy + r * 0.96f)
                        lineTo(cx + r * 0.58f, cy - r * 0.14f)
                        lineTo(cx + r * 0.02f, cy - r * 0.14f)
                        close()
                    }
                    drawPath(bolt, solidBrush)
                    drawPath(bolt, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_CROWN -> {
                    val crown = Path().apply {
                        moveTo(cx - r * 0.84f, cy + r * 0.62f)
                        lineTo(cx - r * 0.92f, cy - r * 0.34f)
                        lineTo(cx - r * 0.38f, cy + r * 0.08f)
                        lineTo(cx, cy - r * 0.66f)
                        lineTo(cx + r * 0.38f, cy + r * 0.08f)
                        lineTo(cx + r * 0.92f, cy - r * 0.34f)
                        lineTo(cx + r * 0.84f, cy + r * 0.62f)
                        close()
                    }
                    drawPath(crown, solidBrush)
                    drawRoundRect(
                        color = StudioWhite,
                        topLeft = Offset(cx - r * 0.86f, cy + r * 0.54f),
                        size = Size(r * 1.72f, r * 0.22f),
                        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
                    )
                }

                StimulusSymbol.TARGET_FILLED_LEAF -> {
                    val leaf = Path().apply {
                        moveTo(cx, cy - r * 0.96f)
                        cubicTo(cx + r * 0.92f, cy - r * 0.44f, cx + r * 0.86f, cy + r * 0.58f, cx, cy + r * 0.82f)
                        cubicTo(cx - r * 0.86f, cy + r * 0.58f, cx - r * 0.92f, cy - r * 0.44f, cx, cy - r * 0.96f)
                        close()
                    }
                    drawPath(leaf, solidBrush)
                    drawLine(Color(0xFF1A1A1A), Offset(cx, cy - r * 0.60f), Offset(cx, cy + r * 0.94f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
                }

                StimulusSymbol.TARGET_FILLED_SHIELD -> {
                    val shield = Path().apply {
                        moveTo(cx, cy - r * 0.94f)
                        lineTo(cx + r * 0.82f, cy - r * 0.56f)
                        lineTo(cx + r * 0.72f, cy + r * 0.16f)
                        quadraticBezierTo(cx + r * 0.52f, cy + r * 0.72f, cx, cy + r * 0.98f)
                        quadraticBezierTo(cx - r * 0.52f, cy + r * 0.72f, cx - r * 0.72f, cy + r * 0.16f)
                        lineTo(cx - r * 0.82f, cy - r * 0.56f)
                        close()
                    }
                    drawPath(shield, solidBrush)
                    drawPath(shield, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.TARGET_FILLED_BULLSEYE -> {
                    drawCircle(solidBrush, radius = r * 0.92f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF121212), radius = r * 0.58f, center = Offset(cx, cy))
                    drawCircle(solidBrush, radius = r * 0.30f, center = Offset(cx, cy))
                }

                // ========== 10 HEDEF-DIŞI (BOŞ / ÇİZGİLİ / ÇELDİRİCİ) ŞEKİL ==========
                StimulusSymbol.NON_TARGET_HOLLOW_STAR -> {
                    val star = buildStarPath(cx, cy, r * 0.98f, r * 0.42f, 5)
                    drawPath(star, StudioWhite, style = strokeMed)
                }

                StimulusSymbol.NON_TARGET_DIAMOND_GRID -> {
                    val outer = buildPolygonPath(cx, cy, r * 0.95f, 4, -90.0)
                    val inner = buildPolygonPath(cx, cy, r * 0.52f, 4, -90.0)
                    drawPath(outer, StudioWhite, style = strokeMed)
                    drawPath(inner, StudioWhite, style = strokeThin)
                }

                StimulusSymbol.NON_TARGET_CROSS_SHIELD -> {
                    val box = r * 0.82f
                    drawRoundRect(
                        color = StudioWhite,
                        topLeft = Offset(cx - box, cy - box),
                        size = Size(box * 2, box * 2),
                        cornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
                        style = strokeMed
                    )
                    val d = box * 0.56f
                    drawLine(StudioWhite, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx + d, cy - d), Offset(cx - d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                }

                StimulusSymbol.NON_TARGET_TRIANGLE_INV -> {
                    val tri = Path().apply {
                        moveTo(cx - r * 0.92f, cy - r * 0.72f)
                        lineTo(cx + r * 0.92f, cy - r * 0.72f)
                        lineTo(cx, cy + r * 0.92f)
                        close()
                    }
                    drawPath(tri, StudioWhite, style = strokeMed)
                }

                StimulusSymbol.NON_TARGET_RING_DOT -> {
                    drawCircle(StudioWhite, radius = r * 0.86f, center = Offset(cx, cy), style = strokeMed)
                    drawCircle(StudioWhite, radius = r * 0.20f, center = Offset(cx, cy))
                }

                StimulusSymbol.NON_TARGET_SQUARE_FRAME -> {
                    val s = r * 0.80f
                    drawRect(StudioWhite, topLeft = Offset(cx - s, cy - s), size = Size(s * 2, s * 2), style = strokeMed)
                    drawLine(StudioWhite, Offset(cx - s, cy), Offset(cx + s, cy), strokeWidth = r * 0.09f)
                    drawLine(StudioWhite, Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = r * 0.09f)
                }

                StimulusSymbol.NON_TARGET_DASHED_CIRCLE -> {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(r * 0.28f, r * 0.22f), 0f)
                    drawCircle(
                        color = StudioWhite,
                        radius = r * 0.86f,
                        center = Offset(cx, cy),
                        style = Stroke(width = r * 0.12f, cap = StrokeCap.Round, pathEffect = dash)
                    )
                }

                StimulusSymbol.NON_TARGET_ARROWS_X -> {
                    val d = r * 0.72f
                    drawLine(StudioWhite, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx + d, cy - d), Offset(cx - d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawCircle(StudioWhite, radius = r * 0.16f, center = Offset(cx, cy), style = strokeThin)
                }

                StimulusSymbol.NON_TARGET_HOURGLASS -> {
                    val hg = Path().apply {
                        moveTo(cx - r * 0.74f, cy - r * 0.84f)
                        lineTo(cx + r * 0.74f, cy - r * 0.84f)
                        lineTo(cx - r * 0.74f, cy + r * 0.84f)
                        lineTo(cx + r * 0.74f, cy + r * 0.84f)
                        close()
                    }
                    drawPath(hg, StudioWhite, style = strokeMed)
                }

                StimulusSymbol.NON_TARGET_PLUS_FRAME -> {
                    val s = r * 0.84f
                    drawLine(StudioWhite, Offset(cx - s, cy), Offset(cx + s, cy), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
                }
            }
        }
    }
}

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int): Path {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val rad = if (i % 2 == 0) outerR else innerR
        val angle = Math.toRadians((i * 360.0 / total) - 90.0)
        val x = cx + (cos(angle) * rad).toFloat()
        val y = cy + (sin(angle) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun buildPolygonPath(cx: Float, cy: Float, radius: Float, sides: Int, startAngleDeg: Double): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angle = Math.toRadians(startAngleDeg + i * (360.0 / sides))
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
