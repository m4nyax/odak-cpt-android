package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.BuildConfig
import com.salyasumukogullari.odakcpt.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Odak v2.2.0 — SAYIN STUDIO Sinematik 60 FPS Optik Odak Açılış Animasyonu.
 * Yeni uygulama simgesiyle birebir uyumlu: orbital ışık izleri, dönen optik diyafram halkası,
 * Volt Limon nişangâh kilidi, şok dalgası ve kinetik tipografi.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val converge = remember { Animatable(0f) }
    val ringDraw = remember { Animatable(0f) }
    val spinDeg = remember { Animatable(-65f) }
    val lockScale = remember { Animatable(0.4f) }
    val shockwave = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(18f) }
    val exitAlpha = remember { Animatable(1f) }

    val particles = remember {
        List(28) { idx ->
            val angle = (idx * 2.3999632).toFloat()
            val radiusFactor = 0.60f + ((idx * 41) % 100) / 135f
            Triple(angle, radiusFactor, (idx % 3 + 1) * 1.15f)
        }
    }

    LaunchedEffect(Unit) {
        launch { converge.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }
        launch { spinDeg.animateTo(0f, tween(1150, easing = FastOutSlowInEasing)) }
        delay(220)
        launch { ringDraw.animateTo(1f, tween(780, easing = FastOutSlowInEasing)) }
        delay(560)
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        launch {
            lockScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        launch { shockwave.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        delay(200)
        launch { titleAlpha.animateTo(1f, tween(450, easing = LinearEasing)) }
        launch { titleOffsetY.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
        delay(780)
        exitAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF0E1102), StudioBlack, StudioBlack)
                )
            )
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
            Canvas(modifier = Modifier.size(196.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.34f
                val innerR = outerR * 0.62f
                val c = converge.value
                val drawP = ringDraw.value
                val lk = lockScale.value
                val sw = shockwave.value

                // 1) Center Electrolyte Volt aura
                if (drawP > 0.1f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(VoltLemon.copy(alpha = 0.28f * drawP), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = outerR * 1.48f
                        ),
                        radius = outerR * 1.48f,
                        center = Offset(cx, cy)
                    )
                }

                // 2) Expanding lock shockwave ring
                if (sw in 0.01f..0.99f) {
                    drawCircle(
                        color = VoltLemon.copy(alpha = (1f - sw) * 0.55f),
                        radius = outerR * (0.7f + sw * 0.95f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (3.5f * (1f - sw)).dp.toPx())
                    )
                }

                // 3) Converging orbital light streaks
                val pAlpha = (1f - c * 0.88f).coerceIn(0f, 1f)
                if (pAlpha > 0.02f) {
                    particles.forEachIndexed { idx, (baseA, radF, dotR) ->
                        val dir = if (idx % 2 == 0) 1f else -1f
                        val a = baseA + c * 1.45f * dir
                        val dist = outerR * (2.05f * radF) * (1f - c * 0.90f)
                        val px = cx + cos(a) * dist
                        val py = cy + sin(a) * dist
                        val tailDist = dist + 14f * (1f - c)
                        val tx = cx + cos(a - 0.12f * dir) * tailDist
                        val ty = cy + sin(a - 0.12f * dir) * tailDist
                        val col = if (idx % 3 == 0) VoltLemon else StudioWhite
                        drawLine(col.copy(alpha = pAlpha * 0.45f), Offset(tx, ty), Offset(px, py), strokeWidth = dotR.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(col.copy(alpha = pAlpha * 0.85f), dotR.dp.toPx(), Offset(px, py))
                    }
                }

                // 4) Rotating 4-quadrant precision optical aperture arcs (matching new icon!)
                if (drawP > 0.02f) {
                    rotate(degrees = spinDeg.value, pivot = Offset(cx, cy)) {
                        val arcStroke = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
                        val sweep = 58f * drawP
                        for (k in 0 until 4) {
                            drawArc(
                                color = StudioWhite.copy(alpha = 0.95f * drawP),
                                startAngle = k * 90f + 16f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(cx - outerR, cy - outerR),
                                size = Size(outerR * 2, outerR * 2),
                                style = arcStroke
                            )
                        }
                        // Subtle inner architectural ring
                        drawCircle(
                            color = StudioWhite.copy(alpha = 0.24f * drawP),
                            radius = innerR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.3.dp.toPx())
                        )
                    }
                }

                // 5) 4 Volt Lemon cardinal lock ticks snapping inward
                if (drawP > 0.25f) {
                    val tProg = ((drawP - 0.25f) / 0.75f).coerceIn(0f, 1f)
                    val pushOut = (1f - tProg) * 18f
                    for (k in 0 until 4) {
                        val a = (-PI / 2.0 + k * (PI / 2.0)).toFloat()
                        val r1 = outerR * 1.14f + pushOut
                        val r2 = innerR * 0.88f + pushOut * 0.5f
                        drawLine(
                            color = VoltLemon.copy(alpha = tProg),
                            start = Offset(cx + cos(a) * r1, cy + sin(a) * r1),
                            end = Offset(cx + cos(a) * r2, cy + sin(a) * r2),
                            strokeWidth = 3.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 6) Center glowing Volt Lemon diamond + white optical glint
                if (drawP > 0.35f) {
                    val dR = outerR * 0.32f * lk.coerceIn(0f, 1.25f)
                    val diamond = Path().apply {
                        moveTo(cx, cy - dR)
                        lineTo(cx + dR * 0.86f, cy)
                        lineTo(cx, cy + dR)
                        lineTo(cx - dR * 0.86f, cy)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        brush = Brush.verticalGradient(listOf(VoltLemonBright, VoltLemon), cy - dR, cy + dR)
                    )
                    drawCircle(StudioWhite, radius = dR * 0.21f, center = Offset(cx, cy))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                }
            ) {
                Text(
                    text = "ODAK",
                    color = StudioWhite,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 9.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(VoltLemonSurface, CircleShape)
                        .border(1.dp, VoltLemonBorder, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).background(VoltLemon, CircleShape))
                    Text(
                        text = "SAYIN STUDIO",
                        color = VoltLemon,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.8.sp
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        color = StudioSilver,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
