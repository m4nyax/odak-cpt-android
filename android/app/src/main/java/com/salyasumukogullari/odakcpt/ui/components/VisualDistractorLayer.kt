package com.salyasumukogullari.odakcpt.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.engine.ActiveVisualDistractor
import com.salyasumukogullari.odakcpt.model.VisualDistractorType
import kotlin.math.*

/**
 * Odak-CPT v1.0.0 — Üst Düzey Katmanlı Vektör Görsel Çeldirici Motoru (16 Çeldirici).
 * Her çeldirici; radyal/doğrusal gradyanlar, yumuşak gölgeler, parlama efektleri,
 * hareket izleri ve değişken ölçek (scaleFactor) ile 60 FPS akıcı şekilde çizilir.
 */
@Composable
fun VisualDistractorLayer(distractors: List<ActiveVisualDistractor>) {
    if (distractors.isEmpty()) return

    var frameTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(distractors) {
        while (true) {
            withFrameNanos { frameTimeMs = System.currentTimeMillis() }
        }
    }

    val redVivid = Color(0xFFEF4444)
    val redDeep = Color(0xFF991B1B)
    val blueVivid = Color(0xFF3B82F6)
    val blueDeep = Color(0xFF1D4ED8)
    val amberVivid = Color(0xFFF59E0B)
    val yellowLight = Color(0xFFFEF08A)
    val greenVivid = Color(0xFF10B981)
    val cyanVivid = Color(0xFF06B6D4)
    val pinkVivid = Color(0xFFEC4899)
    val violetVivid = Color(0xFF8B5CF6)
    val darkSlate = Color(0xFF0F172A)

    Box(modifier = Modifier.fillMaxSize()) {
        val tiltPhase = ((frameTimeMs % 4000L) / 4000f) * 2f * PI.toFloat()
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 14f * density
                    rotationX = sin(tiltPhase) * 2.2f
                    rotationY = cos(tiltPhase) * 2.8f
                }
        ) {
            val w = size.width
            val h = size.height
            // Periferik Güvenli Bölge (Center Stimulus Safe-Zone Mask): Çeldiriciler asla merkez uyaran kartını kapatmaz!
            val safeHalf = (minOf(w, h) * 0.34f).coerceIn(110f, 185f)
            val safeL = w / 2f - safeHalf
            val safeT = h / 2f - safeHalf
            val safeR = w / 2f + safeHalf
            val safeB = h / 2f + safeHalf

            clipRect(left = safeL, top = safeT, right = safeR, bottom = safeB, clipOp = ClipOp.Difference) {
            distractors.forEach { d ->
                val p = ((frameTimeMs - d.startEpochMs).toFloat() / d.durationMs.coerceAtLeast(300L)).coerceIn(0f, 1f)
                val enterT = (p / 0.14f).coerceIn(0f, 1f)
                val exitT = ((1f - p) / 0.14f).coerceIn(0f, 1f)
                val easeEnter = easeOutBack(enterT)
                val easeExit = easeInOutCubic(exitT)
                val pulse = 1f + 0.045f * sin(p * 12f)
                val sc = (d.scaleFactor * minOf(easeEnter, easeExit) * pulse).coerceIn(0.45f, 1.85f)
                val fadeEdge = (minOf(p, 1f - p) * 9f).coerceIn(0f, 1f)

                when (d.type) {
                    VisualDistractorType.FLYING_PLANE -> {
                        val y = h * 0.16f + sin(p * 6f) * 16f
                        val x = -110f + (w + 220f) * p
                        // Çift jet izi (yumuşak gradyanlı)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.55f * fadeEdge)),
                                startX = x - 185f * sc,
                                endX = x - 34f * sc
                            ),
                            start = Offset(x - 185f * sc, y - 5f * sc),
                            end = Offset(x - 34f * sc, y - 2f * sc),
                            strokeWidth = 7f * sc,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, cyanVivid.copy(alpha = 0.42f * fadeEdge)),
                                startX = x - 150f * sc,
                                endX = x - 30f * sc
                            ),
                            start = Offset(x - 150f * sc, y + 6f * sc),
                            end = Offset(x - 30f * sc, y + 4f * sc),
                            strokeWidth = 5f * sc,
                            cap = StrokeCap.Round
                        )
                        // Alt gölge
                        drawOval(
                            Color.Black.copy(alpha = 0.25f),
                            topLeft = Offset(x - 42f * sc, y + 14f * sc),
                            size = Size(84f * sc, 10f * sc)
                        )
                        // Arka dikey kuyruk
                        val tail = Path().apply {
                            moveTo(x - 34f * sc, y - 8f * sc)
                            lineTo(x - 54f * sc, y - 34f * sc)
                            lineTo(x - 39f * sc, y - 34f * sc)
                            lineTo(x - 16f * sc, y - 8f * sc)
                            close()
                        }
                        drawPath(tail, Brush.verticalGradient(listOf(redVivid, redDeep), y - 34f * sc, y - 8f * sc))
                        // Üst arka kanat
                        val backWing = Path().apply {
                            moveTo(x + 2f * sc, y - 7f * sc)
                            lineTo(x - 20f * sc, y - 22f * sc)
                            lineTo(x - 10f * sc, y - 22f * sc)
                            lineTo(x + 14f * sc, y - 7f * sc)
                            close()
                        }
                        drawPath(backWing, blueDeep)
                        // Gövde (metalik beyaz-gri gradyan)
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                                startY = y - 13f * sc,
                                endY = y + 13f * sc
                            ),
                            topLeft = Offset(x - 46f * sc, y - 12f * sc),
                            size = Size(92f * sc, 24f * sc),
                            cornerRadius = CornerRadius(14f * sc, 14f * sc)
                        )
                        // Burun şeridi & kokpit camı
                        drawCircle(redVivid, radius = 9f * sc, center = Offset(x + 42f * sc, y))
                        val cockpit = Path().apply {
                            moveTo(x + 26f * sc, y - 9f * sc)
                            quadraticBezierTo(x + 42f * sc, y - 9f * sc, x + 44f * sc, y - 1f * sc)
                            lineTo(x + 26f * sc, y - 1f * sc)
                            close()
                        }
                        drawPath(cockpit, Brush.linearGradient(listOf(Color(0xFF0EA5E9), darkSlate)))
                        // Mavi alt kanat + motor podu
                        val wing = Path().apply {
                            moveTo(x + 12f * sc, y + 6f * sc)
                            lineTo(x - 22f * sc, y + 36f * sc)
                            lineTo(x - 8f * sc, y + 36f * sc)
                            lineTo(x + 2f * sc, y + 6f * sc)
                            close()
                        }
                        drawPath(wing, Brush.linearGradient(listOf(cyanVivid, blueDeep)))
                        drawRoundRect(Color(0xFF475569), Offset(x - 8f * sc, y + 12f * sc), Size(18f * sc, 9f * sc), CornerRadius(4f * sc, 4f * sc))
                        // Parlak pencereler
                        for (k in -2..1) {
                            drawCircle(Color(0xFF38BDF8), radius = 3.6f * sc, center = Offset(x + k * 12f * sc, y - 2f * sc))
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = 1.4f * sc, center = Offset(x + k * 12f * sc - 1f * sc, y - 3.2f * sc))
                        }
                    }

                    VisualDistractorType.THREE_BIRDS -> {
                        val baseY = if (d.zone % 2 == 0) h * 0.17f else h * 0.80f
                        val bodyCols = listOf(amberVivid, cyanVivid, pinkVivid)
                        val wingCols = listOf(Color(0xFFFDE047), Color(0xFFA5F3FC), Color(0xFFFBCFE8))
                        for (b in 0..2) {
                            val flap = sin(p * 26f + b * 1.55f)
                            val wingY = flap * 24f * sc
                            val x = -60f + (w + 150f) * p - b * 58f * sc
                            val y = baseY + (b - 1) * 32f * sc + sin(p * 7.5f + b * 1.1f) * 20f
                            // Kuyruk
                            val tail = Path().apply {
                                moveTo(x - 16f * sc, y)
                                lineTo(x - 30f * sc, y - 7f * sc)
                                lineTo(x - 27f * sc, y + 6f * sc)
                                close()
                            }
                            drawPath(tail, bodyCols[b].copy(alpha = 0.9f))
                            // Arka kanat
                            val bw = Path().apply {
                                moveTo(x - 2f * sc, y - 3f * sc)
                                quadraticBezierTo(x - 12f * sc, y - 16f * sc - wingY * 0.4f, x - 24f * sc, y - wingY)
                            }
                            drawPath(bw, wingCols[b], style = Stroke(width = 5f * sc, cap = StrokeCap.Round))
                            // Gövde (parlak radyal)
                            drawOval(
                                brush = Brush.radialGradient(listOf(wingCols[b], bodyCols[b]), center = Offset(x + 4f * sc, y - 4f * sc), radius = 22f * sc),
                                topLeft = Offset(x - 18f * sc, y - 9f * sc),
                                size = Size(36f * sc, 18f * sc)
                            )
                            // Gaga & göz
                            val beak = Path().apply {
                                moveTo(x + 17f * sc, y - 3f * sc)
                                lineTo(x + 28f * sc, y + 1f * sc)
                                lineTo(x + 17f * sc, y + 4f * sc)
                                close()
                            }
                            drawPath(beak, Color(0xFFFACC15))
                            drawCircle(darkSlate, radius = 2.6f * sc, center = Offset(x + 11f * sc, y - 2.5f * sc))
                            drawCircle(Color.White, radius = 1f * sc, center = Offset(x + 11.8f * sc, y - 3.2f * sc))
                            // Ön kanat
                            val fw = Path().apply {
                                moveTo(x + 4f * sc, y)
                                quadraticBezierTo(x - 4f * sc, y - 20f * sc - wingY * 0.5f, x - 18f * sc, y - wingY * 1.05f)
                            }
                            drawPath(fw, Color.White, style = Stroke(width = 5.5f * sc, cap = StrokeCap.Round))
                        }
                    }

                    VisualDistractorType.BOWLING_BALL -> {
                        val x = -50f + (w + 110f) * p
                        val y = h * 0.82f
                        val r = 30f * sc
                        // Kulvar çizgisi
                        drawLine(amberVivid.copy(alpha = 0.25f), Offset(0f, y + r + 2f), Offset(w, y + r + 2f), strokeWidth = 3f)
                        // Hız çizgileri
                        for (k in 0..2) {
                            drawLine(
                                violetVivid.copy(alpha = 0.45f),
                                Offset(x - r - 12f * sc, y - 10f * sc + k * 10f * sc),
                                Offset(x - r - (34f + k * 12f) * sc, y - 10f * sc + k * 10f * sc),
                                strokeWidth = 3.5f * sc,
                                cap = StrokeCap.Round
                            )
                        }
                        // Zemin gölgesi
                        drawOval(Color.Black.copy(alpha = 0.4f), Offset(x - r * 0.9f, y + r - 4f), Size(r * 1.8f, 10f * sc))
                        // Top (parlak mor-lacivert küre)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFC4B5FD), violetVivid, Color(0xFF1E1B4B)),
                                center = Offset(x - r * 0.35f, y - r * 0.35f),
                                radius = r * 1.45f
                            ),
                            radius = r,
                            center = Offset(x, y)
                        )
                        // Dönen parmak delikleri
                        val rot = p * 22f
                        for (j in 0..2) {
                            val ang = rot + j * 0.95f
                            drawCircle(darkSlate, radius = 4.6f * sc, center = Offset(x + cos(ang) * r * 0.42f, y + sin(ang) * r * 0.42f))
                            drawCircle(Color.White.copy(alpha = 0.4f), radius = 1.8f * sc, center = Offset(x + cos(ang) * r * 0.42f - 1f, y + sin(ang) * r * 0.42f - 1f))
                        }
                        // Parlak speküler yansıma
                        drawCircle(Color.White.copy(alpha = 0.45f), radius = r * 0.22f, center = Offset(x - r * 0.32f, y - r * 0.36f))
                        // 2 adet lobut (çarpınca devrilir & şok halkası çıkar)
                        val pinBaseX = w * 0.84f
                        val hit = x > pinBaseX - 36f * sc
                        for (pinIdx in 0..1) {
                            val px = pinBaseX + pinIdx * 24f * sc
                            val tiltDeg = if (hit) ((p - 0.65f).coerceAtLeast(0f) * 260f * (if (pinIdx == 0) 1f else -0.7f)) else 0f
                            val liftY = if (hit) (p - 0.65f).coerceAtLeast(0f) * 90f else 0f
                            rotate(degrees = tiltDeg, pivot = Offset(px, y + r)) {
                                drawRoundRect(Color.White, Offset(px - 9f * sc, y - 34f * sc - liftY), Size(18f * sc, 60f * sc), CornerRadius(9f * sc, 9f * sc))
                                drawRect(redVivid, Offset(px - 9f * sc, y - 18f * sc - liftY), Size(18f * sc, 7f * sc))
                                drawRect(redVivid, Offset(px - 9f * sc, y - 6f * sc - liftY), Size(18f * sc, 4f * sc))
                            }
                        }
                        if (hit) {
                            val burstP = ((x - (pinBaseX - 36f * sc)) / 140f).coerceIn(0f, 1f)
                            drawCircle(yellowLight.copy(alpha = (1f - burstP) * 0.7f), radius = 16f + burstP * 58f * sc, center = Offset(pinBaseX, y), style = Stroke(width = 5f * sc))
                        }
                    }

                    VisualDistractorType.BOUNCING_BALL -> {
                        val x = w * 0.08f + w * 0.84f * p
                        val bounce = abs(sin(p * PI * 3.0)).toFloat()
                        val r = 26f * sc
                        val groundY = h * 0.85f
                        val y = groundY - bounce * 145f
                        // Zemin gölgesi
                        drawOval(
                            Color.Black.copy(alpha = 0.42f * (0.4f + 0.6f * (1f - bounce))),
                            topLeft = Offset(x - r * (0.65f + 0.45f * (1f - bounce)), groundY - 5f),
                            size = Size(r * 2f * (0.65f + 0.45f * (1f - bounce)), 12f * sc)
                        )
                        // Hareket izi
                        drawCircle(amberVivid.copy(alpha = 0.22f), radius = r * 0.78f, center = Offset(x - 16f * sc, y + 10f * sc))
                        // Basketbol tarzı küre + şeritler
                        val rotDeg = p * 540f
                        rotate(degrees = rotDeg, pivot = Offset(x, y)) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFEF08A), amberVivid, Color(0xFFC2410C)),
                                    center = Offset(x - r * 0.35f, y - r * 0.35f),
                                    radius = r * 1.45f
                                ),
                                radius = r,
                                center = Offset(x, y)
                            )
                            drawLine(Color(0xFF431407), Offset(x - r, y), Offset(x + r, y), strokeWidth = 3f * sc)
                            drawLine(Color(0xFF431407), Offset(x, y - r), Offset(x, y + r), strokeWidth = 3f * sc)
                            drawCircle(Color(0xFF431407), radius = r, center = Offset(x, y), style = Stroke(width = 2.6f * sc))
                        }
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = r * 0.22f, center = Offset(x - r * 0.3f, y - r * 0.35f))
                    }

                    VisualDistractorType.RINGING_GONG -> {
                        val cx = if (d.zone % 2 == 0) w * 0.17f else w * 0.83f
                        val cy = h * 0.22f
                        val shake = sin(p * 52f) * 9f * sc * (1f - p * 0.4f)
                        val r = 38f * sc
                        // Ahşap askı çerçevesi
                        drawLine(Color(0xFF92400E), Offset(cx - r - 12f * sc, cy - r - 14f * sc), Offset(cx + r + 12f * sc, cy - r - 14f * sc), strokeWidth = 8f * sc, cap = StrokeCap.Round)
                        drawLine(Color(0xFF78350F), Offset(cx - 14f * sc, cy - r - 12f * sc), Offset(cx + shake - 10f * sc, cy - r + 4f * sc), strokeWidth = 3f * sc)
                        drawLine(Color(0xFF78350F), Offset(cx + 14f * sc, cy - r - 12f * sc), Offset(cx + shake + 10f * sc, cy - r + 4f * sc), strokeWidth = 3f * sc)
                        // Çift ses dalgası halkası
                        for (ring in 0..1) {
                            val rp = ((p * 2.4f + ring * 0.5f) % 1f)
                            drawCircle(
                                amberVivid.copy(alpha = (1f - rp) * 0.65f),
                                radius = r + rp * 64f * sc,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4.5f * sc)
                            )
                        }
                        // Altın pirinç gövde
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFFEF9C3), amberVivid, Color(0xFFB45309), Color(0xFF78350F)),
                                center = Offset(cx + shake - r * 0.25f, cy - r * 0.25f),
                                radius = r * 1.25f
                            ),
                            radius = r,
                            center = Offset(cx + shake, cy)
                        )
                        drawCircle(Color(0xFF78350F), radius = r * 0.78f, center = Offset(cx + shake, cy), style = Stroke(width = 2.5f * sc))
                        drawCircle(
                            brush = Brush.radialGradient(listOf(yellowLight, Color(0xFF78350F))),
                            radius = r * 0.34f,
                            center = Offset(cx + shake, cy)
                        )
                    }

                    VisualDistractorType.METEOR_SHOWER -> {
                        val cols = listOf(cyanVivid, amberVivid, pinkVivid, Color(0xFFA78BFA), Color.White)
                        for (k in 0..5) {
                            val mx = w * (0.04f + k * 0.17f) + p * (150f + k * 14f) * sc
                            val my = h * (0.08f + (k % 2) * 0.64f) + p * (105f + k * 8f) * sc
                            val c = cols[k % cols.size]
                            drawLine(
                                brush = Brush.linearGradient(listOf(Color.Transparent, c.copy(alpha = 0.9f)), Offset(mx - 74f * sc, my - 52f * sc), Offset(mx, my)),
                                start = Offset(mx - 74f * sc, my - 52f * sc),
                                end = Offset(mx, my),
                                strokeWidth = 8f * sc,
                                cap = StrokeCap.Round
                            )
                            drawCircle(c.copy(alpha = 0.45f), radius = 15f * sc, center = Offset(mx, my))
                            drawCircle(Color.White, radius = 6.5f * sc, center = Offset(mx, my))
                        }
                    }

                    VisualDistractorType.POLICE_FLASHER -> {
                        val flashRed = ((p * 16f).toInt() % 2 == 0)
                        val rX = w * 0.17f; val bX = w * 0.83f; val cy = h * 0.16f
                        val rAlpha = if (flashRed) 0.95f else 0.2f
                        val bAlpha = if (!flashRed) 0.95f else 0.2f
                        // Çakar çubuğu gövdesi
                        drawRoundRect(darkSlate, Offset(rX - 30f * sc, cy - 16f * sc), Size(w * 0.66f + 60f * sc, 32f * sc), CornerRadius(14f * sc, 14f * sc))
                        // Kırmızı glow
                        drawCircle(Brush.radialGradient(listOf(redVivid.copy(alpha = rAlpha), Color.Transparent), Offset(rX, cy), 86f * sc), radius = 86f * sc, center = Offset(rX, cy))
                        drawCircle(redVivid.copy(alpha = rAlpha), radius = 26f * sc, center = Offset(rX, cy))
                        // Mavi glow
                        drawCircle(Brush.radialGradient(listOf(blueVivid.copy(alpha = bAlpha), Color.Transparent), Offset(bX, cy), 86f * sc), radius = 86f * sc, center = Offset(bX, cy))
                        drawCircle(blueVivid.copy(alpha = bAlpha), radius = 26f * sc, center = Offset(bX, cy))
                        // Parlayan çerçeve halkası
                        drawCircle(
                            color = (if (flashRed) redVivid else blueVivid).copy(alpha = 0.55f),
                            radius = 48f * sc + ((p * 30f) % 24f),
                            center = Offset(if (flashRed) rX else bX, cy),
                            style = Stroke(width = 5f * sc)
                        )
                    }

                    VisualDistractorType.SPINNING_RADAR -> {
                        val cx = if (d.zone % 2 == 0) w * 0.17f else w * 0.83f
                        val cy = if (d.zone < 2) h * 0.22f else h * 0.78f
                        val r = 56f * sc
                        drawCircle(Brush.radialGradient(listOf(Color(0xFF064E3B).copy(alpha = 0.65f), Color(0xFF022C22).copy(alpha = 0.85f)), Offset(cx, cy), r), radius = r, center = Offset(cx, cy))
                        drawCircle(greenVivid.copy(alpha = 0.75f), radius = r, center = Offset(cx, cy), style = Stroke(width = 3.5f * sc))
                        drawCircle(greenVivid.copy(alpha = 0.4f), radius = r * 0.66f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
                        drawCircle(greenVivid.copy(alpha = 0.4f), radius = r * 0.33f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
                        drawLine(greenVivid.copy(alpha = 0.35f), Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.5f)
                        drawLine(greenVivid.copy(alpha = 0.35f), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.5f)
                        val a = p * 14f
                        drawArc(
                            color = greenVivid.copy(alpha = 0.42f),
                            startAngle = Math.toDegrees(a.toDouble()).toFloat() - 55f,
                            sweepAngle = 55f,
                            useCenter = true,
                            topLeft = Offset(cx - r, cy - r),
                            size = Size(r * 2, r * 2)
                        )
                        drawLine(Color(0xFF6EE7B7), Offset(cx, cy), Offset(cx + cos(a) * r, cy + sin(a) * r), strokeWidth = 4.5f * sc, cap = StrokeCap.Round)
                        val blink = 0.4f + 0.6f * abs(sin(p * 18f))
                        drawCircle(redVivid.copy(alpha = blink), radius = 7f * sc, center = Offset(cx + r * 0.42f, cy - r * 0.32f))
                        drawCircle(yellowLight.copy(alpha = blink), radius = 3.5f * sc, center = Offset(cx - r * 0.36f, cy + r * 0.28f))
                    }

                    VisualDistractorType.RUNNING_FIGURE -> {
                        val x = w + 60f - (w + 130f) * p
                        val bob = abs(sin(p * 34f)) * 9f * sc
                        val y = h * 0.80f - bob
                        val s = sin(p * 34f) * 22f * sc
                        // Hız çizgileri
                        for (k in 0..2) {
                            drawLine(cyanVivid.copy(alpha = 0.55f), Offset(x + 22f * sc, y - 34f * sc + k * 18f * sc), Offset(x + 54f * sc, y - 34f * sc + k * 18f * sc), strokeWidth = 3f * sc, cap = StrokeCap.Round)
                        }
                        // Zemin gölgesi
                        drawOval(Color.Black.copy(alpha = 0.35f), Offset(x - 20f * sc, h * 0.80f + 26f * sc), Size(40f * sc, 9f * sc))
                        // Kafa + saç/bant
                        drawCircle(Color(0xFFFDE68A), radius = 12f * sc, center = Offset(x, y - 42f * sc))
                        drawLine(redVivid, Offset(x - 11f * sc, y - 46f * sc), Offset(x + 11f * sc, y - 46f * sc), strokeWidth = 5f * sc, cap = StrokeCap.Round)
                        // Tişört / gövde
                        drawRoundRect(blueVivid, Offset(x - 10f * sc, y - 30f * sc), Size(20f * sc, 28f * sc), CornerRadius(7f * sc, 7f * sc))
                        // Kollar
                        drawLine(Color(0xFFFDE68A), Offset(x, y - 24f * sc), Offset(x - s, y - 7f * sc), strokeWidth = 6f * sc, cap = StrokeCap.Round)
                        drawLine(Color(0xFFFDE68A), Offset(x, y - 24f * sc), Offset(x + s, y - 7f * sc), strokeWidth = 6f * sc, cap = StrokeCap.Round)
                        // Bacaklar & ayakkabılar
                        drawLine(Color.White, Offset(x - 3f * sc, y - 2f * sc), Offset(x - s * 1.1f, y + 26f * sc), strokeWidth = 7f * sc, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(x + 3f * sc, y - 2f * sc), Offset(x + s * 1.1f, y + 26f * sc), strokeWidth = 7f * sc, cap = StrokeCap.Round)
                        drawCircle(redVivid, radius = 5f * sc, center = Offset(x - s * 1.1f - 3f * sc, y + 27f * sc))
                        drawCircle(redVivid, radius = 5f * sc, center = Offset(x + s * 1.1f - 3f * sc, y + 27f * sc))
                    }

                    VisualDistractorType.RINGING_PHONE -> {
                        val cx = if (d.zone % 2 == 0) w * 0.17f else w * 0.83f
                        val cy = h * 0.24f
                        val rot = sin(p * 64f) * 14f
                        // Çevre titreşim dalgaları
                        for (ring in 0..1) {
                            val rp = (p * 3f + ring * 0.5f) % 1f
                            drawCircle(greenVivid.copy(alpha = (1f - rp) * 0.55f), radius = 40f * sc + rp * 42f * sc, center = Offset(cx, cy), style = Stroke(width = 4f * sc))
                        }
                        rotate(degrees = rot, pivot = Offset(cx, cy)) {
                            // Dış kasa
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFF34D399), greenVivid, Color(0xFF047857))),
                                topLeft = Offset(cx - 24f * sc, cy - 40f * sc),
                                size = Size(48f * sc, 80f * sc),
                                cornerRadius = CornerRadius(12f * sc, 12f * sc)
                            )
                            // Ekran
                            drawRoundRect(darkSlate, Offset(cx - 19f * sc, cy - 30f * sc), Size(38f * sc, 54f * sc), CornerRadius(6f * sc, 6f * sc))
                            // Ahize çentiği & gelen arama ikonu
                            drawRoundRect(Color.White.copy(alpha = 0.6f), Offset(cx - 7f * sc, cy - 35f * sc), Size(14f * sc, 3f * sc), CornerRadius(2f, 2f))
                            drawCircle(greenVivid, radius = 10f * sc, center = Offset(cx, cy - 6f * sc))
                            drawCircle(Color.White, radius = 4f * sc, center = Offset(cx, cy - 6f * sc))
                            drawLine(greenVivid.copy(alpha = 0.85f), Offset(cx - 10f * sc, cy + 12f * sc), Offset(cx + 10f * sc, cy + 12f * sc), strokeWidth = 3f * sc, cap = StrokeCap.Round)
                            drawCircle(Color.White, radius = 3.5f * sc, center = Offset(cx, cy + 32f * sc))
                        }
                    }

                    VisualDistractorType.CAMERA_FLASH -> {
                        val cx = if (d.zone % 2 == 0) w * 0.82f else w * 0.18f
                        val cy = h * 0.20f
                        val r = (20f + p * 115f) * sc
                        val a = (1f - p).coerceIn(0f, 1f)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = a), yellowLight.copy(alpha = a * 0.85f), Color.Transparent), Offset(cx, cy), r * 1.2f),
                            radius = r * 1.2f,
                            center = Offset(cx, cy)
                        )
                        // Yıldız ışını patlaması
                        for (i in 0 until 8) {
                            val ang = i * (PI / 4)
                            drawLine(
                                Color.White.copy(alpha = a),
                                Offset(cx, cy),
                                Offset(cx + (cos(ang) * r * 1.15f).toFloat(), cy + (sin(ang) * r * 1.15f).toFloat()),
                                strokeWidth = 4.5f * sc * (1f - p * 0.5f),
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(cyanVivid.copy(alpha = a * 0.9f), radius = r * 1.12f, center = Offset(cx, cy), style = Stroke(width = 6f * sc))
                    }

                    VisualDistractorType.COLOR_BALLOON -> {
                        val bx = (if (d.zone % 2 == 0) w * 0.16f else w * 0.84f) + sin(p * 8f) * 30f
                        val by = h * 0.94f - h * 0.88f * p
                        val r = 30f * sc
                        val baseCol = if (d.id % 2 == 0) pinkVivid else blueVivid
                        val lightCol = if (d.id % 2 == 0) Color(0xFFFBCFE8) else Color(0xFFBFDBFE)
                        // Kıvrımlı ip
                        val stringPath = Path().apply {
                            moveTo(bx, by + r * 1.05f)
                            quadraticBezierTo(bx + sin(p * 12f) * 18f, by + r + 32f * sc, bx - sin(p * 10f) * 12f, by + r + 72f * sc)
                        }
                        drawPath(stringPath, Color.White.copy(alpha = 0.78f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                        // Düğüm üçgeni
                        val knot = Path().apply {
                            moveTo(bx - 5f * sc, by + r * 1.02f)
                            lineTo(bx + 5f * sc, by + r * 1.02f)
                            lineTo(bx, by + r * 1.18f)
                            close()
                        }
                        drawPath(knot, baseCol)
                        // Balon gövdesi (parlak 3D görünüm)
                        drawOval(
                            brush = Brush.radialGradient(listOf(lightCol, baseCol, baseCol.copy(alpha = 0.8f)), center = Offset(bx - r * 0.35f, by - r * 0.35f), radius = r * 1.6f),
                            topLeft = Offset(bx - r * 0.92f, by - r * 1.1f),
                            size = Size(r * 1.84f, r * 2.2f)
                        )
                        drawOval(Color.White.copy(alpha = 0.62f), topLeft = Offset(bx - r * 0.45f, by - r * 0.68f), size = Size(r * 0.3f, r * 0.52f))
                    }

                    VisualDistractorType.FIREWORK_BURST -> {
                        val cx = if (d.zone % 2 == 0) w * 0.21f else w * 0.79f
                        val cy = h * 0.20f
                        val cols = listOf(redVivid, amberVivid, cyanVivid, pinkVivid, greenVivid, violetVivid)
                        val dist = 16f + p * 98f * sc
                        val a = (1f - p * 0.75f).coerceIn(0f, 1f)
                        drawCircle(yellowLight.copy(alpha = a * 0.25f), radius = dist * 0.95f, center = Offset(cx, cy))
                        for (i in 0 until 16) {
                            val ang = i * (PI * 2 / 16)
                            val sx = cx + (cos(ang) * dist * 0.25f).toFloat()
                            val sy = cy + (sin(ang) * dist * 0.25f).toFloat()
                            val ex = cx + (cos(ang) * dist).toFloat()
                            val ey = cy + (sin(ang) * dist).toFloat()
                            drawLine(cols[i % cols.size].copy(alpha = a), Offset(sx, sy), Offset(ex, ey), strokeWidth = 5.5f * sc, cap = StrokeCap.Round)
                            drawCircle(Color.White.copy(alpha = a), radius = 4.6f * sc, center = Offset(ex, ey))
                            // İkincil kıvılcım
                            val mx = cx + (cos(ang + 0.19) * dist * 0.68f).toFloat()
                            val my = cy + (sin(ang + 0.19) * dist * 0.68f).toFloat()
                            drawCircle(yellowLight.copy(alpha = a * 0.85f), radius = 3f * sc, center = Offset(mx, my))
                        }
                    }

                    VisualDistractorType.PAPER_CONFETTI -> {
                        val cols = listOf(redVivid, blueVivid, amberVivid, greenVivid, pinkVivid, cyanVivid, yellowLight)
                        for (k in 0..17) {
                            val side = if (k % 2 == 0) 0.04f + (k % 4) * 0.055f else 0.72f + (k % 4) * 0.06f
                            val cx = w * side + sin(p * 11f + k * 0.9f) * 26f
                            val cy = h * 0.04f + h * 0.92f * ((p + k * 0.09f) % 1f)
                            val spin = (p * 360f + k * 45f) * (if (k % 2 == 0) 1f else -1f)
                            rotate(degrees = spin, pivot = Offset(cx, cy)) {
                                if (k % 3 == 0) {
                                    drawCircle(cols[k % cols.size], radius = 5.5f * sc, center = Offset(cx, cy))
                                } else {
                                    drawRoundRect(cols[k % cols.size], Offset(cx - 7f * sc, cy - 3.5f * sc), Size(14f * sc, 7f * sc), CornerRadius(2f, 2f))
                                }
                            }
                        }
                    }

                    VisualDistractorType.SIREN_CAR -> {
                        val y = h * 0.82f
                        val x = -100f + (w + 200f) * p
                        val fRed = ((p * 16f).toInt() % 2 == 0)
                        // Far ışığı konisi
                        val beam = Path().apply {
                            moveTo(x + 48f * sc, y - 4f * sc)
                            lineTo(x + 125f * sc, y - 24f * sc)
                            lineTo(x + 125f * sc, y + 16f * sc)
                            close()
                        }
                        drawPath(beam, Brush.horizontalGradient(listOf(yellowLight.copy(alpha = 0.55f), Color.Transparent), x + 48f * sc, x + 125f * sc))
                        // Çakar ışık parlaması
                        drawCircle((if (fRed) redVivid else blueVivid).copy(alpha = 0.35f), radius = 32f * sc, center = Offset(x, y - 34f * sc))
                        // Gölge
                        drawOval(Color.Black.copy(alpha = 0.45f), Offset(x - 48f * sc, y + 14f * sc), Size(96f * sc, 12f * sc))
                        // Gövde
                        drawRoundRect(Color(0xFFF8FAFC), Offset(x - 48f * sc, y - 16f * sc), Size(96f * sc, 30f * sc), CornerRadius(9f * sc, 9f * sc))
                        drawRect(blueVivid, Offset(x - 48f * sc, y - 2f * sc), Size(96f * sc, 7f * sc))
                        // Tavan & camlar
                        val roof = Path().apply {
                            moveTo(x - 30f * sc, y - 16f * sc)
                            lineTo(x - 18f * sc, y - 32f * sc)
                            lineTo(x + 20f * sc, y - 32f * sc)
                            lineTo(x + 32f * sc, y - 16f * sc)
                            close()
                        }
                        drawPath(roof, blueDeep, style = Stroke(width = 3f * sc, join = StrokeJoin.Round))
                        drawPath(roof, Color(0xFF0EA5E9).copy(alpha = 0.8f))
                        // Siren lambası
                        drawRoundRect(if (fRed) redVivid else blueVivid, Offset(x - 12f * sc, y - 39f * sc), Size(12f * sc, 7f * sc), CornerRadius(3f, 3f))
                        drawRoundRect(if (!fRed) redVivid else blueVivid, Offset(x, y - 39f * sc), Size(12f * sc, 7f * sc), CornerRadius(3f, 3f))
                        // Dönen tekerlekler + jant
                        for (wx in listOf(x - 28f * sc, x + 28f * sc)) {
                            drawCircle(Color(0xFF111827), radius = 11f * sc, center = Offset(wx, y + 14f * sc))
                            drawCircle(Color(0xFFCBD5E1), radius = 5.5f * sc, center = Offset(wx, y + 14f * sc))
                            val wa = p * 28f
                            drawLine(darkSlate, Offset(wx - cos(wa) * 5f * sc, y + 14f * sc - sin(wa) * 5f * sc), Offset(wx + cos(wa) * 5f * sc, y + 14f * sc + sin(wa) * 5f * sc), strokeWidth = 2f)
                        }
                    }

                    VisualDistractorType.FAKE_NOTIFICATION -> Unit
                }
            }
            }
        }

        distractors.firstOrNull { it.type == VisualDistractorType.FAKE_NOTIFICATION }?.let { notif ->
            val accent = if (notif.id % 2 == 0) redVivid else blueVivid
            Box(
                modifier = Modifier
                    .align(if (notif.zone % 2 == 0) Alignment.TopCenter else Alignment.BottomCenter)
                    .padding(top = 82.dp, bottom = 90.dp, start = 18.dp, end = 18.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(18.dp))
                    .border(2.2.dp, accent, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("!", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                    Column {
                        Text("BİLDİRİM • ŞİMDİ", color = accent, fontWeight = FontWeight.Black, fontSize = 9.5.sp, letterSpacing = 0.8.sp)
                        Text(notif.messageText, color = darkSlate, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val u = (t - 1f)
    return 1f + c3 * u * u * u + c1 * u * u
}

private fun easeInOutCubic(t: Float): Float {
    return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).let { it * it * it } / 2f
}
