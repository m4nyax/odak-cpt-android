package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Odak v2.0.0 Windows — Detaylı Katmanlı Vektör + 3D Perspektifli Görsel Çeldirici Katmanı.
 * Basit renkli dairelerin yerine Android kalitesinde çok katmanlı uçak, araç, kuş, radar,
 * balon, meteor, zil ve havai fişek animasyonları çizer.
 */
@Composable
fun DesktopVisualDistractorCanvas(
    kindIndex: Int,
    progress: Float,
    phase: Float
) {
    val p = progress.coerceIn(0f, 1f)
    val fade = (minOf(p, 1f - p) * 6f).coerceIn(0f, 1f)
    val kind = kindIndex % 6

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                cameraDistance = 16f * density
                rotationX = sin(phase) * 2.8f
                rotationY = cos(phase) * 3.2f
            }
    ) {
        val w = size.width
        val h = size.height

        when (kind) {
            0 -> {
                // Flying airplane with dual jet trails
                val x = -140f + (w + 280f) * p
                val y = h * 0.17f + sin(p * 6f) * 20f
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.6f * fade)), x - 210f, x - 36f),
                    start = Offset(x - 210f, y - 6f), end = Offset(x - 36f, y - 2f), strokeWidth = 8f, cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF06B6D4).copy(alpha = 0.5f * fade)), x - 170f, x - 30f),
                    start = Offset(x - 170f, y + 6f), end = Offset(x - 30f, y + 4f), strokeWidth = 6f, cap = StrokeCap.Round
                )
                val body = Path().apply {
                    moveTo(x + 48f, y)
                    lineTo(x - 32f, y - 14f)
                    lineTo(x - 52f, y - 34f)
                    lineTo(x - 62f, y - 34f)
                    lineTo(x - 48f, y)
                    lineTo(x - 62f, y + 34f)
                    lineTo(x - 52f, y + 34f)
                    lineTo(x - 32f, y + 14f)
                    close()
                }
                drawPath(body, Color(0xFFE2E8F0).copy(alpha = fade))
                val wings = Path().apply {
                    moveTo(x + 6f, y - 8f); lineTo(x - 22f, y - 58f); lineTo(x - 36f, y - 52f); lineTo(x - 18f, y - 6f); close()
                }
                val wingsB = Path().apply {
                    moveTo(x + 6f, y + 8f); lineTo(x - 22f, y + 58f); lineTo(x - 36f, y + 52f); lineTo(x - 18f, y + 6f); close()
                }
                drawPath(wings, Color(0xFF38BDF8).copy(alpha = fade))
                drawPath(wingsB, Color(0xFF38BDF8).copy(alpha = fade))
            }
            1 -> {
                // Flashing emergency car beacon
                val cx = w * 0.84f
                val cy = h * 0.28f
                val redFlash = sin(phase * 12f) > 0f
                val flashColor = if (redFlash) Color(0xFFEF4444) else Color(0xFF3B82F6)
                drawCircle(flashColor.copy(alpha = 0.28f * fade), 105f, Offset(cx, cy))
                drawRoundRect(Color(0xFF1E293B).copy(alpha = fade), Offset(cx - 56f, cy - 22f), Size(112f, 44f), CornerRadius(14f, 14f))
                drawRoundRect(flashColor.copy(alpha = fade), Offset(cx - 26f, cy - 34f), Size(52f, 14f), CornerRadius(6f, 6f))
                drawCircle(Color(0xFFFEF08A).copy(alpha = fade), 7f, Offset(cx - 38f, cy))
                drawCircle(Color(0xFFFEF08A).copy(alpha = fade), 7f, Offset(cx + 38f, cy))
            }
            2 -> {
                // 3-bird flock flapping wings
                val baseX = w * (0.95f - p * 0.85f)
                val baseY = h * 0.22f
                listOf(Offset(0f, 0f), Offset(44f, 24f), Offset(82f, -14f)).forEachIndexed { i, off ->
                    val flap = sin(phase * 10f + i * 1.4f) * 16f
                    val bx = baseX + off.x
                    val by = baseY + off.y
                    val bird = Path().apply {
                        moveTo(bx - 22f, by + flap)
                        quadraticBezierTo(bx - 8f, by - 16f, bx, by)
                        quadraticBezierTo(bx + 8f, by - 16f, bx + 22f, by + flap)
                    }
                    drawPath(bird, Color(0xFFF59E0B).copy(alpha = fade), style = Stroke(4.5f, cap = StrokeCap.Round))
                }
            }
            3 -> {
                // Sonar radar sweep ring
                val cx = w * 0.16f
                val cy = h * 0.72f
                val r = 34f + (p * 115f)
                drawCircle(Color(0xFF10B981).copy(alpha = (1f - p) * 0.65f), r, Offset(cx, cy), style = Stroke(3.5f))
                drawCircle(Color(0xFF10B981).copy(alpha = 0.20f * fade), 78f, Offset(cx, cy))
                drawCircle(Color(0xFF34D399).copy(alpha = fade), 18f, Offset(cx, cy))
            }
            4 -> {
                // Meteor streak diagonally
                val x = w * (0.15f + p * 0.72f)
                val y = h * (0.12f + p * 0.70f)
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color(0xFFF97316).copy(alpha = fade), Color(0xFFFEF08A).copy(alpha = fade)), Offset(x - 150f, y - 150f), Offset(x, y)),
                    start = Offset(x - 150f, y - 150f), end = Offset(x, y), strokeWidth = 14f, cap = StrokeCap.Round
                )
                drawCircle(Color(0xFFFEF08A).copy(alpha = fade), 20f, Offset(x, y))
            }
            else -> {
                // Vibrant firework burst
                val cx = w * 0.80f
                val cy = h * 0.68f
                val rays = 12
                val rOut = 28f + p * 98f
                val col = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF38BDF8), Color(0xFFFACC15))
                for (i in 0 until rays) {
                    val a = (i * (2.0 * Math.PI / rays)).toFloat()
                    drawLine(
                        color = col[i % col.size].copy(alpha = (1f - p * 0.7f) * fade),
                        start = Offset(cx + cos(a) * (rOut * 0.35f), cy + sin(a) * (rOut * 0.35f)),
                        end = Offset(cx + cos(a) * rOut, cy + sin(a) * rOut),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
