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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.engine.AmbientChannel
import com.salyasumukogullari.odakcpt.engine.AmbientSoundMixer
import com.salyasumukogullari.odakcpt.ui.theme.StudioBlack
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorder
import com.salyasumukogullari.odakcpt.ui.theme.StudioMuted
import com.salyasumukogullari.odakcpt.ui.theme.StudioSilver
import com.salyasumukogullari.odakcpt.ui.theme.StudioSurface
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite
import kotlinx.coroutines.delay

/**
 * Odak v2.0.0 — "Odaklan" Zaman Körlüğü & Duyusal Regülasyon Alanı:
 * - Eriyen görsel dairesel zamanlayıcı (10 / 15 / 25 / 45 dk + 5 dk mola)
 * - 4 kanallı çevrimdışı Ses Mikseri (Kahverengi / Pembe / Beyaz gürültü + Hafif Yağmur)
 * - 60 saniyelik kutu nefes (4-4-4-4) sakinleşme kartı
 */
@Composable
fun FocusZoneScreen(
    mixer: AmbientSoundMixer,
    adhdStorage: AdhdSuiteStorage
) {
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var breathingMode by remember { mutableStateOf(false) }

    var brownVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.BROWN_NOISE)) }
    var pinkVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.PINK_NOISE)) }
    var whiteVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.WHITE_NOISE)) }
    var rainVol by remember { mutableFloatStateOf(mixer.getVolume(AmbientChannel.SOFT_RAIN)) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (running && remainingSeconds == 0) {
            running = false
            adhdStorage.markFocusDayCompleted()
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
        breathCycle < 0.25f -> 0.55f + (breathCycle / 0.25f) * 0.40f
        breathCycle < 0.50f -> 0.95f
        breathCycle < 0.75f -> 0.95f - ((breathCycle - 0.50f) / 0.25f) * 0.40f
        else -> 0.55f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("ODAKLAN", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                Text("Zamanı gör, gürültüyü dengele.", color = StudioMuted, fontSize = 11.5.sp)
            }
            OutlinedButton(
                onClick = { breathingMode = !breathingMode },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(if (breathingMode) "Zamanlayıcı" else "Nefes Modu", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Visual melting timer OR 60s Calm Breathing Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(20.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
                .padding(vertical = 24.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (breathingMode) {
                Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = (size.minDimension / 2f) * breathScale
                        drawCircle(color = Color.White.copy(alpha = 0.14f), radius = size.minDimension / 2f - 6f)
                        drawCircle(color = Color.White.copy(alpha = 0.90f), radius = r, style = Stroke(width = 3.dp.toPx()))
                    }
                    Text(breathLabel, color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
                Text("Aşırı uyarılma anında 4–5 tur kutu nefes zihni sakinleştirir.", color = StudioSilver, fontSize = 11.5.sp)
            } else {
                Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 10.dp.toPx()
                        val d = size.minDimension - stroke
                        drawArc(
                            color = Color.White.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(d, d),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(d, d),
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = String.format(java.util.Locale.US, "%02d:%02d", mins, secs),
                        color = StudioWhite,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 25, 45).forEach { m ->
                        val sel = totalSeconds == m * 60
                        OutlinedButton(
                            onClick = { running = false; totalSeconds = m * 60; remainingSeconds = m * 60 },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("${m}d", color = if (sel) StudioWhite else StudioMuted, fontSize = 11.5.sp, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { running = !running },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                    ) { Text(if (running) "Duraklat" else "Başlat", fontWeight = FontWeight.Black) }
                    OutlinedButton(
                        onClick = { running = false; remainingSeconds = totalSeconds },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Sıfırla", color = StudioWhite) }
                }
            }
        }

        // 4-channel Ambient Focus Sound Mixer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ÇEVRİMDIŞI SES MİKSERİ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                OutlinedButton(
                    onClick = {
                        mixer.stopAll()
                        brownVol = 0f; pinkVol = 0f; whiteVol = 0f; rainVol = 0f
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) { Text("Sustur", color = StudioSilver, fontSize = 11.sp) }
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
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = StudioSilver, fontSize = 12.sp)
            Text("%${(vol * 100).toInt()}", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = vol, onValueChange = onChange)
    }
}
