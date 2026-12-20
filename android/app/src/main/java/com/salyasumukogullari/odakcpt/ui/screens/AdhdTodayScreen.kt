package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.data.DailyCheckIn
import com.salyasumukogullari.odakcpt.ui.components.OdakCard
import com.salyasumukogullari.odakcpt.ui.components.OdakPrimaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSecondaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSectionLabel
import com.salyasumukogullari.odakcpt.ui.components.odakSliderColors
import com.salyasumukogullari.odakcpt.ui.components.odakTextFieldColors
import com.salyasumukogullari.odakcpt.ui.theme.*
import java.util.Locale

/**
 * Odak v2.1.0 — SAYIN STUDIO "Bugün" DEHB Merkezi.
 */
@Composable
fun AdhdTodayScreen(
    storage: AdhdSuiteStorage,
    onOpenFocusZone: () -> Unit,
    onOpenTest: () -> Unit
) {
    var refreshKey by remember { mutableIntStateOf(0) }
    val checkInInit = remember(refreshKey) { storage.getTodayCheckIn() }
    var sleepHours by remember { mutableFloatStateOf(checkInInit.sleepHours) }
    var caffeine by remember { mutableIntStateOf(checkInInit.caffeineCups) }
    var stress by remember { mutableIntStateOf(checkInInit.stressLevel) }
    var energy by remember { mutableIntStateOf(checkInInit.energyLevel) }
    var checkInSaved by remember { mutableStateOf(false) }

    val weeklyCount = remember(refreshKey) { storage.getWeeklyFocusCount() }
    val weeklyMinutes = remember(refreshKey) { storage.getWeeklyFocusMinutes() }
    val dumps = remember(refreshKey) { storage.listBrainDumps() }
    val tasks = remember(refreshKey) { storage.listTasks() }

    var dumpInput by remember { mutableStateOf("") }
    var taskTitle by remember { mutableStateOf("") }
    var taskStepText by remember { mutableStateOf("") }
    var showTaskForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("SAYIN STUDIO • ODAK", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("BUGÜN", color = StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
            }
            OdakSecondaryButton("Odaklan", accent = true, height = 38.dp, onClick = onOpenFocusZone)
        }

        // Weekly Rhythm Bar
        OdakCard(padding = 14.dp, spacing = 10.dp) {
            OdakSectionLabel("ESNEK HAFTALIK RİTİM", trailing = "$weeklyCount/7 GÜN • $weeklyMinutes DK")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..7).forEach { day ->
                    val active = day <= weeklyCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (active) VoltLemon else StudioSurfaceAlt)
                            .border(1.dp, if (active) VoltLemon else StudioBorder, RoundedCornerShape(5.dp))
                    )
                }
            }
            Text("Zincir kırma baskısı yok — her odaklandığın gün ritmini güçlendirir.", color = StudioMuted, fontSize = 11.sp)
        }

        // 1) Quick 10s Check-In
        OdakCard(padding = 16.dp, spacing = 10.dp) {
            OdakSectionLabel("10 SN DURUM KONTROLÜ", trailing = if (checkInSaved) "KAYDEDİLDİ ✓" else null)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Uyku Süresi", color = StudioSilver, fontSize = 12.sp)
                Text("${String.format(Locale.US, "%.1f", sleepHours)} saat", color = VoltLemon, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
            }
            Slider(
                value = sleepHours,
                onValueChange = { sleepHours = it; checkInSaved = false },
                valueRange = 2f..12f,
                steps = 19,
                colors = odakSliderColors()
            )

            // Caffeine stepper
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Kafein", color = StudioSilver, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OdakSecondaryButton("−", height = 32.dp, onClick = { if (caffeine > 0) caffeine--; checkInSaved = false })
                    Text("$caffeine fincan", color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    OdakSecondaryButton("+", height = 32.dp, onClick = { if (caffeine < 8) caffeine++; checkInSaved = false })
                }
            }

            // Stress 1..5 pills
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Stres (1–5)", color = StudioSilver, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..5).forEach { lvl ->
                        val sel = stress == lvl
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) VoltLemon else StudioObsidian)
                                .border(1.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(8.dp))
                                .clickable { stress = lvl; checkInSaved = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // Energy 1..5 pills
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Enerji (1–5)", color = StudioSilver, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..5).forEach { lvl ->
                        val sel = energy == lvl
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) VoltLemon else StudioObsidian)
                                .border(1.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(8.dp))
                                .clickable { energy = lvl; checkInSaved = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$lvl", color = if (sel) StudioBlack else StudioSilver, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OdakPrimaryButton(
                    text = "Durumu Kaydet",
                    height = 42.dp,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        storage.saveTodayCheckIn(DailyCheckIn(storage.todayKey(), sleepHours, caffeine, stress, energy))
                        checkInSaved = true
                        refreshKey++
                    }
                )
                OdakSecondaryButton(
                    text = "d-CPT Testi",
                    height = 42.dp,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTest
                )
            }
        }

        // 2) Brain Dump
        OdakCard(padding = 16.dp, spacing = 10.dp) {
            OdakSectionLabel("AKIL BOŞALTMA (BRAIN DUMP)", trailing = "${dumps.count { !it.done }} AÇIK")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = dumpInput,
                    onValueChange = { dumpInput = it },
                    placeholder = { Text("Aklına takılanı hemen park et...", fontSize = 12.sp) },
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OdakPrimaryButton(
                    text = "Ekle",
                    height = 50.dp,
                    onClick = {
                        if (dumpInput.isNotBlank()) {
                            storage.addBrainDump(dumpInput)
                            dumpInput = ""
                            refreshKey++
                        }
                    }
                )
            }
            dumps.take(6).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioObsidian)
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { storage.toggleBrainDump(item.id); refreshKey++ }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (item.done) "✓" else "○", color = if (item.done) VoltLemon else StudioMuted, fontWeight = FontWeight.Black)
                        Text(
                            text = item.text,
                            color = if (item.done) StudioMuted else StudioWhite,
                            fontSize = 12.sp,
                            textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                    TextButton(
                        onClick = { storage.deleteBrainDump(item.id); refreshKey++ },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                }
            }
        }

        // 3) Micro-Step Task Breaker
        OdakCard(padding = 16.dp, spacing = 10.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OdakSectionLabel("MİKRO ADIM GÖREVLER", trailing = "${tasks.size}")
            }
            if (showTaskForm || tasks.isEmpty()) {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    placeholder = { Text("Büyük görev (ör: Sunum hazırla)", fontSize = 12.sp) },
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = taskStepText,
                    onValueChange = { taskStepText = it },
                    placeholder = { Text("Virgülle adımlar (boşsa otomatik 3 adım)", fontSize = 11.5.sp) },
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OdakPrimaryButton(
                    text = "Adımlara Böl ve Ekle",
                    modifier = Modifier.fillMaxWidth(),
                    height = 44.dp,
                    enabled = taskTitle.isNotBlank(),
                    onClick = {
                        if (taskTitle.isNotBlank()) {
                            storage.addTaskWithSteps(taskTitle, taskStepText.split(","))
                            taskTitle = ""; taskStepText = ""
                            showTaskForm = false
                            refreshKey++
                        }
                    }
                )
            } else {
                OdakSecondaryButton(
                    text = "+ Yeni Görev Parçala",
                    accent = true,
                    modifier = Modifier.fillMaxWidth(),
                    height = 40.dp,
                    onClick = { showTaskForm = true }
                )
            }

            tasks.forEach { tk ->
                val doneCnt = tk.steps.count { it.done }
                val ratio = if (tk.steps.isNotEmpty()) doneCnt.toFloat() / tk.steps.size else 0f
                val doneAll = tk.steps.isNotEmpty() && doneCnt == tk.steps.size
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (doneAll) VoltLemonSurface else StudioObsidian, RoundedCornerShape(12.dp))
                        .border(1.dp, if (doneAll) VoltLemonBorder else StudioBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${tk.title} ($doneCnt/${tk.steps.size})", color = if (doneAll) VoltLemon else StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { storage.deleteTask(tk.id); refreshKey++ }, contentPadding = PaddingValues(4.dp)) {
                            Text("Sil", color = StudioMuted, fontSize = 11.sp)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(3.dp)),
                        color = VoltLemon,
                        trackColor = StudioSurfaceAlt
                    )
                    tk.steps.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { storage.toggleTaskStep(tk.id, st.id); refreshKey++ }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(if (st.done) "✓" else "○", color = if (st.done) VoltLemon else StudioMuted, fontWeight = FontWeight.Black)
                            Text(
                                text = st.text,
                                color = if (st.done) StudioMuted else StudioSilver,
                                fontSize = 12.sp,
                                textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
