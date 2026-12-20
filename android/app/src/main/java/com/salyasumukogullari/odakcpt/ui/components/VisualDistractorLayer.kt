package com.salyasumukogullari.odakcpt.ui.components

import android.graphics.BitmapFactory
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.R
import com.salyasumukogullari.odakcpt.engine.ActiveVisualDistractor
import com.salyasumukogullari.odakcpt.model.VisualDistractorType
import kotlin.math.*

private data class AndroidDistractorSprites(
    val plane: ImageBitmap?,
    val bird: ImageBitmap?,
    val bowlingBall: ImageBitmap?,
    val bowlingPin: ImageBitmap?,
    val basketball: ImageBitmap?,
    val gong: ImageBitmap?,
    val policeCar: ImageBitmap?,
    val balloon: ImageBitmap?,
    val phone: ImageBitmap?,
    val camera: ImageBitmap?,
    val runner: ImageBitmap?
)

/**
 * Odak v2.3.0 — Stüdyo 3D Sprite + 60 FPS Sinema VFX Görsel Çeldirici Motoru (16 Çeldirici).
 * Gerçekçi 3D render PNG sprite'lar + fiziksel esneme/yerçekimi, hacimsel lens flare,
 * parçacık efektleri ve merkez güvenli bölge maskesiyle sıfır kasma ile çalışır.
 */
