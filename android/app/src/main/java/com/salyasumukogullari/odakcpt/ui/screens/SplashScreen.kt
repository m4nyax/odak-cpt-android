package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.ui.theme.StudioBlack
import com.salyasumukogullari.odakcpt.ui.theme.StudioMuted
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Odak-CPT v1.0.0 — "Gürültüden Tek Odağa" 60 FPS Açılış Animasyonu (2.4 sn).
 * 0.00-0.55s: Dağınık zihinsel gürültü parçacıkları
 * 0.55-1.25s: Merkeze yakınsama ve 12 köşeli Salyasümükoğulları Studio kristal çerçevesinin çizilmesi
 * 1.25-1.85s: İç geometrik yüzeylerin kilitlenmesi + mikro nabız + hafif haptic
 * 1.85-2.40s: ODAK-CPT ve SALYASÜMÜKOĞULLARI STUDIO imzasının belirip yumuşakça geçişi
 * Ekrana dokunarak anında geçilebilir.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val converge = remember { Animatable(0f) }
    val crystalDraw = remember { Animatable(0f) }
    val corePulse = remember { Animatable(1f) }
    val titleAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    val particles = remember {
        List(22) { idx ->
            val angle = (idx * 2.3999632) // golden angle distribution
            val radiusFactor = 0.55f + ((idx * 37) % 100) / 145f
            Triple(angle.toFloat(), radiusFactor, (idx % 3 + 1) * 1.2f)
        }
    }

    LaunchedEffect(Unit) {
        launch {
            converge.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        }
        delay(420)
        launch {
            crystalDraw.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        delay(820)
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        launch {
            corePulse.animateTo(1.08f, tween(170, easing = FastOutSlowInEasing))
            corePulse.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        launch {
            titleAlpha.animateTo(1f, tween(durationMillis = 480, easing = LinearEasing))
        }
        delay(780)
        exitAlpha.animateTo(0f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .graphicsLayer { alpha = exitAlpha.value }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        scaleX = corePulse.value
                        scaleY = corePulse.value
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.36f
                val c = converge.value
                val drawP = crystalDraw.value

                // 1) Mental noise particles converging into center
                val particleAlpha = (1f - (c * 0.85f)).coerceIn(0f, 1f)
                if (particleAlpha > 0.02f) {
                    particles.forEachIndexed { idx, (baseAngle, radFactor, strokeW) ->
                        val angle = baseAngle + c * 1.15f * (if (idx % 2 == 0) 1f else -1f)
                        val dist = r * (1.85f * radFactor) * (1f - c * 0.92f)
                        val px = cx + cos(angle) * dist
                        val py = cy + sin(angle) * dist
                        drawCircle(
                            color = Color.White.copy(alpha = particleAlpha * 0.72f),
                            radius = strokeW.dp.toPx() * (1f - c * 0.35f),
                            center = Offset(px, py)
                        )
                    }
                }

                // 2) Subtle outer focus ring
                if (drawP > 0.05f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f * drawP),
                        radius = r * 1.18f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // 3) 12-sided Salyasümükoğulları Studio crystal frame
                if (drawP > 0f) {
                    val sides = 12
                    val outerPath = Path()
                    val innerPath = Path()
                    val innerR = r * 0.56f
                    val maxStep = (sides * drawP).coerceIn(0f, sides.toFloat())
                    for (i in 0..sides) {
                        val a = (-PI / 2.0 + i * (2.0 * PI / sides)).toFloat()
                        val ox = cx + cos(a) * r
                        val oy = cy + sin(a) * r
                        val ix = cx + cos(a) * innerR
                        val iy = cy + sin(a) * innerR
                        if (i == 0) {
                            outerPath.moveTo(ox, oy)
                            innerPath.moveTo(ix, iy)
                        } else if (i <= maxStep) {
                            outerPath.lineTo(ox, oy)
                            innerPath.lineTo(ix, iy)
                        }
                    }
                    if (drawP > 0.98f) {
                        outerPath.close()
                        innerPath.close()
                    }
                    drawPath(
                        path = outerPath,
                        color = Color.White.copy(alpha = 0.96f),
                        style = Stroke(
                            width = 2.1.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawPath(
                        path = innerPath,
                        color = Color.White.copy(alpha = 0.42f * drawP),
                        style = Stroke(
                            width = 1.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Cardinal focus rays (N/E/S/W) locking onto the center diamond
                    val rayAlpha = ((drawP - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    if (rayAlpha > 0f) {
                        for (k in 0 until 4) {
                            val a = (-PI / 2.0 + k * (PI / 2.0)).toFloat()
                            val x1 = cx + cos(a) * (r * 0.96f)
                            val y1 = cy + sin(a) * (r * 0.96f)
                            val x2 = cx + cos(a) * (r * 0.30f)
                            val y2 = cy + sin(a) * (r * 0.30f)
                            drawLine(
                                color = Color.White.copy(alpha = rayAlpha * 0.85f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Diagonal facet lines
                    val diagAlpha = ((drawP - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    if (diagAlpha > 0f) {
                        for (k in 0 until sides step 2) {
                            val a = (-PI / 2.0 + k * (2.0 * PI / sides)).toFloat()
                            val x1 = cx + cos(a) * r
                            val y1 = cy + sin(a) * r
                            val x2 = cx + cos(a) * innerR
                            val y2 = cy + sin(a) * innerR
                            drawLine(
                                color = Color.White.copy(alpha = diagAlpha * 0.32f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Center locked diamond core
                    val dR = r * 0.21f * drawP
                    val diamond = Path().apply {
                        moveTo(cx, cy - dR)
                        lineTo(cx + dR * 0.78f, cy)
                        lineTo(cx, cy + dR)
                        lineTo(cx - dR * 0.78f, cy)
                        close()
                    }
                    drawPath(diamond, color = Color.White.copy(alpha = drawP))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "ODAK-CPT",
                color = StudioWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SALYASÜMÜKOĞULLARI STUDIO",
                color = StudioMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.6.sp,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value * 0.85f }
            )
        }
    }
}
