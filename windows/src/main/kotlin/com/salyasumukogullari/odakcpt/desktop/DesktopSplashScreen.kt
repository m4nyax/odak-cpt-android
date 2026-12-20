package com.salyasumukogullari.odakcpt.desktop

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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DesktopSplashScreen(onFinished: () -> Unit) {
    val converge = remember { Animatable(0f) }
    val crystalDraw = remember { Animatable(0f) }
    val corePulse = remember { Animatable(1f) }
    val titleAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    val particles = remember {
        List(24) { idx ->
            Triple((idx * 2.3999632).toFloat(), 0.55f + ((idx * 37) % 100) / 145f, (idx % 3 + 1) * 1.4f)
        }
    }

    LaunchedEffect(Unit) {
        launch { converge.animateTo(1f, tween(1050, easing = FastOutSlowInEasing)) }
        delay(360)
        launch { crystalDraw.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
        delay(740)
        launch {
            corePulse.animateTo(1.09f, tween(160, easing = FastOutSlowInEasing))
            corePulse.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
        }
        launch { titleAlpha.animateTo(1f, tween(420, easing = LinearEasing)) }
        delay(700)
        exitAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .graphicsLayer { alpha = exitAlpha.value }
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Canvas(
                modifier = Modifier.size(192.dp).graphicsLayer { scaleX = corePulse.value; scaleY = corePulse.value }
            ) {
                val cx = size.width / 2f; val cy = size.height / 2f; val r = size.minDimension * 0.36f
                val c = converge.value; val drawP = crystalDraw.value

                // Subtle Electrolyte Volt radial aura
                if (drawP > 0.2f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(VoltLemon.copy(alpha = 0.22f * drawP), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r * 1.45f
                        ),
                        radius = r * 1.45f,
                        center = Offset(cx, cy)
                    )
                }

                val pa = (1f - c * 0.85f).coerceIn(0f, 1f)
                if (pa > 0.02f) {
                    particles.forEachIndexed { idx, (angleBase, radF, sw) ->
                        val a = angleBase + c * 1.15f * (if (idx % 2 == 0) 1f else -1f)
                        val dist = r * (1.85f * radF) * (1f - c * 0.92f)
                        val col = if (idx % 3 == 0) VoltLemon else StudioWhite
                        drawCircle(col.copy(alpha = pa * 0.78f), sw.dp.toPx(), Offset(cx + cos(a) * dist, cy + sin(a) * dist))
                    }
                }

                if (drawP > 0f) {
                    drawCircle(VoltLemon.copy(alpha = 0.16f * drawP), r * 1.18f, Offset(cx, cy), style = Stroke(1.dp.toPx()))
                    val sides = 12; val outer = Path(); val inner = Path(); val innerR = r * 0.56f
                    val maxStep = sides * drawP
                    for (i in 0..sides) {
                        val a = (-PI / 2.0 + i * (2.0 * PI / sides)).toFloat()
                        if (i == 0) { outer.moveTo(cx + cos(a) * r, cy + sin(a) * r); inner.moveTo(cx + cos(a) * innerR, cy + sin(a) * innerR) }
                        else if (i <= maxStep) { outer.lineTo(cx + cos(a) * r, cy + sin(a) * r); inner.lineTo(cx + cos(a) * innerR, cy + sin(a) * innerR) }
                    }
                    if (drawP > 0.98f) { outer.close(); inner.close() }
                    drawPath(outer, StudioWhite, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(inner, VoltLemon.copy(alpha = 0.55f * drawP), style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                    val rayAlpha = ((drawP - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    if (rayAlpha > 0f) {
                        for (k in 0 until 4) {
                            val a = (-PI / 2.0 + k * (PI / 2.0)).toFloat()
                            drawLine(
                                VoltLemon.copy(alpha = rayAlpha * 0.9f),
                                Offset(cx + cos(a) * (r * 0.95f), cy + sin(a) * (r * 0.95f)),
                                Offset(cx + cos(a) * (r * 0.32f), cy + sin(a) * (r * 0.32f)),
                                1.9.dp.toPx(),
                                StrokeCap.Round
                            )
                        }
                    }

                    val dR = r * 0.22f * drawP
                    val d = Path().apply { moveTo(cx, cy - dR); lineTo(cx + dR * 0.78f, cy); lineTo(cx, cy + dR); lineTo(cx - dR * 0.78f, cy); close() }
                    drawPath(d, VoltLemon.copy(alpha = drawP))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("ODAK", color = StudioWhite, fontSize = 32.sp, fontWeight = FontWeight.Black, letterSpacing = 8.sp, modifier = Modifier.graphicsLayer { alpha = titleAlpha.value })
            Spacer(Modifier.height(6.dp))
            Text("SAYIN STUDIO", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.4.sp, modifier = Modifier.graphicsLayer { alpha = titleAlpha.value * 0.92f })
        }
    }
}
