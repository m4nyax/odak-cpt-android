package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.engine.AmbientChannel
import com.salyasumukogullari.odakcpt.engine.AmbientSoundMixer
import com.salyasumukogullari.odakcpt.ui.components.OdakCard
import com.salyasumukogullari.odakcpt.ui.components.OdakPillChip
import com.salyasumukogullari.odakcpt.ui.components.OdakPrimaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSecondaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSectionLabel
import com.salyasumukogullari.odakcpt.ui.components.odakSliderColors
import com.salyasumukogullari.odakcpt.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Odak v2.1.0 — SAYIN STUDIO "Odaklan" Zaman Körlüğü & Duyusal Regülasyon Alanı.
 */
@Composable
fun FocusZoneScreen(
    mixer: AmbientSoundMixer,
    adhdStorage: AdhdSuiteStorage,
    onPlayChime: () -> Unit = {}
) {
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var breathingMode by remember { mutableStateOf(false) }
    var pomodoroAuto by remember { mutableStateOf(false) }
    var pomodoroRound by remember { mutableIntStateOf(1) }
    var isBreakPhase by remember { mutableStateOf(false) }
    var weeklyMinutes by remember { mutableIntStateOf(adhdStorage.getWeeklyFocusMinutes()) }

    var brownVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.BROWN_NOISE)) }
    var pinkVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.PINK_NOISE)) }
    var whiteVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.WHITE_NOISE)) }
    var rainVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.SOFT_RAIN)) }

    LaunchedEffect(running, isBreakPhase, pomodoroRound) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (running && remainingSeconds == 0) {
            onPlayChime()
            if (!isBreakPhase) {
                val minsEarned = (totalSeconds / 60).coerceAtLeast(1)
                adhdStorage.addFocusMinutes(minsEarned)
                weeklyMinutes = adhdStorage.getWeeklyFocusMinutes()
            }
            if (pomodoroAuto) {
                if (!isBreakPhase) {
                    isBreakPhase = true
                    val breakMin = if (pomodoroRound % 4 == 0) 15 else 5
                    totalSeconds = breakMin * 60
                    remainingSeconds = breakMin * 60
                } else {
                    isBreakPhase = false
                    pomodoroRound = (pomodoroRound % 4) + 1
                    totalSeconds = 25 * 60
                    remainingSeconds = 25 * 60
                }
            } else {
                running = false
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val fraction = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    val inf = rememberInfiniteTransition(label = "breath_inf")
    val breathCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
        label = "breath_cycle"
    )
    val breathLabel = when {
        breathCycle < 0.25f -> "NEFES AL (4 sn)"
        breathCycle < 0.50f -> "TUT (4 sn)"
        breathCycle < 0.75f -> "VER (4 sn)"
        else -> "BEKLE (4 sn)"
    }
    val breathScale = when {
        breathCycle < 0.25f -> 0.54f + (breathCycle / 0.25f) * 0.40f
        breathCycle < 0.50f -> 0.94f
        breathCycle < 0.75f -> 0.94f - ((breathCycle - 0.50f) / 0.25f) * 0.40f
        else -> 0.54f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("SAYIN STUDIO • ODAK", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("ODAKLAN", color = StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
            }
            OdakPillChip(if (breathingMode) "Zamanlayıcı" else "Nefes Modu", breathingMode, { breathingMode = !breathingMode })
        }

        // Visual Melting Timer OR 4-4-4-4 Breathing Card
        OdakCard(padding = 22.dp, spacing = 16.dp) {
            if (breathingMode) {
                OdakSectionLabel("4-4-4-4 KUTU NEFESİ", trailing = "AKTİF")
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(204.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxR = size.minDimension / 2f - 6f
                            val r = maxR * breathScale
                            drawCircle(color = VoltLemon.copy(alpha = 0.08f), radius = maxR)
                            drawCircle(color = VoltLemon.copy(alpha = 0.18f), radius = r)
                            drawCircle(color = VoltLemon, radius = r, style = Stroke(width = 3.5.dp.toPx()))
                        }
                        Text(breathLabel, color = VoltLemon, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                }
                Text(
                    "Aşırı uyarılma anında 4–5 tur kutu nefesi zihni hızla sakinleştirir.",
                    color = StudioSilver,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val phaseBadge = when {
                    pomodoroAuto && isBreakPhase -> "MOLA • TUR $pomodoroRound/4"
                    pomodoroAuto -> "POMODORO • TUR $pomodoroRound/4"
                    running -> "ÇALIŞIYOR"
                    else -> "BU HAFTA $weeklyMinutes DK"
                }
                OdakSectionLabel("GÖRSEL ZAMANLAYICI", trailing = phaseBadge)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Otomatik Pomodoro (25/5/15 dk)", color = StudioSilver, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    OdakPillChip(
                        label = if (pomodoroAuto) "Açık" else "Kapalı",
                        selected = pomodoroAuto,
                        onClick = {
                            pomodoroAuto = !pomodoroAuto
                            isBreakPhase = false
                            pomodoroRound = 1
                            if (pomodoroAuto) {
                                running = false; totalSeconds = 25 * 60; remainingSeconds = 25 * 60
                            }
                        }
                    )
                }
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(204.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 11.dp.toPx()
                            val d = size.minDimension - stroke
                            drawArc(
                                color = StudioSurfaceAlt,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(d, d),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = VoltLemon,
                                startAngle = -90f,
                                sweepAngle = 360f * fraction,
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(d, d),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", mins, secs),
                            color = StudioWhite,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5, 10, 15, 25, 45).forEach { m ->
                        OdakPillChip(
                            label = "${m}d",
                            selected = totalSeconds == m * 60,
                            onClick = { running = false; totalSeconds = m * 60; remainingSeconds = m * 60 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OdakPrimaryButton(
                        text = if (running) "Duraklat" else "Başlat",
                        onClick = { running = !running },
                        modifier = Modifier.weight(1.4f),
                        height = 46.dp
                    )
                    OdakSecondaryButton(
                        text = "Sıfırla",
                        onClick = { running = false; remainingSeconds = totalSeconds },
                        modifier = Modifier.weight(0.9f),
                        height = 46.dp
                    )
                }
            }
        }

        // 4-Channel Ambient Sound Mixer
        OdakCard(padding = 16.dp, spacing = 10.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OdakSectionLabel("ÇEVRİMDIŞI SES MİKSERİ")
                OdakSecondaryButton(
                    text = "Sustur",
                    height = 32.dp,
                    onClick = {
                        mixer.stopAll()
                        brownVol = 0f; pinkVol = 0f; whiteVol = 0f; rainVol = 0f
                    }
                )
            }
            AmbientMixRow("Kahverengi Gürültü", brownVol) { brownVol = it; mixer.setVolume(AmbientChannel.BROWN_NOISE, it) }
            AmbientMixRow("Pembe Gürültü", pinkVol) { pinkVol = it; mixer.setVolume(AmbientChannel.PINK_NOISE, it) }
            AmbientMixRow("Beyaz Gürültü", whiteVol) { whiteVol = it; mixer.setVolume(AmbientChannel.WHITE_NOISE, it) }
            AmbientMixRow("Hafif Yağmur", rainVol) { rainVol = it; mixer.setVolume(AmbientChannel.SOFT_RAIN, it) }
        }
    }
}

@Composable
private fun AmbientMixRow(label: String, vol: Float, onChange: (Float) -> Unit) {
    val active = vol > 0.01f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) VoltLemonSurface else StudioObsidian, RoundedCornerShape(12.dp))
            .border(1.dp, if (active) VoltLemonBorder else StudioBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = if (active) VoltLemon else StudioSilver, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("%${(vol * 100).toInt()}", color = if (active) VoltLemon else StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
        }
        Slider(value = vol, onValueChange = onChange, colors = odakSliderColors())
    }
}
