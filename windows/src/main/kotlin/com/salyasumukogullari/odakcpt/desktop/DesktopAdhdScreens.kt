package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DesktopTodayScreen(
    onOpenFocus: () -> Unit,
    onOpenTest: () -> Unit,
    onOpenTrends: () -> Unit,
    onOpenDistractorLab: () -> Unit
) {
    var checkIn by remember { mutableStateOf(DesktopAdhdStorage.getTodayCheckIn()) }
    var dumps by remember { mutableStateOf(DesktopAdhdStorage.listBrainDumps()) }
    var tasks by remember { mutableStateOf(DesktopAdhdStorage.listTasks()) }
    var weeklyDays by remember { mutableIntStateOf(DesktopAdhdStorage.getWeeklyFocusCount()) }

    var dumpDraft by remember { mutableStateOf("") }
    var taskTitleDraft by remember { mutableStateOf("") }
    var step1Draft by remember { mutableStateOf("") }
    var step2Draft by remember { mutableStateOf("") }
    var step3Draft by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("BUGÜN", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("Esnek haftalık ritim: $weeklyDays / 7 gün aktif • Hızlı not için Ctrl+B", color = StudioMuted, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenFocus, shape = RoundedCornerShape(10.dp)) {
                        Text("Odaklan", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenDistractorLab, shape = RoundedCornerShape(10.dp)) {
                        Text("Çeldirici Lab", color = StudioSilver, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onOpenTest,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                    ) {
                        Text("d-CPT Testi", fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // Two-column desktop layout: Check-in + Brain Dump | Micro-Step Task Breaker
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // LEFT COLUMN
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // 10s Check-in card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("10 SANİYELİK DURUM KONTROLÜ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Uyku: ${String.format(Locale.US, "%.1f", checkIn.sleepHours)} saat", color = StudioSilver, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                            Slider(
                                value = checkIn.sleepHours,
                                valueRange = 2f..12f,
                                onValueChange = {
                                    checkIn = checkIn.copy(sleepHours = it)
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Kafein: ${checkIn.caffeineCups} fincan", color = StudioSilver, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = {
                                    checkIn = checkIn.copy(caffeineCups = (checkIn.caffeineCups - 1).coerceAtLeast(0))
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                }, shape = RoundedCornerShape(8.dp)) { Text("-", color = StudioWhite) }
                                OutlinedButton(onClick = {
                                    checkIn = checkIn.copy(caffeineCups = (checkIn.caffeineCups + 1).coerceAtMost(12))
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                }, shape = RoundedCornerShape(8.dp)) { Text("+", color = StudioWhite) }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Stres (1–5)", color = StudioSilver, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { lvl ->
                                    val sel = checkIn.stressLevel == lvl
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(if (sel) StudioWhite else StudioSurfaceAlt, RoundedCornerShape(8.dp))
                                            .border(1.dp, if (sel) StudioWhite else StudioBorder, RoundedCornerShape(8.dp))
                                            .clickable {
                                                checkIn = checkIn.copy(stressLevel = lvl)
                                                DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enerji (1–5)", color = StudioSilver, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { lvl ->
                                    val sel = checkIn.energyLevel == lvl
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(if (sel) StudioWhite else StudioSurfaceAlt, RoundedCornerShape(8.dp))
                                            .border(1.dp, if (sel) StudioWhite else StudioBorder, RoundedCornerShape(8.dp))
                                            .clickable {
                                                checkIn = checkIn.copy(energyLevel = lvl)
                                                DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                DesktopAdhdStorage.markFocusDayCompleted()
                                weeklyDays = DesktopAdhdStorage.getWeeklyFocusCount()
                            }, shape = RoundedCornerShape(8.dp)) {
                                Text("Bugünü Tamamlandı İşaretle", color = StudioWhite, fontSize = 11.5.sp)
                            }
                            TextButton(onClick = onOpenTrends) {
                                Text("Trend Grafiği →", color = StudioSilver, fontSize = 11.5.sp)
                            }
                        }
                    }

                    // Brain Dump card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("AKIL BOŞALTMA (BRAIN DUMP • CTRL+B)", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = dumpDraft,
                                onValueChange = { dumpDraft = it },
                                label = { Text("Aklından geçeni hemen park et") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    DesktopAdhdStorage.addBrainDump(dumpDraft)
                                    dumpDraft = ""
                                    dumps = DesktopAdhdStorage.listBrainDumps()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                            ) { Text("Ekle", fontWeight = FontWeight.Black) }
                        }
                        if (dumps.isEmpty()) {
                            Text("Henüz park edilmiş not yok.", color = StudioMuted, fontSize = 12.sp)
                        } else {
                            dumps.take(8).forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StudioSurfaceAlt, RoundedCornerShape(10.dp))
                                        .clickable {
                                            DesktopAdhdStorage.toggleBrainDump(item.id)
                                            dumps = DesktopAdhdStorage.listBrainDumps()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = (if (item.done) "✓ " else "○ ") + item.text,
                                        color = if (item.done) StudioMuted else StudioWhite,
                                        fontSize = 12.5.sp,
                                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = {
                                        DesktopAdhdStorage.deleteBrainDump(item.id)
                                        dumps = DesktopAdhdStorage.listBrainDumps()
                                    }) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                                }
                            }
                        }
                    }
                }

                // RIGHT COLUMN: Micro-step task breaker
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("MİKRO ADIM GÖREV PARÇALAYICI", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text("Büyük işi ertelemek yerine 3 küçük adıma böl.", color = StudioSilver, fontSize = 12.sp)
                        OutlinedTextField(
                            value = taskTitleDraft,
                            onValueChange = { taskTitleDraft = it },
                            label = { Text("Ana Görev (örn: Sunumu hazırla)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(value = step1Draft, onValueChange = { step1Draft = it }, label = { Text("1. Adım (2 dk'lık başlangıç)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = step2Draft, onValueChange = { step2Draft = it }, label = { Text("2. Adım (küçük parça)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = step3Draft, onValueChange = { step3Draft = it }, label = { Text("3. Adım (tamamlama)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                DesktopAdhdStorage.addTaskWithSteps(taskTitleDraft, listOf(step1Draft, step2Draft, step3Draft))
                                taskTitleDraft = ""; step1Draft = ""; step2Draft = ""; step3Draft = ""
                                tasks = DesktopAdhdStorage.listTasks()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                        ) { Text("Görevi Parçala ve Kaydet", fontWeight = FontWeight.Black) }

                        if (tasks.isEmpty()) {
                            Text("Henüz parçalanmış görev yok.", color = StudioMuted, fontSize = 12.sp)
                        } else {
                            tasks.forEach { task ->
                                val doneCnt = task.steps.count { it.done }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StudioSurfaceAlt, RoundedCornerShape(12.dp))
                                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${task.title} ($doneCnt/${task.steps.size})", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        TextButton(onClick = {
                                            DesktopAdhdStorage.deleteTask(task.id)
                                            tasks = DesktopAdhdStorage.listTasks()
                                        }) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                                    }
                                    LinearProgressIndicator(
                                        progress = { if (task.steps.isEmpty()) 0f else doneCnt.toFloat() / task.steps.size },
                                        modifier = Modifier.fillMaxWidth().height(4.dp),
                                        color = StudioWhite,
                                        trackColor = StudioBorder
                                    )
                                    task.steps.forEach { s ->
                                        Text(
                                            text = (if (s.done) "✓ " else "○ ") + s.text,
                                            color = if (s.done) StudioMuted else StudioSilver,
                                            fontSize = 12.sp,
                                            textDecoration = if (s.done) TextDecoration.LineThrough else TextDecoration.None,
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                DesktopAdhdStorage.toggleTaskStep(task.id, s.id)
                                                tasks = DesktopAdhdStorage.listTasks()
                                            }.padding(vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopFocusZoneScreen(mixer: DesktopAmbientMixer) {
    val presets = listOf(5, 10, 15, 25, 45)
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    var volBrown by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.BROWN_NOISE)) }
    var volPink by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.PINK_NOISE)) }
    var volWhite by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.WHITE_NOISE)) }
    var volRain by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.SOFT_RAIN)) }

    var breathActive by remember { mutableStateOf(false) }
    var breathSeconds by remember { mutableIntStateOf(60) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                running = false
                DesktopAdhdStorage.markFocusDayCompleted()
            }
        }
    }

    LaunchedEffect(breathActive) {
        while (breathActive && breathSeconds > 0) {
            delay(1000L)
            breathSeconds--
            if (breathSeconds == 0) breathActive = false
        }
    }

    val frac = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60
    val breathLabel = when (((60 - breathSeconds) % 16) / 4) {
        0 -> "NEFES AL (4 sn)"
        1 -> "TUT (4 sn)"
        2 -> "YAVAŞ VER (4 sn)"
        else -> "BEKLE (4 sn)"
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("ODAKLAN", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("Zaman körlüğüne karşı görsel sayaç, 4 kanallı çevrimdışı ses mikseri ve 4-4-4-4 kutu nefesi.", color = StudioMuted, fontSize = 12.sp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Visual Timer Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(StudioSurface, RoundedCornerShape(16.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("GÖRSEL ZAMANLAYICI", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            val pad = 12.dp.toPx()
                            val sz = Size(size.width - pad * 2, size.height - pad * 2)
                            drawArc(StudioSurfaceAlt, 0f, 360f, false, Offset(pad, pad), sz, style = stroke)
                            drawArc(StudioWhite, -90f, 360f * frac, false, Offset(pad, pad), sz, style = stroke)
                        }
                        Text(String.format(Locale.US, "%02d:%02d", mm, ss), color = StudioWhite, fontSize = 36.sp, fontWeight = FontWeight.Black)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEach { min ->
                            val sel = selectedMinutes == min && !running
                            OutlinedButton(onClick = {
                                running = false
                                selectedMinutes = min
                                totalSeconds = min * 60
                                remainingSeconds = min * 60
                            }, shape = RoundedCornerShape(8.dp)) {
                                Text("${min}dk", color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal, fontSize = 11.5.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { running = !running },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                        ) { Text(if (running) "Duraklat" else "Başlat", fontWeight = FontWeight.Black) }
                        OutlinedButton(onClick = {
                            running = false
                            remainingSeconds = totalSeconds
                        }) { Text("Sıfırla", color = StudioSilver) }
                    }
                }

                // Right column: Ambient Mixer + Box Breathing
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("4 KANALLI ORTAM SESİ MİKSERİ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            TextButton(onClick = {
                                mixer.stopAll()
                                volBrown = 0f; volPink = 0f; volWhite = 0f; volRain = 0f
                            }) { Text("Hepsini Sustur", color = StudioSilver, fontSize = 11.sp) }
                        }
                        DesktopAmbientRow("Kahverengi Gürültü", volBrown) { volBrown = it; mixer.setVolume(DesktopAmbientChannel.BROWN_NOISE, it) }
                        DesktopAmbientRow("Pembe Gürültü", volPink) { volPink = it; mixer.setVolume(DesktopAmbientChannel.PINK_NOISE, it) }
                        DesktopAmbientRow("Beyaz Gürültü", volWhite) { volWhite = it; mixer.setVolume(DesktopAmbientChannel.WHITE_NOISE, it) }
                        DesktopAmbientRow("Hafif Yağmur", volRain) { volRain = it; mixer.setVolume(DesktopAmbientChannel.SOFT_RAIN, it) }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(16.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("60 SANİYELİK KUTU NEFESİ (4-4-4-4)", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text(
                            if (breathActive) "$breathLabel • ${breathSeconds} sn kaldı" else "Aşırı uyarılmada veya dağınıklıkta sinir sistemini 1 dakikada sakinleştirir.",
                            color = if (breathActive) StudioWhite else StudioSilver,
                            fontSize = 12.5.sp,
                            fontWeight = if (breathActive) FontWeight.Bold else FontWeight.Normal
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (!breathActive) { breathSeconds = 60; breathActive = true }
                                    else breathActive = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                            ) { Text(if (breathActive) "Durdur" else "Nefes Egzersizini Başlat", fontWeight = FontWeight.Black) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopDistractorLabScreen(audioEngine: DesktopAudioEngine, onBack: () -> Unit) {
    var activeKind by remember { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0.5f) }
    val inf = rememberInfiniteTransition()
    val phase by inf.animateFloat(0f, 6.28318f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart))

    LaunchedEffect(activeKind) {
        progress = 0f
        while (progress < 1f) {
            delay(24L)
            progress = (progress + 0.015f).coerceAtMost(1f)
            if (progress >= 1f) progress = 0f
        }
    }

    val kinds = listOf("Uçak + İz", "Polis Çakarı", "3 Kuş Sürüsü", "Sonar Radar", "Kayan Yıldız", "Havai Fişek")

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 980.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ÇELDİRİCİ LABORATUVARI", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("6 katmanlı görsel çeldirici ve 20 stüdyo WAV sesini test et.", color = StudioMuted, fontSize = 12.sp)
                }
                OutlinedButton(onClick = onBack) { Text("Geri Dön", color = StudioWhite) }
            }

            // Live Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(StudioSurface, RoundedCornerShape(16.dp))
                    .border(1.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
            ) {
                DesktopVisualDistractorCanvas(kindIndex = activeKind, progress = progress, phase = phase)
                Text(
                    kinds[activeKind],
                    color = StudioSilver,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                kinds.forEachIndexed { idx, label ->
                    val sel = activeKind == idx
                    OutlinedButton(onClick = { activeKind = idx }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                        Text(label, color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal, fontSize = 11.sp)
                    }
                }
            }

            Text("20 STÜDYO WAV SESİ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            val rows = DesktopAudio.entries.chunked(4)
            rows.forEach { chunk ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunk.forEach { aud ->
                        OutlinedButton(onClick = { audioEngine.play(aud) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                            Text(aud.label, color = StudioWhite, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    repeat(4 - chunk.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun DesktopTrendsScreen(records: List<DesktopSessionRecord>, onBack: () -> Unit) {
    var rangeDays by remember { mutableIntStateOf(30) } // 7, 30, 0 (All)
    val filtered = remember(records, rangeDays) {
        if (rangeDays == 0) records.reversed()
        else {
            val cutoff = System.currentTimeMillis() - rangeDays.toLong() * 24L * 3600L * 1000L
            records.filter { it.timestampEpochMs >= cutoff }.reversed()
        }
    }
    val dateFmt = remember { SimpleDateFormat("dd.MM", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("TREND VE İLERLEME ANALİZİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("Zaman içinde dikkat, zamanlama ve dürtüsellik skorlarının değişimi.", color = StudioMuted, fontSize = 12.sp)
                }
                OutlinedButton(onClick = onBack) { Text("Arşive Dön", color = StudioWhite) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "Son 7 Gün", 30 to "Son 30 Gün", 0 to "Tümü").forEach { (d, lbl) ->
                    val sel = rangeDays == d
                    OutlinedButton(onClick = { rangeDays = d }, shape = RoundedCornerShape(8.dp)) {
                        Text(lbl, color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal, fontSize = 12.sp)
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Seçili aralıkta henüz test kaydı bulunmuyor.", color = StudioMuted, fontSize = 13.sp)
                }
            } else {
                val avgAtt = filtered.map { it.attentionScore }.average()
                val avgTim = filtered.map { it.timelinessScore }.average()
                val avgImp = filtered.map { it.impulsivityScore }.average()
                val avgRt = filtered.map { it.meanRtMs }.average()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        "Ort. Dikkat" to "%${String.format(Locale.US, "%.1f", avgAtt)}",
                        "Ort. Zamanlama" to "%${String.format(Locale.US, "%.1f", avgTim)}",
                        "Ort. Dürtü Kont." to "%${String.format(Locale.US, "%.1f", avgImp)}",
                        "Ort. RT" to "${avgRt.toInt()} ms"
                    ).forEach { (lbl, valTxt) ->
                        Column(
                            modifier = Modifier.weight(1f).background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(lbl, color = StudioMuted, fontSize = 11.sp)
                            Text(valTxt, color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("DİKKAT SKORU GRAFİĞİ (${filtered.size} oturum)", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        val barCount = filtered.size.coerceAtLeast(1)
                        val gap = 12f
                        val barW = ((size.width - gap * (barCount - 1)) / barCount).coerceIn(10f, 54f)
                        filtered.forEachIndexed { idx, rec ->
                            val frac = (rec.attentionScore / 100.0).toFloat().coerceIn(0.03f, 1f)
                            val h = size.height * frac
                            val x = idx * (barW + gap)
                            drawRoundRect(
                                color = if (idx == filtered.lastIndex) StudioWhite else Color(0xFF71717A),
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(dateFmt.format(Date(filtered.first().timestampEpochMs)), color = StudioMuted, fontSize = 11.sp)
                        Text(dateFmt.format(Date(filtered.last().timestampEpochMs)), color = StudioWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopQuickBrainDumpDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Hızlı Akıl Boşaltma (Ctrl+B)", color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Aklına gelen fikri veya işi anında park et, odağını bozmadan işine devam et.", color = StudioSilver, fontSize = 12.sp)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Kısa not...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                onClick = {
                    if (draft.isNotBlank()) {
                        DesktopAdhdStorage.addBrainDump(draft)
                        onSaved()
                    }
                    onDismiss()
                }
            ) { Text("Kaydet", fontWeight = FontWeight.Black) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = StudioMuted) }
        }
    )
}


@Composable
private fun DesktopAmbientRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = StudioSilver, fontSize = 12.sp, modifier = Modifier.width(138.dp))
        Slider(value = value, onValueChange = onChange, modifier = Modifier.weight(1f))
        Text("%${(value * 100).toInt()}", color = StudioWhite, fontSize = 11.5.sp, modifier = Modifier.width(38.dp))
    }
}
