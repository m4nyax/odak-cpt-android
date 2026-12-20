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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
    onOpenTrends: () -> Unit
) {
    var checkIn by remember { mutableStateOf(DesktopAdhdStorage.getTodayCheckIn()) }
    var dumps by remember { mutableStateOf(DesktopAdhdStorage.listBrainDumps()) }
    var tasks by remember { mutableStateOf(DesktopAdhdStorage.listTasks()) }
    var weeklyDays by remember { mutableIntStateOf(DesktopAdhdStorage.getWeeklyFocusCount()) }
    val weeklyMins = remember(weeklyDays) { DesktopAdhdStorage.getWeeklyFocusMinutes() }

    var dumpDraft by remember { mutableStateOf("") }
    var taskTitleDraft by remember { mutableStateOf("") }
    var step1Draft by remember { mutableStateOf("") }
    var step2Draft by remember { mutableStateOf("") }
    var step3Draft by remember { mutableStateOf("") }
    var showTaskForm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 1080.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("BUGÜN", color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("Günlük durum kontrolü, akıl boşaltma ve mikro adım odak yönetimi • Ctrl+B Hızlı Not", color = StudioMuted, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DesktopSecondaryButton("Odaklan", onClick = onOpenFocus)
                    DesktopPrimaryButton("d-CPT Testi Aç", onClick = onOpenTest, height = 42.dp)
                }
            }

            // Weekly Rhythm Strip
            DesktopCard(highlighted = false, padding = 18.dp, spacing = 12.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        DesktopSectionLabel("ESNEK HAFTALIK ODAK RİTMİ", trailing = "$weeklyDays/7 GÜN • $weeklyMins DK")
                        Text("Zincir kırma cezası yok — her odaklandığın gün ritmini güçlendirir.", color = StudioSilver, fontSize = 11.5.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DesktopSecondaryButton("Bugünü İşaretle", accent = true, height = 36.dp, onClick = {
                            DesktopAdhdStorage.markFocusDayCompleted()
                            weeklyDays = DesktopAdhdStorage.getWeeklyFocusCount()
                        })
                        DesktopSecondaryButton("Trendler →", height = 36.dp, onClick = onOpenTrends)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..7).forEach { dayIdx ->
                        val active = dayIdx <= weeklyDays
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) VoltLemon else StudioSurfaceAlt)
                                .border(1.dp, if (active) VoltLemon else StudioBorder, RoundedCornerShape(6.dp))
                        )
                    }
                }
            }

            // Two-column desktop layout
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                // LEFT COLUMN: Check-in + Brain Dump
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    DesktopCard(padding = 20.dp, spacing = 12.dp) {
                        DesktopSectionLabel("10 SANİYELİK DURUM KONTROLÜ", trailing = "OTOMATİK KAYIT")

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Uyku: ${String.format(Locale.US, "%.1f", checkIn.sleepHours)} sa", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.width(104.dp))
                            Slider(
                                value = checkIn.sleepHours,
                                valueRange = 2f..12f,
                                onValueChange = {
                                    checkIn = checkIn.copy(sleepHours = it)
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                },
                                colors = desktopSliderColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Kafein", color = StudioSilver, fontSize = 12.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                DesktopSecondaryButton("−", height = 34.dp, onClick = {
                                    checkIn = checkIn.copy(caffeineCups = (checkIn.caffeineCups - 1).coerceAtLeast(0))
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                })
                                Text("${checkIn.caffeineCups} fincan", color = VoltLemon, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.width(68.dp), textAlign = TextAlign.Center)
                                DesktopSecondaryButton("+", height = 34.dp, onClick = {
                                    checkIn = checkIn.copy(caffeineCups = (checkIn.caffeineCups + 1).coerceAtMost(12))
                                    DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                })
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Stres (1–5)", color = StudioSilver, fontSize = 12.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { lvl ->
                                    val sel = checkIn.stressLevel == lvl
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (sel) VoltLemon else StudioObsidian)
                                            .border(1.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(9.dp))
                                            .clickable {
                                                checkIn = checkIn.copy(stressLevel = lvl)
                                                DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Enerji (1–5)", color = StudioSilver, fontSize = 12.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { lvl ->
                                    val sel = checkIn.energyLevel == lvl
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (sel) VoltLemon else StudioObsidian)
                                            .border(1.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(9.dp))
                                            .clickable {
                                                checkIn = checkIn.copy(energyLevel = lvl)
                                                DesktopAdhdStorage.saveTodayCheckIn(checkIn)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Brain Dump card
                    DesktopCard(padding = 20.dp, spacing = 12.dp) {
                        DesktopSectionLabel("AKIL BOŞALTMA (BRAIN DUMP)", trailing = "${dumps.count { !it.done }} AÇIK")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = dumpDraft,
                                onValueChange = { dumpDraft = it },
                                label = { Text("Aklından geçeni hemen park et...") },
                                singleLine = true,
                                colors = desktopTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            DesktopPrimaryButton(
                                text = "Ekle",
                                height = 52.dp,
                                onClick = {
                                    DesktopAdhdStorage.addBrainDump(dumpDraft)
                                    dumpDraft = ""
                                    dumps = DesktopAdhdStorage.listBrainDumps()
                                }
                            )
                        }
                        if (dumps.isEmpty()) {
                            Text("Henüz park edilmiş not yok. Herhangi bir ekrandan Ctrl+B ile de ekleyebilirsin.", color = StudioMuted, fontSize = 12.sp)
                        } else {
                            dumps.take(10).forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(StudioObsidian)
                                        .border(1.dp, if (item.done) StudioBorder else StudioBorderStrong, RoundedCornerShape(10.dp))
                                        .clickable {
                                            DesktopAdhdStorage.toggleBrainDump(item.id)
                                            dumps = DesktopAdhdStorage.listBrainDumps()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(if (item.done) "✓" else "○", color = if (item.done) VoltLemon else StudioMuted, fontWeight = FontWeight.Black)
                                        Text(
                                            text = item.text,
                                            color = if (item.done) StudioMuted else StudioWhite,
                                            fontSize = 12.5.sp,
                                            textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                    }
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    DesktopCard(padding = 20.dp, spacing = 12.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                DesktopSectionLabel("MİKRO ADIM GÖREV PARÇALAYICI", trailing = "${tasks.size} GÖREV")
                                Spacer(Modifier.height(2.dp))
                                Text("Büyük işi ertelemek yerine küçük adımlara böl.", color = StudioSilver, fontSize = 12.sp)
                            }
                            DesktopSecondaryButton(
                                text = if (showTaskForm) "Kapat" else "+ Yeni Görev",
                                accent = !showTaskForm,
                                height = 36.dp,
                                onClick = { showTaskForm = !showTaskForm }
                            )
                        }

                        if (showTaskForm || tasks.isEmpty()) {
                            OutlinedTextField(
                                value = taskTitleDraft,
                                onValueChange = { taskTitleDraft = it },
                                label = { Text("Ana Görev (örn: Sunumu hazırla)") },
                                singleLine = true,
                                colors = desktopTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(value = step1Draft, onValueChange = { step1Draft = it }, label = { Text("1. Adım (2 dk'lık başlangıç — boşsa otomatik)") }, singleLine = true, colors = desktopTextFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = step2Draft, onValueChange = { step2Draft = it }, label = { Text("2. Adım (küçük parça)") }, singleLine = true, colors = desktopTextFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = step3Draft, onValueChange = { step3Draft = it }, label = { Text("3. Adım (tamamlama)") }, singleLine = true, colors = desktopTextFieldColors(), modifier = Modifier.fillMaxWidth())
                            DesktopPrimaryButton(
                                text = "Görevi Parçala ve Kaydet",
                                modifier = Modifier.fillMaxWidth(),
                                height = 44.dp,
                                enabled = taskTitleDraft.isNotBlank(),
                                onClick = {
                                    DesktopAdhdStorage.addTaskWithSteps(taskTitleDraft, listOf(step1Draft, step2Draft, step3Draft))
                                    taskTitleDraft = ""; step1Draft = ""; step2Draft = ""; step3Draft = ""
                                    showTaskForm = false
                                    tasks = DesktopAdhdStorage.listTasks()
                                }
                            )
                        }

                        if (tasks.isEmpty()) {
                            Text("İlk büyük görevini yukarıdan 3 mikro adıma bölerek başlayabilirsin.", color = StudioMuted, fontSize = 12.sp)
                        } else {
                            tasks.forEach { task ->
                                val doneCnt = task.steps.count { it.done }
                                val completed = task.steps.isNotEmpty() && doneCnt == task.steps.size
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (completed) VoltLemonSurface else StudioObsidian, RoundedCornerShape(14.dp))
                                        .border(1.dp, if (completed) VoltLemonBorder else StudioBorder, RoundedCornerShape(14.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${task.title} ($doneCnt/${task.steps.size})", color = if (completed) VoltLemon else StudioWhite, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                        TextButton(onClick = {
                                            DesktopAdhdStorage.deleteTask(task.id)
                                            tasks = DesktopAdhdStorage.listTasks()
                                        }) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                                    }
                                    LinearProgressIndicator(
                                        progress = { if (task.steps.isEmpty()) 0f else doneCnt.toFloat() / task.steps.size },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                                        color = VoltLemon,
                                        trackColor = StudioSurfaceAlt
                                    )
                                    task.steps.forEach { s ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    DesktopAdhdStorage.toggleTaskStep(task.id, s.id)
                                                    tasks = DesktopAdhdStorage.listTasks()
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(if (s.done) "✓" else "○", color = if (s.done) VoltLemon else StudioMuted, fontWeight = FontWeight.Black)
                                            Text(
                                                text = s.text,
                                                color = if (s.done) StudioMuted else StudioSilver,
                                                fontSize = 12.5.sp,
                                                textDecoration = if (s.done) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Check-In ↔ d-CPT Performance Correlation Insights (100% offline)
                val checkIns = remember { DesktopAdhdStorage.getAllCheckIns() }
                val dayFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
                val paired = remember(records, checkIns) {
                    records.mapNotNull { rec ->
                        val ci = checkIns[dayFmt.format(Date(rec.timestampEpochMs))]
                        if (ci != null) rec to ci else null
                    }
                }
                DesktopCard(highlighted = paired.size >= 2, padding = 22.dp, spacing = 10.dp) {
                    DesktopSectionLabel("YAŞAM & PERFORMANS KORELASYON İÇGÖRÜLERİ (%100 YEREL)", trailing = "${paired.size} EŞLEŞME")
                    if (paired.size < 2) {
                        Text(
                            "Bugün sekmesinde uyku, kafein ve stres durumunu kaydedip farklı günlerde test yaptıkça kişisel odak korelasyonların burada otomatik hesaplanır.",
                            color = StudioSilver,
                            fontSize = 12.sp
                        )
                    } else {
                        val goodSleep = paired.filter { it.second.sleepHours >= 7f }
                        val lowSleep = paired.filter { it.second.sleepHours < 7f }
                        if (goodSleep.isNotEmpty() && lowSleep.isNotEmpty()) {
                            val attDiff = goodSleep.map { it.first.attentionScore }.average() - lowSleep.map { it.first.attentionScore }.average()
                            val rtDiff = lowSleep.map { it.first.meanRtMs }.average() - goodSleep.map { it.first.meanRtMs }.average()
                            Text(
                                "• Uyku Etkisi (≥7 sa vs <7 sa): Dikkat ${String.format(Locale.US, "%+.1f", attDiff)} puan • Tepki Hızı ${String.format(Locale.US, "%+.0f", rtDiff)} ms fark.",
                                color = StudioWhite,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val lowStress = paired.filter { it.second.stressLevel <= 2 }
                        val highStress = paired.filter { it.second.stressLevel >= 3 }
                        if (lowStress.isNotEmpty() && highStress.isNotEmpty()) {
                            val impDiff = lowStress.map { it.first.impulsivityScore }.average() - highStress.map { it.first.impulsivityScore }.average()
                            Text(
                                "• Stres Etkisi (1–2 vs 3–5): Dürtü kontrolü ${String.format(Locale.US, "%+.1f", impDiff)} puan farklı.",
                                color = StudioSilver,
                                fontSize = 12.sp
                            )
                        }
                        val avgSleep = paired.map { it.second.sleepHours }.average()
                        val avgCaf = paired.map { it.second.caffeineCups }.average()
                        Text(
                            "• Eşleşen Gün Ortalaması: ${String.format(Locale.US, "%.1f", avgSleep)} saat uyku • ${String.format(Locale.US, "%.1f", avgCaf)} fincan kafein.",
                            color = VoltLemon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopFocusZoneScreen(
    mixer: DesktopAmbientMixer,
    onPlayChime: () -> Unit = {},
    onAmbientStateChanged: (Boolean) -> Unit = {}
) {
    val presets = listOf(5, 10, 15, 25, 45)
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var totalSeconds by remember { mutableIntStateOf(25 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var pomodoroAuto by remember { mutableStateOf(false) }
    var pomodoroRound by remember { mutableIntStateOf(1) }
    var isBreakPhase by remember { mutableStateOf(false) }
    var weeklyMinutes by remember { mutableIntStateOf(DesktopAdhdStorage.getWeeklyFocusMinutes()) }

    var volBrown by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.BROWN_NOISE)) }
    var volPink by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.PINK_NOISE)) }
    var volWhite by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.WHITE_NOISE)) }
    var volRain by remember { mutableFloatStateOf(mixer.getVolume(DesktopAmbientChannel.SOFT_RAIN)) }

    var breathActive by remember { mutableStateOf(false) }

    fun notifyAmbient() {
        onAmbientStateChanged(volBrown > 0.01f || volPink > 0.01f || volWhite > 0.01f || volRain > 0.01f)
    }

    LaunchedEffect(running, isBreakPhase, pomodoroRound) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                onPlayChime()
                if (!isBreakPhase) {
                    DesktopAdhdStorage.addFocusMinutes((totalSeconds / 60).coerceAtLeast(1))
                    weeklyMinutes = DesktopAdhdStorage.getWeeklyFocusMinutes()
                }
                if (pomodoroAuto) {
                    if (!isBreakPhase) {
                        isBreakPhase = true
                        val breakMin = if (pomodoroRound % 4 == 0) 15 else 5
                        selectedMinutes = breakMin
                        totalSeconds = breakMin * 60
                        remainingSeconds = breakMin * 60
                    } else {
                        isBreakPhase = false
                        pomodoroRound = (pomodoroRound % 4) + 1
                        selectedMinutes = 25
                        totalSeconds = 25 * 60
                        remainingSeconds = 25 * 60
                    }
                } else {
                    running = false
                }
            }
        }
    }

    val inf = rememberInfiniteTransition()
    val breathCycle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart)
    )
    val breathLabel = when {
        breathCycle < 0.25f -> "NEFES AL (4 sn)"
        breathCycle < 0.50f -> "TUT (4 sn)"
        breathCycle < 0.75f -> "YAVAŞ VER (4 sn)"
        else -> "BEKLE (4 sn)"
    }
    val breathScale = when {
        breathCycle < 0.25f -> 0.52f + (breathCycle / 0.25f) * 0.42f
        breathCycle < 0.50f -> 0.94f
        breathCycle < 0.75f -> 0.94f - ((breathCycle - 0.50f) / 0.25f) * 0.42f
        else -> 0.52f
    }

    val frac = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 1060.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ODAKLAN", color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("Zaman körlüğüne karşı eriyen görsel sayaç, 4 kanallı ses mikseri ve 4-4-4-4 kutu nefesi.", color = StudioMuted, fontSize = 12.sp)
                }
                DesktopPillChip(if (breathActive) "Zamanlayıcıya Geç" else "Kutu Nefesi Modu", breathActive, { breathActive = !breathActive })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                // LEFT: Visual Melting Timer OR Animated Breathing Circle
                DesktopCard(modifier = Modifier.weight(1f), padding = 26.dp, spacing = 18.dp) {
                    if (breathActive) {
                        DesktopSectionLabel("4-4-4-4 KUTU NEFESİ", trailing = "AKTİF")
                        Box(modifier = Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(230.dp)) {
                                val maxR = size.minDimension / 2f - 8f
                                val r = maxR * breathScale
                                drawCircle(VoltLemon.copy(alpha = 0.08f), radius = maxR)
                                drawCircle(VoltLemon.copy(alpha = 0.18f), radius = r)
                                drawCircle(VoltLemon, radius = r, style = Stroke(width = 4.dp.toPx()))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(breathLabel, color = VoltLemon, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                                Text("Sakin & ritmik", color = StudioSilver, fontSize = 11.sp)
                            }
                        }
                        Text(
                            "Aşırı uyarılmada veya dağınıklıkta 4–5 tur kutu nefesi sinir sistemini hızla dengeler.",
                            color = StudioSilver,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        val timerStatus = when {
                            pomodoroAuto && isBreakPhase -> "MOLA • TUR $pomodoroRound/4"
                            pomodoroAuto -> "POMODORO • TUR $pomodoroRound/4"
                            running -> "ÇALIŞIYOR"
                            else -> "BU HAFTA $weeklyMinutes DK"
                        }
                        DesktopSectionLabel("ERİYESEL GÖRSEL ZAMANLAYICI", trailing = timerStatus)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Otomatik Pomodoro (25/5/15 dk) + Bitiş Gongu", color = StudioSilver, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            DesktopPillChip(
                                label = if (pomodoroAuto) "Pomodoro: AÇIK" else "Pomodoro: KAPALI",
                                selected = pomodoroAuto,
                                onClick = {
                                    pomodoroAuto = !pomodoroAuto
                                    isBreakPhase = false
                                    pomodoroRound = 1
                                    if (pomodoroAuto) {
                                        running = false; selectedMinutes = 25; totalSeconds = 25 * 60; remainingSeconds = 25 * 60
                                    }
                                }
                            )
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(226.dp)) {
                                val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                val pad = 12.dp.toPx()
                                val sz = Size(size.width - pad * 2, size.height - pad * 2)
                                drawArc(StudioSurfaceAlt, 0f, 360f, false, Offset(pad, pad), sz, style = stroke)
                                drawArc(VoltLemon, -90f, 360f * frac, false, Offset(pad, pad), sz, style = stroke)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(String.format(Locale.US, "%02d:%02d", mm, ss), color = StudioWhite, fontSize = 42.sp, fontWeight = FontWeight.Black)
                                Text("${selectedMinutes} dk oturum", color = StudioMuted, fontSize = 11.5.sp)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.forEach { min ->
                                DesktopPillChip(
                                    label = "${min} dk",
                                    selected = selectedMinutes == min,
                                    onClick = {
                                        running = false
                                        selectedMinutes = min
                                        totalSeconds = min * 60
                                        remainingSeconds = min * 60
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DesktopPrimaryButton(
                                text = if (running) "Duraklat" else "Odaklanmayı Başlat",
                                onClick = { running = !running },
                                modifier = Modifier.weight(1.5f),
                                height = 46.dp
                            )
                            DesktopSecondaryButton(
                                text = "Sıfırla",
                                onClick = { running = false; remainingSeconds = totalSeconds },
                                modifier = Modifier.weight(0.8f),
                                height = 46.dp
                            )
                        }
                    }
                }

                // RIGHT: 4-Channel Ambient Sound Mixer
                DesktopCard(modifier = Modifier.weight(1f), padding = 24.dp, spacing = 14.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            DesktopSectionLabel("4 KANALLI ORTAM SESİ MİKSERİ")
                            Text("Gömülü çevrimdışı WAV döngüleri — aynı anda karıştırılabilir.", color = StudioMuted, fontSize = 11.5.sp)
                        }
                        DesktopSecondaryButton("Sustur", height = 34.dp, onClick = {
                            mixer.stopAll()
                            volBrown = 0f; volPink = 0f; volWhite = 0f; volRain = 0f
                            notifyAmbient()
                        })
                    }
                    DesktopAmbientRow("Kahverengi Gürültü", "Derin odak & zihin yatıştırma", volBrown) {
                        volBrown = it; mixer.setVolume(DesktopAmbientChannel.BROWN_NOISE, it); notifyAmbient()
                    }
                    DesktopAmbientRow("Pembe Gürültü", "Dengeli ortam maskeleme", volPink) {
                        volPink = it; mixer.setVolume(DesktopAmbientChannel.PINK_NOISE, it); notifyAmbient()
                    }
                    DesktopAmbientRow("Beyaz Gürültü", "Dış sesleri keskin bastırma", volWhite) {
                        volWhite = it; mixer.setVolume(DesktopAmbientChannel.WHITE_NOISE, it); notifyAmbient()
                    }
                    DesktopAmbientRow("Hafif Yağmur", "Doğal sakinleştirici arka plan", volRain) {
                        volRain = it; mixer.setVolume(DesktopAmbientChannel.SOFT_RAIN, it); notifyAmbient()
                    }
                }
                // Check-In ↔ d-CPT Performance Correlation Insights (100% offline)
                val checkIns = remember { DesktopAdhdStorage.getAllCheckIns() }
                val dayFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
                val paired = remember(records, checkIns) {
                    records.mapNotNull { rec ->
                        val ci = checkIns[dayFmt.format(Date(rec.timestampEpochMs))]
                        if (ci != null) rec to ci else null
                    }
                }
                DesktopCard(highlighted = paired.size >= 2, padding = 22.dp, spacing = 10.dp) {
                    DesktopSectionLabel("YAŞAM & PERFORMANS KORELASYON İÇGÖRÜLERİ (%100 YEREL)", trailing = "${paired.size} EŞLEŞME")
                    if (paired.size < 2) {
                        Text(
                            "Bugün sekmesinde uyku, kafein ve stres durumunu kaydedip farklı günlerde test yaptıkça kişisel odak korelasyonların burada otomatik hesaplanır.",
                            color = StudioSilver,
                            fontSize = 12.sp
                        )
                    } else {
                        val goodSleep = paired.filter { it.second.sleepHours >= 7f }
                        val lowSleep = paired.filter { it.second.sleepHours < 7f }
                        if (goodSleep.isNotEmpty() && lowSleep.isNotEmpty()) {
                            val attDiff = goodSleep.map { it.first.attentionScore }.average() - lowSleep.map { it.first.attentionScore }.average()
                            val rtDiff = lowSleep.map { it.first.meanRtMs }.average() - goodSleep.map { it.first.meanRtMs }.average()
                            Text(
                                "• Uyku Etkisi (≥7 sa vs <7 sa): Dikkat ${String.format(Locale.US, "%+.1f", attDiff)} puan • Tepki Hızı ${String.format(Locale.US, "%+.0f", rtDiff)} ms fark.",
                                color = StudioWhite,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val lowStress = paired.filter { it.second.stressLevel <= 2 }
                        val highStress = paired.filter { it.second.stressLevel >= 3 }
                        if (lowStress.isNotEmpty() && highStress.isNotEmpty()) {
                            val impDiff = lowStress.map { it.first.impulsivityScore }.average() - highStress.map { it.first.impulsivityScore }.average()
                            Text(
                                "• Stres Etkisi (1–2 vs 3–5): Dürtü kontrolü ${String.format(Locale.US, "%+.1f", impDiff)} puan farklı.",
                                color = StudioSilver,
                                fontSize = 12.sp
                            )
                        }
                        val avgSleep = paired.map { it.second.sleepHours }.average()
                        val avgCaf = paired.map { it.second.caffeineCups }.average()
                        Text(
                            "• Eşleşen Gün Ortalaması: ${String.format(Locale.US, "%.1f", avgSleep)} saat uyku • ${String.format(Locale.US, "%.1f", avgCaf)} fincan kafein.",
                            color = VoltLemon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopAmbientRow(label: String, desc: String, value: Float, onChange: (Float) -> Unit) {
    val active = value > 0.01f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) VoltLemonSurface else StudioObsidian, RoundedCornerShape(12.dp))
            .border(1.dp, if (active) VoltLemonBorder else StudioBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(label, color = if (active) VoltLemon else StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = StudioMuted, fontSize = 10.5.sp)
            }
            Text("%${(value * 100).toInt()}", color = if (active) VoltLemon else StudioSilver, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
        }
        Slider(value = value, onValueChange = onChange, colors = desktopSliderColors())
    }
}

@Composable
fun DesktopDistractorLabScreen(
    audioEngine: DesktopAudioEngine,
    onStartCustomPractice: (List<DesktopAudio>) -> Unit,
    onBack: () -> Unit
) {
    val selectedPool = remember { mutableStateListOf<DesktopAudio>() }
    var previewVisual by remember { mutableStateOf<ActiveDesktopVisualDistractor?>(null) }

    LaunchedEffect(previewVisual?.id) {
        if (previewVisual != null) {
            delay(1750L)
            previewVisual = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1080.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ÇELDİRİCİ LABORATUVARI", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                        Text("16 katmanlı 60 FPS görsel çeldirici + 20 stüdyo WAV sesi • İstediğini seçip özel alıştırma başlat.", color = StudioMuted, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton(
                            text = if (selectedPool.isEmpty()) "Özel Alıştırma Başlat" else "Seçili (${selectedPool.size}) ile Alıştırma",
                            height = 42.dp,
                            onClick = { onStartCustomPractice(selectedPool.toList()) }
                        )
                        DesktopSecondaryButton("Geri", onClick = onBack)
                    }
                }

                // 16 Visual Distractors (4x4 desktop grid)
                DesktopCard(padding = 20.dp, spacing = 12.dp) {
                    DesktopSectionLabel("16 GÖRSEL ÇELDİRİCİ (SES-EŞLEŞMELİ ÖNİZLEME)", trailing = "TIKLA & İZLE")
                    DesktopVisualDistractor.entries.chunked(4).forEach { chunk ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            chunk.forEach { vis ->
                                val isPreviewing = previewVisual?.type == vis
                                DesktopPillChip(
                                    label = vis.label,
                                    selected = isPreviewing,
                                    onClick = {
                                        audioEngine.play(vis.pairedAudio())
                                        previewVisual = ActiveDesktopVisualDistractor(
                                            id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                                            type = vis,
                                            zone = (0..3).random(),
                                            startEpochMs = System.currentTimeMillis(),
                                            durationMs = 1650L,
                                            messageText = "Yeni Mesaj: Şimdi bak!",
                                            scaleFactor = 1.05f
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - chunk.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                // 20 Audio Distractors (4x5 grid — click plays AND toggles into custom practice pool)
                DesktopCard(padding = 20.dp, spacing = 12.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        DesktopSectionLabel("20 STÜDYO WAV SESİ (DİNLE & ÖZEL HAVUZA EKLE)", trailing = "${selectedPool.size} SEÇİLİ")
                        if (selectedPool.isNotEmpty()) {
                            TextButton(onClick = { selectedPool.clear() }) { Text("Seçimi Temizle", color = StudioSilver, fontSize = 11.sp) }
                        }
                    }
                    DesktopAudio.entries.chunked(4).forEach { chunk ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            chunk.forEach { aud ->
                                val inPool = aud in selectedPool
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (inPool) VoltLemonSurface else StudioObsidian)
                                        .border(1.dp, if (inPool) VoltLemon else StudioBorderStrong, RoundedCornerShape(10.dp))
                                        .clickable {
                                            audioEngine.play(aud)
                                            if (inPool) selectedPool.remove(aud) else selectedPool.add(aud)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        aud.label,
                                        color = if (inPool) VoltLemon else StudioWhite,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (inPool) FontWeight.Black else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(if (inPool) "✓" else "♪", color = if (inPool) VoltLemon else StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            repeat(4 - chunk.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
        previewVisual?.let { DesktopVisualDistractorLayer(distractors = listOf(it)) }
    }
}

@Composable
fun DesktopTrendsScreen(records: List<DesktopSessionRecord>, onBack: () -> Unit) {
    var rangeDays by remember { mutableIntStateOf(0) } // 7, 30, 0 (All)
    val filtered = remember(records, rangeDays) {
        val list = if (rangeDays == 0) records
        else {
            val cutoff = System.currentTimeMillis() - rangeDays.toLong() * 24L * 3600L * 1000L
            records.filter { it.timestampEpochMs >= cutoff }
        }
        list.take(12).reversed()
    }
    val dateFmt = remember { SimpleDateFormat("dd.MM", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("TREND VE İLERLEME ANALİZİ", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                    Text("Zaman içinde dikkat, zamanlama, dürtü kontrolü ve tepki süresi değişimi.", color = StudioMuted, fontSize = 12.sp)
                }
                DesktopSecondaryButton("Arşive Dön", onClick = onBack)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "Son 7 Gün", 30 to "Son 30 Gün", 0 to "Tüm Kayıtlar").forEach { (d, lbl) ->
                    DesktopPillChip(lbl, rangeDays == d, { rangeDays = d })
                }
            }

            if (filtered.isEmpty()) {
                DesktopCard(padding = 36.dp) {
                    Text("Seçili aralıkta henüz test kaydı bulunmuyor.", color = StudioMuted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            } else {
                val avgAtt = filtered.map { it.attentionScore }.average()
                val avgTim = filtered.map { it.timelinessScore }.average()
                val avgImp = filtered.map { it.impulsivityScore }.average()
                val avgRt = filtered.map { it.meanRtMs }.average()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DesktopMetricTile("Ort. Dikkat", "%${String.format(Locale.US, "%.1f", avgAtt)}", "${filtered.size} oturum", accent = true, modifier = Modifier.weight(1f))
                    DesktopMetricTile("Ort. Zamanlama", "%${String.format(Locale.US, "%.1f", avgTim)}", modifier = Modifier.weight(1f))
                    DesktopMetricTile("Ort. Dürtü Kont.", "%${String.format(Locale.US, "%.1f", avgImp)}", modifier = Modifier.weight(1f))
                    DesktopMetricTile("Ort. Tepki (RT)", "${avgRt.toInt()} ms", "Düşük = hızlı", modifier = Modifier.weight(1f))
                }

                // Multi-series line chart: Attention (Volt Lemon) + Timeliness (White)
                DesktopCard(padding = 22.dp, spacing = 12.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        DesktopSectionLabel("DİKKAT & ZAMANLAMA EĞRİSİ (%)")
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LegendItem(VoltLemon, "Dikkat %")
                            LegendItem(StudioWhite, "Zamanlama %")
                            LegendItem(StudioCyan, "Dürtü %")
                        }
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                        val w = size.width; val h = size.height
                        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { f ->
                            drawLine(StudioBorder, Offset(0f, h * f), Offset(w, h * f), strokeWidth = 1.2f)
                        }
                        fun drawSeries(vals: List<Float>, col: Color, sw: Float) {
                            if (vals.isEmpty()) return
                            val stepX = if (vals.size > 1) w / (vals.size - 1) else 0f
                            val path = Path()
                            vals.forEachIndexed { i, v ->
                                val x = if (vals.size > 1) i * stepX else w / 2f
                                val y = h - (v.coerceIn(0f, 100f) / 100f) * h
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(col, 6.5f, Offset(x, y))
                            }
                            if (vals.size > 1) drawPath(path, col, style = Stroke(width = sw, cap = StrokeCap.Round))
                        }
                        drawSeries(filtered.map { it.impulsivityScore.toFloat() }, StudioCyan.copy(alpha = 0.75f), 2.8f)
                        drawSeries(filtered.map { it.timelinessScore.toFloat() }, StudioWhite.copy(alpha = 0.85f), 3.2f)
                        drawSeries(filtered.map { it.attentionScore.toFloat() }, VoltLemon, 4.5f)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        filtered.forEach { s -> Text(dateFmt.format(Date(s.timestampEpochMs)), color = StudioMuted, fontSize = 10.5.sp) }
                    }
                }

                // Mean RT Bar Chart
                DesktopCard(padding = 22.dp, spacing = 12.dp) {
                    DesktopSectionLabel("ORTALAMA TEPKİ SÜRESİ (ms)", trailing = "DÜŞÜK = DAHA HIZLI")
                    val maxRt = (filtered.maxOfOrNull { it.meanRtMs } ?: 600.0).coerceAtLeast(300.0)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(135.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        filtered.forEachIndexed { idx, s ->
                            val f = (s.meanRtMs / maxRt).toFloat().coerceIn(0.12f, 1f)
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("${s.meanRtMs.toInt()}", color = if (idx == filtered.lastIndex) VoltLemon else StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .fillMaxHeight(f * 0.78f)
                                        .background(if (idx == filtered.lastIndex) VoltLemon else StudioBorderStrong, RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                )
                            }
                        }
                    }
                }
                // Check-In ↔ d-CPT Performance Correlation Insights (100% offline)
                val checkIns = remember { DesktopAdhdStorage.getAllCheckIns() }
                val dayFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
                val paired = remember(records, checkIns) {
                    records.mapNotNull { rec ->
                        val ci = checkIns[dayFmt.format(Date(rec.timestampEpochMs))]
                        if (ci != null) rec to ci else null
                    }
                }
                DesktopCard(highlighted = paired.size >= 2, padding = 22.dp, spacing = 10.dp) {
                    DesktopSectionLabel("YAŞAM & PERFORMANS KORELASYON İÇGÖRÜLERİ (%100 YEREL)", trailing = "${paired.size} EŞLEŞME")
                    if (paired.size < 2) {
                        Text(
                            "Bugün sekmesinde uyku, kafein ve stres durumunu kaydedip farklı günlerde test yaptıkça kişisel odak korelasyonların burada otomatik hesaplanır.",
                            color = StudioSilver,
                            fontSize = 12.sp
                        )
                    } else {
                        val goodSleep = paired.filter { it.second.sleepHours >= 7f }
                        val lowSleep = paired.filter { it.second.sleepHours < 7f }
                        if (goodSleep.isNotEmpty() && lowSleep.isNotEmpty()) {
                            val attDiff = goodSleep.map { it.first.attentionScore }.average() - lowSleep.map { it.first.attentionScore }.average()
                            val rtDiff = lowSleep.map { it.first.meanRtMs }.average() - goodSleep.map { it.first.meanRtMs }.average()
                            Text(
                                "• Uyku Etkisi (≥7 sa vs <7 sa): Dikkat ${String.format(Locale.US, "%+.1f", attDiff)} puan • Tepki Hızı ${String.format(Locale.US, "%+.0f", rtDiff)} ms fark.",
                                color = StudioWhite,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val lowStress = paired.filter { it.second.stressLevel <= 2 }
                        val highStress = paired.filter { it.second.stressLevel >= 3 }
                        if (lowStress.isNotEmpty() && highStress.isNotEmpty()) {
                            val impDiff = lowStress.map { it.first.impulsivityScore }.average() - highStress.map { it.first.impulsivityScore }.average()
                            Text(
                                "• Stres Etkisi (1–2 vs 3–5): Dürtü kontrolü ${String.format(Locale.US, "%+.1f", impDiff)} puan farklı.",
                                color = StudioSilver,
                                fontSize = 12.sp
                            )
                        }
                        val avgSleep = paired.map { it.second.sleepHours }.average()
                        val avgCaf = paired.map { it.second.caffeineCups }.average()
                        Text(
                            "• Eşleşen Gün Ortalaması: ${String.format(Locale.US, "%.1f", avgSleep)} saat uyku • ${String.format(Locale.US, "%.1f", avgCaf)} fincan kafein.",
                            color = VoltLemon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, CircleShape))
        Text(label, color = StudioSilver, fontSize = 11.sp)
    }
}

@Composable
fun DesktopQuickBrainDumpDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Hızlı Akıl Boşaltma (Ctrl+B)", color = VoltLemon, fontWeight = FontWeight.Black, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aklına gelen fikri veya işi anında park et, odağını bozmadan işine devam et.", color = StudioSilver, fontSize = 12.sp)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Kısa not...") },
                    singleLine = true,
                    colors = desktopTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            DesktopPrimaryButton(
                text = "Kaydet",
                height = 38.dp,
                onClick = {
                    if (draft.isNotBlank()) {
                        DesktopAdhdStorage.addBrainDump(draft)
                        onSaved()
                    }
                    onDismiss()
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = StudioMuted) }
        }
    )
}