@Composable
fun VisualDistractorLayer(distractors: List<ActiveVisualDistractor>) {
    if (distractors.isEmpty()) return

    val context = LocalContext.current
    val sprites = remember(context) {
        fun load(resId: Int): ImageBitmap? = runCatching {
            BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
        }.getOrNull()
        AndroidDistractorSprites(
            plane = load(R.drawable.distractor_plane),
            bird = load(R.drawable.distractor_bird),
            bowlingBall = load(R.drawable.distractor_bowling_ball),
            bowlingPin = load(R.drawable.distractor_bowling_pin),
            basketball = load(R.drawable.distractor_basketball),
            gong = load(R.drawable.distractor_gong),
            policeCar = load(R.drawable.distractor_police_car),
            balloon = load(R.drawable.distractor_balloon),
            phone = load(R.drawable.distractor_phone),
            camera = load(R.drawable.distractor_camera),
            runner = load(R.drawable.distractor_runner)
        )
    }

    var frameTimeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(distractors) {
        while (true) {
            withFrameNanos { frameTimeMs = System.currentTimeMillis() }
        }
    }

    val redVivid = Color(0xFFEF4444)
    val blueVivid = Color(0xFF3B82F6)
    val amberVivid = Color(0xFFF59E0B)
    val goldLight = Color(0xFFFDE047)
    val greenVivid = Color(0xFF10B981)
    val cyanVivid = Color(0xFF06B6D4)
    val pinkVivid = Color(0xFFEC4899)
    val violetVivid = Color(0xFF8B5CF6)
    val voltLemon = Color(0xFFD4FF00)

    Box(modifier = Modifier.fillMaxSize()) {
        val tiltPhase = ((frameTimeMs % 4800L) / 4800f) * 2f * PI.toFloat()
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = 16f * density
                    rotationX = sin(tiltPhase) * 1.4f
                    rotationY = cos(tiltPhase) * 1.8f
                }
        ) {
            val w = size.width
            val h = size.height
            val unit = minOf(w, h)

            // Periferik Güvenli Bölge (Center Stimulus Safe-Zone Mask): Çeldiriciler asla merkez uyaran kartını kapatmaz!
            val safeHalf = (unit * 0.34f).coerceIn(110f, 185f)
            val safeL = w / 2f - safeHalf
            val safeT = h / 2f - safeHalf
            val safeR = w / 2f + safeHalf
            val safeB = h / 2f + safeHalf

            clipRect(left = safeL, top = safeT, right = safeR, bottom = safeB, clipOp = ClipOp.Difference) {
                distractors.forEach { d ->
                    val p = ((frameTimeMs - d.startEpochMs).toFloat() / d.durationMs.coerceAtLeast(300L)).coerceIn(0f, 1f)
                    val enterT = (p / 0.13f).coerceIn(0f, 1f)
                    val exitT = ((1f - p) / 0.13f).coerceIn(0f, 1f)
                    val easeEnter = easeOutBack(enterT)
                    val easeExit = easeInOutCubic(exitT)
                    val sc = (d.scaleFactor * minOf(easeEnter, easeExit)).coerceIn(0.45f, 1.85f)
                    val fade = (minOf(p, 1f - p) * 10f).coerceIn(0f, 1f)

                    when (d.type) {
                        VisualDistractorType.FLYING_PLANE -> {
                            val y = h * 0.145f + sin(p * 6.5f) * (h * 0.022f)
                            val x = -unit * 0.25f + (w + unit * 0.50f) * p
                            val planeSz = (unit * 0.34f * d.scaleFactor).coerceIn(115f, 240f)
                            val bankDeg = cos(p * 6.5f) * 5.5f

                            // Çift katmanlı hacimsel kontreyl (jet buhar izi)
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = 0.52f * fade)),
                                    startX = x - planeSz * 1.45f,
                                    endX = x - planeSz * 0.26f
                                ),
                                start = Offset(x - planeSz * 1.45f, y + planeSz * 0.04f),
                                end = Offset(x - planeSz * 0.26f, y + planeSz * 0.01f),
                                strokeWidth = 10f * d.scaleFactor,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, cyanVivid.copy(alpha = 0.42f * fade)),
                                    startX = x - planeSz * 1.15f,
                                    endX = x - planeSz * 0.20f
                                ),
                                start = Offset(x - planeSz * 1.15f, y + planeSz * 0.09f),
                                end = Offset(x - planeSz * 0.20f, y + planeSz * 0.06f),
                                strokeWidth = 5f * d.scaleFactor,
                                cap = StrokeCap.Round
                            )
                            // Türbin egzoz ısı parıltısı
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(amberVivid.copy(alpha = 0.45f * fade), Color.Transparent),
                                    center = Offset(x - planeSz * 0.06f, y + planeSz * 0.07f),
                                    radius = planeSz * 0.20f
                                ),
                                radius = planeSz * 0.20f,
                                center = Offset(x - planeSz * 0.06f, y + planeSz * 0.07f)
                            )
                            drawSprite3D(
                                bmp = sprites.plane,
                                cx = x,
                                cy = y,
                                sizePx = planeSz,
                                rotationDeg = bankDeg,
                                alpha = fade,
                                glowColor = cyanVivid,
                                glowRadius = planeSz * 0.55f,
                                glowAlpha = 0.14f
                            )
                        }

                        VisualDistractorType.THREE_BIRDS -> {
                            val baseSize = (unit * 0.19f * d.scaleFactor).coerceIn(66f, 132f)
                            val offsets = listOf(
                                Triple(0f, 0f, 1.0f),
                                Triple(-baseSize * 0.85f, -baseSize * 0.48f, 0.84f),
                                Triple(-baseSize * 0.95f, baseSize * 0.46f, 0.78f)
                            )
                            offsets.forEachIndexed { idx, (ox, oy, depthScale) ->
                                val bx = -unit * 0.16f + (w + unit * 0.36f) * p + ox
                                val wingPhase = p * 28f + idx * 1.9f
                                val by = h * 0.17f + oy + sin(p * 7f + idx * 1.1f) * 18f + sin(wingPhase) * 6f
                                val flapY = 0.82f + 0.22f * sin(wingPhase)
                                val tilt = cos(wingPhase) * 7f - 4f
                                // Yumuşak hava dalgası izi
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.White.copy(alpha = 0.20f * fade)),
                                        startX = bx - baseSize * 0.9f,
                                        endX = bx - baseSize * 0.25f
                                    ),
                                    start = Offset(bx - baseSize * 0.9f, by + 6f),
                                    end = Offset(bx - baseSize * 0.25f, by + 2f),
                                    strokeWidth = 3f,
                                    cap = StrokeCap.Round
                                )
                                drawSprite3D(
                                    bmp = sprites.bird,
                                    cx = bx,
                                    cy = by,
                                    sizePx = baseSize * depthScale,
                                    rotationDeg = tilt,
                                    scaleX = 1f,
                                    scaleY = flapY,
                                    alpha = fade,
                                    glowColor = blueVivid,
                                    glowRadius = baseSize * 0.52f,
                                    glowAlpha = 0.14f
                                )
                            }
                        }

                        VisualDistractorType.BOWLING_BALL -> {
                            val laneY = h * 0.855f
                            val ballSz = (unit * 0.19f * d.scaleFactor).coerceIn(66f, 128f)
                            val pinSz = ballSz * 1.18f
                            val bx = -ballSz + (w + ballSz * 1.6f) * p
                            val pinBaseX = w * 0.82f
                            val hitT = ((p - 0.68f) / 0.32f).coerceIn(0f, 1f)

                            // Parlak parke pist şeridi yansıması
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, amberVivid.copy(alpha = 0.32f * fade), Color.Transparent)
                                ),
                                start = Offset(0f, laneY + ballSz * 0.42f),
                                end = Offset(w, laneY + ballSz * 0.42f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                            // 3D Bowling Lobutları (çarpışma anında balistik fırlama!)
                            val pinSpecs = listOf(
                                Triple(0f, -1.1f, -380f),
                                Triple(pinSz * 0.34f, -0.35f, 440f),
                                Triple(pinSz * 0.66f, 0.95f, 620f)
                            )
                            pinSpecs.forEachIndexed { idx, (pxOff, dirX, spinSpeed) ->
                                val flyX = hitT * (pinSz * 1.55f * (0.65f + idx * 0.3f) + dirX * 42f)
                                val flyY = -sin(hitT * PI.toFloat()) * (pinSz * (0.95f + idx * 0.25f))
                                val rot = hitT * spinSpeed
                                val pinAlpha = fade * (1f - hitT * 0.35f)
                                drawSprite3D(
                                    bmp = sprites.bowlingPin,
                                    cx = pinBaseX + pxOff + flyX,
                                    cy = laneY - pinSz * 0.08f + flyY,
                                    sizePx = pinSz,
                                    rotationDeg = rot,
                                    alpha = pinAlpha
                                )
                            }
                            // Strike çarpışma şok dalgası & kıvılcımlar
                            if (hitT > 0.01f && hitT < 0.72f) {
                                val blast = (hitT / 0.72f).coerceIn(0f, 1f)
                                drawCircle(
                                    color = goldLight.copy(alpha = (1f - blast) * 0.75f),
                                    radius = ballSz * (0.35f + blast * 1.35f),
                                    center = Offset(pinBaseX, laneY),
                                    style = Stroke(width = 5f * (1f - blast) + 1f)
                                )
                                for (k in 0 until 8) {
                                    val ang = k * (PI.toFloat() / 4f) + 0.3f
                                    val r1 = ballSz * (0.25f + blast * 0.85f)
                                    val r2 = ballSz * (0.45f + blast * 1.35f)
                                    drawLine(
                                        color = voltLemon.copy(alpha = (1f - blast) * 0.85f),
                                        start = Offset(pinBaseX + cos(ang) * r1, laneY + sin(ang) * r1),
                                        end = Offset(pinBaseX + cos(ang) * r2, laneY + sin(ang) * r2),
                                        strokeWidth = 3.5f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            // Top zemin gölgesi
                            drawOval(
                                color = Color.Black.copy(alpha = 0.55f * fade),
                                topLeft = Offset(bx - ballSz * 0.38f, laneY + ballSz * 0.34f),
                                size = Size(ballSz * 0.76f, ballSz * 0.16f)
                            )
                            // Hız izi
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, blueVivid.copy(alpha = 0.35f * fade)),
                                    startX = bx - ballSz * 1.6f,
                                    endX = bx
                                ),
                                start = Offset(bx - ballSz * 1.6f, laneY),
                                end = Offset(bx, laneY),
                                strokeWidth = ballSz * 0.24f,
                                cap = StrokeCap.Round
                            )
                            drawSprite3D(
                                bmp = sprites.bowlingBall,
                                cx = bx,
                                cy = laneY,
                                sizePx = ballSz,
                                rotationDeg = p * 820f,
                                alpha = fade,
                                glowColor = blueVivid,
                                glowRadius = ballSz * 0.62f,
                                glowAlpha = 0.22f
                            )
                        }

                        VisualDistractorType.BOUNCING_BALL -> {
                            val ballSz = (unit * 0.21f * d.scaleFactor).coerceIn(74f, 140f)
                            val floorY = h * 0.865f
                            val bounceAmp = h * 0.24f
                            val bx = w * 0.10f + w * 0.80f * p
                            val bounceRaw = abs(sin(p * 3.5f * PI.toFloat()))
                            val by = floorY - ballSz * 0.42f - bounceRaw * bounceAmp
                            // Gerçek squash & stretch fiziği
                            val impactFactor = (1f - bounceRaw * 5.2f).coerceIn(0f, 1f)
                            val squashX = 1f + impactFactor * 0.20f - bounceRaw * 0.06f
                            val squashY = 1f - impactFactor * 0.20f + bounceRaw * 0.06f
                            val shadowScale = (1.15f - bounceRaw * 0.58f).coerceIn(0.35f, 1.25f)

                            // Dinamik zemin gölgesi
                            drawOval(
                                color = Color.Black.copy(alpha = (0.58f - bounceRaw * 0.32f) * fade),
                                topLeft = Offset(bx - ballSz * 0.40f * shadowScale, floorY - ballSz * 0.05f),
                                size = Size(ballSz * 0.80f * shadowScale, ballSz * 0.16f * shadowScale)
                            )
                            // Zemin temas halkası
                            if (impactFactor > 0.25f) {
                                drawOval(
                                    color = amberVivid.copy(alpha = impactFactor * 0.55f * fade),
                                    topLeft = Offset(bx - ballSz * 0.52f, floorY - ballSz * 0.06f),
                                    size = Size(ballSz * 1.04f, ballSz * 0.18f),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                            drawSprite3D(
                                bmp = sprites.basketball,
                                cx = bx,
                                cy = by,
                                sizePx = ballSz,
                                rotationDeg = p * 540f,
                                scaleX = squashX,
                                scaleY = squashY,
                                alpha = fade,
                                glowColor = amberVivid,
                                glowRadius = ballSz * 0.62f,
                                glowAlpha = 0.20f
                            )
                        }

                        VisualDistractorType.RINGING_GONG -> {
                            val gx = w * 0.82f
                            val gy = h * 0.20f
                            val gongSz = (unit * 0.27f * sc).coerceIn(88f, 175f)
                            val decay = (1f - p * 0.72f).coerceIn(0.2f, 1f)
                            val shakeX = sin(p * 54f) * 7f * decay
                            val shakeY = cos(p * 46f) * 4f * decay
                            val vibScale = 1f + sin(p * 42f) * 0.045f * decay

                            // 4 genişleyen altın akustik şok halkası
                            for (ring in 1..4) {
                                val rp = ((p * 2.4f + ring * 0.24f) % 1f)
                                val rr = gongSz * (0.38f + rp * 0.95f)
                                drawCircle(
                                    color = goldLight.copy(alpha = (1f - rp) * 0.58f * fade),
                                    radius = rr,
                                    center = Offset(gx, gy),
                                    style = Stroke(width = (5.5f - rp * 3.5f).coerceAtLeast(1.2f))
                                )
                            }
                            drawSprite3D(
                                bmp = sprites.gong,
                                cx = gx + shakeX,
                                cy = gy + shakeY,
                                sizePx = gongSz,
                                rotationDeg = sin(p * 34f) * 4f * decay,
                                scaleX = vibScale,
                                scaleY = vibScale,
                                alpha = fade,
                                glowColor = amberVivid,
                                glowRadius = gongSz * 0.78f,
                                glowAlpha = 0.34f
                            )
                        }

                        VisualDistractorType.METEOR_SHOWER -> {
                            for (i in 0 until 5) {
                                val delay = i * 0.12f
                                val mp = ((p - delay) / 0.52f).coerceIn(0f, 1f)
                                if (mp <= 0f || mp >= 1f) continue
                                val mFade = (minOf(mp, 1f - mp) * 7f).coerceIn(0f, 1f)
                                val sx = w * (0.06f + i * 0.21f)
                                val sy = -40f
                                val mx = sx + (w * 0.38f) * mp
                                val my = sy + (h * 0.44f) * mp
                                val tailLen = unit * (0.20f + (i % 2) * 0.07f)
                                val tx = mx - tailLen * 0.72f
                                val ty = my - tailLen * 0.72f

                                // Dış plazma iyonizasyon izi
                                drawLine(
                                    brush = Brush.linearGradient(
                                        listOf(Color.Transparent, violetVivid.copy(alpha = 0.45f * mFade), amberVivid.copy(alpha = 0.9f * mFade)),
                                        start = Offset(tx, ty),
                                        end = Offset(mx, my)
                                    ),
                                    start = Offset(tx, ty),
                                    end = Offset(mx, my),
                                    strokeWidth = 14f,
                                    cap = StrokeCap.Round
                                )
                                // Sıcak altın-beyaz çekirdek izi
                                drawLine(
                                    brush = Brush.linearGradient(
                                        listOf(Color.Transparent, Color.White.copy(alpha = 0.95f * mFade)),
                                        start = Offset(mx - tailLen * 0.36f, my - tailLen * 0.36f),
                                        end = Offset(mx, my)
                                    ),
                                    start = Offset(mx - tailLen * 0.36f, my - tailLen * 0.36f),
                                    end = Offset(mx, my),
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Round
                                )
                                // Meteor başı parlaması + kıvılcım zerrecikleri
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(Color.White.copy(alpha = mFade), goldLight.copy(alpha = 0.75f * mFade), Color.Transparent),
                                        center = Offset(mx, my),
                                        radius = 28f
                                    ),
                                    radius = 28f,
                                    center = Offset(mx, my)
                                )
                                for (sp in 1..4) {
                                    val spFrac = sp * 0.16f
                                    val jitter = sin(p * 30f + i * 3 + sp * 7) * 9f
                                    drawCircle(
                                        color = goldLight.copy(alpha = (1f - spFrac) * 0.85f * mFade),
                                        radius = (3.5f - sp * 0.5f).coerceAtLeast(1.2f),
                                        center = Offset(mx - tailLen * spFrac * 0.72f + jitter, my - tailLen * spFrac * 0.72f - jitter * 0.5f)
                                    )
                                }
                            }
                        }

                        VisualDistractorType.POLICE_FLASHER -> {
                            val phase = ((frameTimeMs / 115L) % 2L).toInt()
                            val pulse = 0.65f + 0.35f * abs(sin(frameTimeMs / 55.0)).toFloat()
                            val leftAlpha = (if (phase == 0) 0.92f else 0.14f) * pulse * fade
                            val rightAlpha = (if (phase == 1) 0.92f else 0.14f) * pulse * fade
                            val ly = h * 0.12f
                            val lx = w * 0.17f
                            val rx = w * 0.83f
                            val rad = unit * 0.32f

                            // Hacimsel kırmızı/mavi köşe ışığı + yatay anamorfik lens flare
                            listOf(Triple(lx, redVivid, leftAlpha), Triple(rx, blueVivid, rightAlpha)).forEach { (cx, col, a) ->
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(Color.White.copy(alpha = a * 0.9f), col.copy(alpha = a * 0.72f), Color.Transparent),
                                        center = Offset(cx, ly),
                                        radius = rad
                                    ),
                                    radius = rad,
                                    center = Offset(cx, ly)
                                )
                                // Anamorfik yatay mercek çizgisi
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, col.copy(alpha = a * 0.85f), Color.White.copy(alpha = a), col.copy(alpha = a * 0.85f), Color.Transparent),
                                        startX = cx - rad * 1.25f,
                                        endX = cx + rad * 1.25f
                                    ),
                                    start = Offset(cx - rad * 1.25f, ly),
                                    end = Offset(cx + rad * 1.25f, ly),
                                    strokeWidth = 7f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        VisualDistractorType.SPINNING_RADAR -> {
                            val rcx = w * 0.19f
                            val rcy = h * 0.80f
                            val rr = (unit * 0.16f * sc).coerceIn(58f, 112f)
                            val sweepDeg = p * 720f

                            // Koyu havacılık radar ekranı camı
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFF062C1E).copy(alpha = 0.88f * fade), Color(0xFF030B08).copy(alpha = 0.92f * fade)),
                                    center = Offset(rcx, rcy),
                                    radius = rr
                                ),
                                radius = rr,
                                center = Offset(rcx, rcy)
                            )
                            // Fosfor tarama izi (16 katmanlı yumuşak sönümleme)
                            for (step in 0 until 16) {
                                val deg = sweepDeg - step * 3.8f
                                val a = ((1f - step / 16f).pow(1.8f)) * 0.42f * fade
                                drawArc(
                                    color = greenVivid.copy(alpha = a),
                                    startAngle = deg - 4.2f,
                                    sweepAngle = 4.6f,
                                    useCenter = true,
                                    topLeft = Offset(rcx - rr * 0.95f, rcy - rr * 0.95f),
                                    size = Size(rr * 1.90f, rr * 1.90f)
                                )
                            }
                            // Menzil halkaları & artı eksen
                            for (ring in listOf(0.33f, 0.66f, 1f)) {
                                drawCircle(
                                    color = greenVivid.copy(alpha = (if (ring == 1f) 0.78f else 0.30f) * fade),
                                    radius = rr * ring,
                                    center = Offset(rcx, rcy),
                                    style = Stroke(width = if (ring == 1f) 2.5f else 1.2f)
                                )
                            }
                            drawLine(greenVivid.copy(alpha = 0.25f * fade), Offset(rcx - rr, rcy), Offset(rcx + rr, rcy), 1.2f)
                            drawLine(greenVivid.copy(alpha = 0.25f * fade), Offset(rcx, rcy - rr), Offset(rcx, rcy + rr), 1.2f)
                            // Keskin tarama çizgisi
                            val sRad = Math.toRadians(sweepDeg.toDouble())
                            drawLine(
                                color = Color(0xFF6EE7B7).copy(alpha = 0.95f * fade),
                                start = Offset(rcx, rcy),
                                end = Offset(rcx + cos(sRad).toFloat() * rr * 0.96f, rcy + sin(sRad).toFloat() * rr * 0.96f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                            // Parlayan radar hedefleri (blips)
                            listOf(Triple(45f, 0.55f, voltLemon), Triple(165f, 0.74f, greenVivid), Triple(290f, 0.42f, cyanVivid)).forEach { (bDeg, bR, bCol) ->
                                val diff = ((sweepDeg - bDeg) % 360f + 360f) % 360f
                                val blipAlpha = (1f - diff / 220f).coerceIn(0.18f, 1f) * fade
                                val br = Math.toRadians(bDeg.toDouble())
                                val bx = rcx + cos(br).toFloat() * rr * bR
                                val by = rcy + sin(br).toFloat() * rr * bR
                                drawCircle(bCol.copy(alpha = blipAlpha * 0.35f), radius = 10f, center = Offset(bx, by))
                                drawCircle(bCol.copy(alpha = blipAlpha), radius = 3.8f, center = Offset(bx, by))
                            }
                        }

                        VisualDistractorType.RUNNING_FIGURE -> {
                            val runnerSz = (unit * 0.25f * d.scaleFactor).coerceIn(84f, 158f)
                            val baseY = h * 0.84f
                            val rx = -runnerSz + (w + runnerSz * 2f) * p
                            val strideBounce = abs(sin(p * 24f)) * 14f
                            val ry = baseY - strideBounce
                            val tiltDeg = 4f + sin(p * 24f) * 5f

                            // 2 kinetik hareket bulanıklığı (motion-blur ghost) izi
                            for (g in 2 downTo 1) {
                                val gx = rx - g * runnerSz * 0.24f
                                drawSprite3D(
                                    bmp = sprites.runner,
                                    cx = gx,
                                    cy = ry + g * 2f,
                                    sizePx = runnerSz * (1f - g * 0.05f),
                                    rotationDeg = tiltDeg,
                                    alpha = fade * (0.28f / g)
                                )
                            }
                            // Aerodinamik hız çizgileri & zemin toz halkaları
                            for (l in 0..2) {
                                val ly = ry - runnerSz * 0.18f + l * runnerSz * 0.18f
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, voltLemon.copy(alpha = 0.50f * fade)),
                                        startX = rx - runnerSz * 1.1f,
                                        endX = rx - runnerSz * 0.30f
                                    ),
                                    start = Offset(rx - runnerSz * 1.1f, ly),
                                    end = Offset(rx - runnerSz * 0.30f, ly),
                                    strokeWidth = 3f,
                                    cap = StrokeCap.Round
                                )
                            }
                            drawOval(
                                color = Color.Black.copy(alpha = 0.45f * fade),
                                topLeft = Offset(rx - runnerSz * 0.32f, baseY + runnerSz * 0.38f),
                                size = Size(runnerSz * 0.64f, runnerSz * 0.12f)
                            )
                            drawSprite3D(
                                bmp = sprites.runner,
                                cx = rx,
                                cy = ry,
                                sizePx = runnerSz,
                                rotationDeg = tiltDeg,
                                alpha = fade,
                                glowColor = redVivid,
                                glowRadius = runnerSz * 0.55f,
                                glowAlpha = 0.16f
                            )
                        }

                        VisualDistractorType.RINGING_PHONE -> {
                            val px = w * 0.83f
                            val py = h * 0.23f
                            val phoneSz = (unit * 0.26f * sc).coerceIn(88f, 168f)
                            // Gerçekçi iki fazlı titreşim ritmi (vız-vız ... bekle ... vız-vız)
                            val buzzCycle = (p * 4.5f) % 1f
                            val isBuzzing = buzzCycle < 0.68f
                            val buzzRot = if (isBuzzing) sin(p * 115f) * 9.5f else 0f
                            val buzzX = if (isBuzzing) cos(p * 130f) * 4.5f else 0f

                            // Nabız gibi yayılan çağrı dalgaları
                            for (ring in 1..3) {
                                val rp = ((p * 2.8f + ring * 0.33f) % 1f)
                                drawCircle(
                                    color = greenVivid.copy(alpha = (1f - rp) * 0.62f * fade),
                                    radius = phoneSz * (0.38f + rp * 0.68f),
                                    center = Offset(px, py),
                                    style = Stroke(width = 3.5f * (1f - rp) + 1f)
                                )
                            }
                            drawSprite3D(
                                bmp = sprites.phone,
                                cx = px + buzzX,
                                cy = py,
                                sizePx = phoneSz,
                                rotationDeg = buzzRot,
                                alpha = fade,
                                glowColor = cyanVivid,
                                glowRadius = phoneSz * 0.72f,
                                glowAlpha = 0.32f
                            )
                        }

                        VisualDistractorType.CAMERA_FLASH -> {
                            val cx = w * 0.18f
                            val cy = h * 0.22f
                            val camSz = (unit * 0.26f * sc).coerceIn(88f, 166f)
                            val flashPeak = (1f - abs(p - 0.44f) * 7.5f).coerceIn(0f, 1f)

                            drawSprite3D(
                                bmp = sprites.camera,
                                cx = cx,
                                cy = cy,
                                sizePx = camSz,
                                rotationDeg = -5f + flashPeak * 3f,
                                scaleX = 1f + flashPeak * 0.08f,
                                scaleY = 1f + flashPeak * 0.08f,
                                alpha = fade,
                                glowColor = cyanVivid,
                                glowRadius = camSz * 0.65f,
                                glowAlpha = 0.18f
                            )
                            // Objektif flaş patlaması + 8 kollu yıldız lens flare
                            if (flashPeak > 0.02f) {
                                val lensCenter = Offset(cx + camSz * 0.04f, cy + camSz * 0.04f)
                                val fRad = camSz * (0.55f + flashPeak * 1.15f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(Color.White.copy(alpha = flashPeak * 0.95f), cyanVivid.copy(alpha = flashPeak * 0.45f), Color.Transparent),
                                        center = lensCenter,
                                        radius = fRad
                                    ),
                                    radius = fRad,
                                    center = lensCenter
                                )
                                // Yatay sinema anamorfik flare
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color.Transparent, cyanVivid.copy(alpha = flashPeak * 0.8f), Color.White.copy(alpha = flashPeak), cyanVivid.copy(alpha = flashPeak * 0.8f), Color.Transparent),
                                        startX = lensCenter.x - fRad * 1.4f,
                                        endX = lensCenter.x + fRad * 1.4f
                                    ),
                                    start = Offset(lensCenter.x - fRad * 1.4f, lensCenter.y),
                                    end = Offset(lensCenter.x + fRad * 1.4f, lensCenter.y),
                                    strokeWidth = 6f * flashPeak + 1f,
                                    cap = StrokeCap.Round
                                )
                                for (ray in 0 until 8) {
                                    val ang = ray * (PI.toFloat() / 4f) + 0.18f
                                    val len = fRad * (if (ray % 2 == 0) 0.95f else 0.58f)
                                    drawLine(
                                        color = Color.White.copy(alpha = flashPeak * 0.9f),
                                        start = lensCenter,
                                        end = Offset(lensCenter.x + cos(ang) * len, lensCenter.y + sin(ang) * len),
                                        strokeWidth = 3f * flashPeak + 1f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        VisualDistractorType.COLOR_BALLOON -> {
                            val balSz = (unit * 0.29f * d.scaleFactor).coerceIn(96f, 185f)
                            val bx = w * 0.84f + sin(p * 6.5f) * 26f
                            val by = h + balSz * 0.55f - (h + balSz * 1.2f) * p
                            val swayDeg = cos(p * 6.5f) * 7.5f

                            drawSprite3D(
                                bmp = sprites.balloon,
                                cx = bx,
                                cy = by,
                                sizePx = balSz,
                                rotationDeg = swayDeg,
                                alpha = fade,
                                glowColor = pinkVivid,
                                glowRadius = balSz * 0.62f,
                                glowAlpha = 0.20f
                            )
                        }

                        VisualDistractorType.FIREWORK_BURST -> {
                            val bursts = listOf(
                                Triple(w * 0.18f, h * 0.19f, 0.0f),
                                Triple(w * 0.82f, h * 0.22f, 0.22f)
                            )
                            val palette = listOf(voltLemon, cyanVivid, pinkVivid, amberVivid, Color.White)
                            bursts.forEachIndexed { bIdx, (fx, fy, offset) ->
                                val bp = ((p - offset) / 0.78f).coerceIn(0f, 1f)
                                if (bp <= 0f) return@forEachIndexed
                                val easeOut = 1f - (1f - bp).pow(2.4f)
                                val maxR = unit * (0.20f + bIdx * 0.03f) * d.scaleFactor
                                val bAlpha = (1f - bp.pow(1.6f)).coerceIn(0f, 1f)

                                // Merkez patlama parıltısı
                                if (bp < 0.35f) {
                                    val flash = (1f - bp / 0.35f)
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(Color.White.copy(alpha = flash * 0.9f), amberVivid.copy(alpha = flash * 0.5f), Color.Transparent),
                                            center = Offset(fx, fy),
                                            radius = maxR * 0.55f
                                        ),
                                        radius = maxR * 0.55f,
                                        center = Offset(fx, fy)
                                    )
                                }
                                // 22 yerçekimli kıvılcım kolu + ikincil parıltı
                                for (k in 0 until 22) {
                                    val ang = (k / 22f) * 2f * PI.toFloat() + bIdx * 0.25f
                                    val tier = if (k % 2 == 0) 1.0f else 0.66f
                                    val dist = maxR * easeOut * tier
                                    val gravityDrop = bp * bp * unit * 0.085f
                                    val px1 = fx + cos(ang) * dist * 0.58f
                                    val py1 = fy + sin(ang) * dist * 0.58f + gravityDrop * 0.45f
                                    val px2 = fx + cos(ang) * dist
                                    val py2 = fy + sin(ang) * dist + gravityDrop
                                    val col = palette[(k + bIdx * 2) % palette.size]
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            listOf(Color.Transparent, col.copy(alpha = bAlpha)),
                                            start = Offset(px1, py1),
                                            end = Offset(px2, py2)
                                        ),
                                        start = Offset(px1, py1),
                                        end = Offset(px2, py2),
                                        strokeWidth = if (k % 2 == 0) 3.8f else 2.4f,
                                        cap = StrokeCap.Round
                                    )
                                    drawCircle(Color.White.copy(alpha = bAlpha * 0.9f), radius = 2.6f, center = Offset(px2, py2))
                                }
                            }
                        }

                        VisualDistractorType.PAPER_CONFETTI -> {
                            val colors = listOf(voltLemon, redVivid, blueVivid, amberVivid, greenVivid, pinkVivid, cyanVivid, violetVivid)
                            for (i in 0 until 34) {
                                // Sol ve sağ periferik şeritlerden süzülen 3D dönen metalik konfetiler
                                val sideLeft = (i % 2 == 0)
                                val laneFrac = if (sideLeft) (0.04f + (i % 7) * 0.036f) else (0.72f + (i % 7) * 0.038f)
                                val fallSpeed = 0.85f + (i % 5) * 0.14f
                                val cp = (p * fallSpeed + (i * 0.073f)) % 1.15f
                                val cx = w * laneFrac + sin(p * 9f + i * 1.3f) * 24f
                                val cy = -24f + (h + 48f) * (cp / 1.15f)
                                val tumble = cos(p * 14f + i * 2.1f)
                                val rotDeg = p * (220f + (i % 4) * 90f) + i * 29f
                                val cw = (13f * abs(tumble)).coerceAtLeast(2.2f) * d.scaleFactor
                                val ch = 7.5f * d.scaleFactor
                                val baseCol = colors[i % colors.size]
                                val shine = if (abs(tumble) > 0.90f) Color.White else baseCol

                                rotate(degrees = rotDeg, pivot = Offset(cx, cy)) {
                                    drawRect(
                                        color = shine.copy(alpha = 0.90f * fade),
                                        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                                        size = Size(cw, ch)
                                    )
                                }
                            }
                        }

                        VisualDistractorType.SIREN_CAR -> {
                            val carSz = (unit * 0.36f * d.scaleFactor).coerceIn(124f, 240f)
                            val cy = h * 0.865f
                            val cx = -carSz * 0.8f + (w + carSz * 1.7f) * p
                            val strobePhase = ((frameTimeMs / 100L) % 2L).toInt()
                            val strobeCol = if (strobePhase == 0) redVivid else blueVivid

                            // Hacimsel konik far ışık huzmesi (sağa doğru)
                            val beamPath = Path().apply {
                                moveTo(cx + carSz * 0.42f, cy + carSz * 0.02f)
                                lineTo(cx + carSz * 1.38f, cy - carSz * 0.16f)
                                lineTo(cx + carSz * 1.38f, cy + carSz * 0.22f)
                                close()
                            }
                            drawPath(
                                path = beamPath,
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFFFEF9C3).copy(alpha = 0.46f * fade), Color.Transparent),
                                    startX = cx + carSz * 0.42f,
                                    endX = cx + carSz * 1.38f
                                )
                            )
                            // Kırmızı stop lambası hız izi
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, redVivid.copy(alpha = 0.65f * fade)),
                                    startX = cx - carSz * 1.25f,
                                    endX = cx - carSz * 0.40f
                                ),
                                start = Offset(cx - carSz * 1.25f, cy + carSz * 0.01f),
                                end = Offset(cx - carSz * 0.40f, cy + carSz * 0.01f),
                                strokeWidth = 7f,
                                cap = StrokeCap.Round
                            )
                            // Asfalt altı siren yansıması + zemin gölgesi
                            drawOval(
                                color = strobeCol.copy(alpha = 0.24f * fade),
                                topLeft = Offset(cx - carSz * 0.56f, cy + carSz * 0.15f),
                                size = Size(carSz * 1.12f, carSz * 0.14f)
                            )
                            drawSprite3D(
                                bmp = sprites.policeCar,
                                cx = cx,
                                cy = cy,
                                sizePx = carSz,
                                alpha = fade
                            )
                            // Tavan siren çakar anamorfik parlaması (tam arabanın tepe lambasının üstünde)
                            val barCenter = Offset(cx - carSz * 0.04f, cy - carSz * 0.165f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = 0.95f * fade), strobeCol.copy(alpha = 0.85f * fade), Color.Transparent),
                                    center = barCenter,
                                    radius = carSz * 0.28f
                                ),
                                radius = carSz * 0.28f,
                                center = barCenter
                            )
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, strobeCol.copy(alpha = 0.9f * fade), Color.White.copy(alpha = fade), strobeCol.copy(alpha = 0.9f * fade), Color.Transparent),
                                    startX = barCenter.x - carSz * 0.52f,
                                    endX = barCenter.x + carSz * 0.52f
                                ),
                                start = Offset(barCenter.x - carSz * 0.52f, barCenter.y),
                                end = Offset(barCenter.x + carSz * 0.52f, barCenter.y),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                        }

                        VisualDistractorType.FAKE_NOTIFICATION -> Unit
                    }
                }
            }
        }

        // Ultra-gerçekçi 2026 Glassmorphic Push Bildirim Kartı
        distractors.firstOrNull { it.type == VisualDistractorType.FAKE_NOTIFICATION }?.let { notif ->
            val np = ((frameTimeMs - notif.startEpochMs).toFloat() / notif.durationMs.coerceAtLeast(500L)).coerceIn(0f, 1f)
            val slideIn = easeOutBack((np / 0.18f).coerceIn(0f, 1f))
            val slideOut = easeInOutCubic(((1f - np) / 0.16f).coerceIn(0f, 1f))
            val vis = minOf(slideIn, slideOut).coerceIn(0f, 1f)
            val idx = ((notif.id % 4) + 4) % 4
            val (appName, badgeCol, title, body) = when (idx) {
                0 -> Quad("Mesajlar", greenVivid, "Enes • Yeni Mesaj", "Acil bir şey soracağım, müsait misin?")
                1 -> Quad("Takvim", blueVivid, "Hatırlatıcı • 5 dk kaldı", "Toplantı başlamak üzere — hemen katıl")
                2 -> Quad("Sistem", amberVivid, "Pil ve Güncelleme", "Yeni bildirim bekliyor • Dokun ve gör")
                else -> Quad("Sosyal", pinkVivid, "3 Yeni Bildirim", "Fotoğrafın beğenildi ve yorum yapıldı")
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 66.dp, start = 18.dp, end = 18.dp)
                    .widthIn(max = 390.dp)
                    .graphicsLayer {
                        translationY = (1f - vis) * -140f
                        alpha = vis.coerceIn(0f, 1f)
                        scaleX = 0.94f + 0.06f * vis
                        scaleY = 0.94f + 0.06f * vis
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xF5151720), Color(0xF50E1016))
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(badgeCol.copy(alpha = 0.65f), Color.White.copy(alpha = 0.18f))
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(badgeCol, badgeCol.copy(alpha = 0.65f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appName.first().toString(),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "şimdi",
                                color = Color(0xFF9CA3AF),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = notif.messageText.ifBlank { body },
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(voltLemon, CircleShape)
                    )
                }
            }
        }
    }
}

