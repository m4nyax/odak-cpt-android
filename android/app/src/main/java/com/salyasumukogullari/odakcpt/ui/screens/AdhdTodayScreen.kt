package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.data.DailyCheckIn
import com.salyasumukogullari.odakcpt.ui.theme.StudioBlack
import com.salyasumukogullari.odakcpt.ui.theme.StudioBorder
import com.salyasumukogullari.odakcpt.ui.theme.StudioMuted
import com.salyasumukogullari.odakcpt.ui.theme.StudioSilver
import com.salyasumukogullari.odakcpt.ui.theme.StudioSurface
import com.salyasumukogullari.odakcpt.ui.theme.StudioSurfaceAlt
import com.salyasumukogullari.odakcpt.ui.theme.StudioWhite

/**
 * Odak v2.0.0 — "Bugün" DEHB Merkezi:
 * Esnek haftalık ritim (zincir kırma cezası yok), 10 sn bağlam check-in,
 * Beyin Boşaltma (Brain Dump) ve Mikro-Adım Görev Başlatıcı.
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
    val dumps = remember(refreshKey) { storage.listBrainDumps() }
    val tasks = remember(refreshKey) { storage.listTasks() }

    var dumpInput by remember { mutableStateOf("") }
    var taskTitle by remember { mutableStateOf("") }
    var taskStepText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + gentle weekly rhythm
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("BUGÜN", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                Text("Bu hafta $weeklyCount/7 gün odaklandın — acele yok.", color = StudioMuted, fontSize = 11.5.sp)
            }
            OutlinedButton(
                onClick = onOpenFocusZone,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Odaklan", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 1) Quick 10-second context check-in
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("10 SN DURUM GİRİŞİ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                if (checkInSaved) Text("Kaydedildi", color = StudioWhite, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
            Text("Uyku: ${String.format(java.util.Locale.US, "%.1f", sleepHours)} saat", color = StudioSilver, fontSize = 12.sp)
            Slider(value = sleepHours, onValueChange = { sleepHours = it; checkInSaved = false }, valueRange = 2f..12f, steps = 19)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kafein: $caffeine fincan", color = StudioSilver, fontSize = 11.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { if (caffeine > 0) caffeine--; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("-", color = StudioWhite, fontSize = 16.sp) }
                        TextButton(onClick = { if (caffeine < 6) caffeine++; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("+", color = StudioWhite, fontSize = 16.sp) }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Stres: $stress/5", color = StudioSilver, fontSize = 11.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { if (stress > 1) stress--; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("-", color = StudioWhite, fontSize = 16.sp) }
                        TextButton(onClick = { if (stress < 5) stress++; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("+", color = StudioWhite, fontSize = 16.sp) }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enerji: $energy/5", color = StudioSilver, fontSize = 11.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { if (energy > 1) energy--; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("-", color = StudioWhite, fontSize = 16.sp) }
                        TextButton(onClick = { if (energy < 5) energy++; checkInSaved = false }, contentPadding = PaddingValues(4.dp)) { Text("+", color = StudioWhite, fontSize = 16.sp) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        storage.saveTodayCheckIn(DailyCheckIn(storage.todayKey(), sleepHours, caffeine, stress, energy))
                        checkInSaved = true
                        refreshKey++
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("Kaydet", fontWeight = FontWeight.Black, fontSize = 12.sp) }
                OutlinedButton(onClick = onOpenTest, shape = RoundedCornerShape(10.dp)) {
                    Text("Dikkat Testi Aç", color = StudioWhite, fontSize = 12.sp)
                }
            }
        }

        // 2) Brain Dump quick capture
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("BEYİN BOŞALTMA", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text("Aklına takılanı tek tıkla buraya bırak, odaklanmaya geri dön.", color = StudioSilver, fontSize = 11.5.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = dumpInput,
                    onValueChange = { dumpInput = it },
                    placeholder = { Text("Hızlı not...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (dumpInput.isNotBlank()) {
                            storage.addBrainDump(dumpInput)
                            dumpInput = ""
                            refreshKey++
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("Ekle", fontWeight = FontWeight.Black, fontSize = 12.sp) }
            }
            dumps.take(6).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioBlack, RoundedCornerShape(10.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { storage.toggleBrainDump(item.id); refreshKey++ }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (if (item.done) "✓ " else "○ ") + item.text,
                        color = if (item.done) StudioMuted else StudioWhite,
                        fontSize = 12.sp,
                        textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { storage.deleteBrainDump(item.id); refreshKey++ },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                }
            }
        }

        // 3) Micro-step Task Breaker ("Tek Odak")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("MİKRO-ADIM GÖREV BAŞLATICI", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                placeholder = { Text("Büyük görev (ör: Sunum hazırla)", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = taskStepText,
                onValueChange = { taskStepText = it },
                placeholder = { Text("Virgülle adımlar (boş bırakırsan otomatik bölünür)", fontSize = 11.5.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (taskTitle.isNotBlank()) {
                        storage.addTaskWithSteps(taskTitle, taskStepText.split(","))
                        taskTitle = ""; taskStepText = ""
                        refreshKey++
                    }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) { Text("Adımlara Böl ve Ekle", fontWeight = FontWeight.Black, fontSize = 12.sp) }

            tasks.forEach { tk ->
                val doneCnt = tk.steps.count { it.done }
                val ratio = if (tk.steps.isNotEmpty()) doneCnt.toFloat() / tk.steps.size else 0f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioBlack, RoundedCornerShape(12.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(tk.title, color = StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { storage.deleteTask(tk.id); refreshKey++ }, contentPadding = PaddingValues(4.dp)) {
                            Text("Kaldır", color = StudioMuted, fontSize = 11.sp)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = StudioWhite,
                        trackColor = StudioSurfaceAlt
                    )
                    tk.steps.forEach { st ->
                        Text(
                            text = (if (st.done) "✓ " else "○ ") + st.text,
                            color = if (st.done) StudioMuted else StudioSilver,
                            fontSize = 12.sp,
                            textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { storage.toggleTaskStep(tk.id, st.id); refreshKey++ }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