private data class Quad(val a: String, val b: Color, val c: String, val d: String)

private fun DrawScope.drawSprite3D(
    bmp: ImageBitmap?,
    cx: Float,
    cy: Float,
    sizePx: Float,
    rotationDeg: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    alpha: Float = 1f,
    glowColor: Color? = null,
    glowRadius: Float = sizePx * 0.65f,
    glowAlpha: Float = 0.22f
) {
    if (bmp == null || alpha <= 0.01f || sizePx <= 2f) return
    if (glowColor != null && glowAlpha > 0.01f) {
        val r = glowRadius.coerceAtLeast(4f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(glowColor.copy(alpha = glowAlpha * alpha), Color.Transparent),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )
    }
    withTransform({
        translate(left = cx, top = cy)
        if (rotationDeg != 0f) rotate(degrees = rotationDeg, pivot = Offset.Zero)
        if (scaleX != 1f || scaleY != 1f) scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
    }) {
        val sz = sizePx.roundToInt().coerceAtLeast(1)
        val half = sz / 2
        drawImage(
            image = bmp,
            dstOffset = IntOffset(-half, -half),
            dstSize = IntSize(sz, sz),
            alpha = alpha.coerceIn(0f, 1f),
            filterQuality = FilterQuality.High
        )
    }
}

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val x = t.coerceIn(0f, 1f) - 1f
    return (1f + c3 * x * x * x + c1 * x * x).coerceIn(0f, 1.25f)
}

private fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
}
