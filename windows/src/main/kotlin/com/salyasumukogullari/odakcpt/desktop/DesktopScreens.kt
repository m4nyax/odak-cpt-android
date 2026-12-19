package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DesktopHomeScreen(
    name: String, onName: (String) -> Unit,
    age: String, onAge: (String) -> Unit,
    gender: String, onGender: (String) -> Unit,
    birthDate: String, onBirthDate: (String) -> Unit,
    target: DesktopStimulus, onTarget: (DesktopStimulus) -> Unit,
    trialCount: Int, onTrialCount: (Int) -> Unit,
    volume: Float, onVolume: (Float) -> Unit,
    onTestSound: () -> Unit,
    onStartTest: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 36.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ODAK-CPT", color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("Masaüstü Sürüm v$APP_VERSION • F11 Tam Ekran • Space / Enter veya Fare", color = StudioMuted, fontSize = 12.sp)
                }
                DesktopStimulusCard(symbol = target, cardSize = 84.dp)
            }

            // Participant Card
            Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("KATILIMCI BİLGİLERİ", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = name, onValueChange = onName, label = { Text("Ad Soyad / Kod") }, singleLine = true, modifier = Modifier.weight(2f))
                    OutlinedTextField(value = age, onValueChange = onAge, label = { Text("Yaş") }, singleLine = true, modifier = Modifier.weight(0.8f))
                    OutlinedTextField(value = birthDate, onValueChange = onBirthDate, label = { Text("Doğum (GG.AA.YYYY)") }, singleLine = true, modifier = Modifier.weight(1.4f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Cinsiyet:", color = StudioSilver, fontSize = 12.sp)
                    listOf("Kadın", "Erkek", "Belirtilmedi").forEach { g ->
                        val sel = gender == g
                        OutlinedButton(onClick = { onGender(g) }, shape = RoundedCornerShape(8.dp)) {
                            Text(g, color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Target & Test Parameters Card
            Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("TEST AYARLARI", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Hedef Şekil:", color = StudioSilver, fontSize = 12.sp)
                    DesktopStimulus.entries.filter { it.isTarget }.take(5).forEach { sym ->
                        val sel = target == sym
                        OutlinedButton(onClick = { onTarget(sym) }, shape = RoundedCornerShape(8.dp)) {
                            Text(sym.label.removePrefix("Dolu "), color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal, fontSize = 11.5.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Deneme Sayısı:", color = StudioSilver, fontSize = 12.sp)
                    listOf(24, 40, 64, 96).forEach { cnt ->
                        val sel = trialCount == cnt
                        OutlinedButton(onClick = { onTrialCount(cnt) }, shape = RoundedCornerShape(8.dp)) {
                            Text("$cnt", color = if (sel) StudioWhite else StudioMuted, fontWeight = if (sel) FontWeight.Black else FontWeight.Normal)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Çeldirici Ses: %${(volume * 100).toInt()}", color = StudioSilver, fontSize = 12.sp, modifier = Modifier.width(130.dp))
                    Slider(value = volume, onValueChange = onVolume, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = onTestSound, shape = RoundedCornerShape(8.dp)) {
                        Text("Sesi Dene", color = StudioWhite, fontSize = 11.5.sp)
                    }
                }
            }

            Button(
                onClick = onStartTest,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) {
                Text("TESTİ BAŞLAT (TAM EKRAN)", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.sp)
            }

            Text(
                "Tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip aracıdır. Tüm veriler yalnızca bu bilgisayarda (%APPDATA%\\OdakCPT) saklanır.",
                color = StudioMuted,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DesktopTestScreen(
    participantName: String,
    participantAge: Int,
    participantGender: String,
    participantBirthDate: String,
    target: DesktopStimulus,
    totalTrials: Int,
    audioEngine: DesktopAudioEngine,
    registerKeyHandler: (((Long) -> Unit)?) -> Unit,
    onCancel: () -> Unit,
    onFinish: (DesktopSessionRecord) -> Unit
) {
    var countdown by remember { mutableIntStateOf(3) }
    var currentTrialIdx by remember { mutableIntStateOf(0) }
    var currentSymbol by remember { mutableStateOf<DesktopStimulus?>(null) }
    var distractorActive by remember { mutableStateOf(false) }
    var distractorSeed by remember { mutableIntStateOf(0) }

    val responseState = remember {
        object {
            var respondedThisTrial = false
            var trialStartNano = 0L
            var activeSymbol: DesktopStimulus? = null
            var hits = 0
            var omissions = 0
            var commissions = 0
            val rtListMs = mutableListOf<Double>()
        }
    }

    fun handleInput(nowNano: Long) {
        val sym = responseState.activeSymbol ?: return
        if (responseState.respondedThisTrial) return
        responseState.respondedThisTrial = true
        val rtMs = ((nowNano - responseState.trialStartNano) / 1_000_000.0).coerceAtLeast(80.0)
        if (sym == target) {
            responseState.hits++
            responseState.rtListMs.add(rtMs)
        } else {
            responseState.commissions++
        }
    }

    DisposableEffect(Unit) {
        registerKeyHandler { nano -> handleInput(nano) }
        onDispose { registerKeyHandler(null) }
    }

    LaunchedEffect(Unit) {
        for (c in 3 downTo 1) {
            countdown = c
            delay(850L)
        }
        countdown = 0

        val nonTargets = DesktopStimulus.entries.filter { it != target }
        for (i in 0 until totalTrials) {
            currentTrialIdx = i + 1
            val isTarget = Random.nextFloat() < 0.36f
            val sym = if (isTarget) target else nonTargets.random()

            // Distractor stages: 0-25% clean, 25-50% visual, 50-75% audio, 75-100% combined
            val frac = i.toFloat() / totalTrials.coerceAtLeast(1)
            val showVis = frac >= 0.25f && (frac < 0.50f || frac >= 0.75f) && Random.nextFloat() < 0.55f
            val playAud = frac >= 0.50f && Random.nextFloat() < 0.45f
            distractorActive = showVis
            if (showVis) distractorSeed++
            if (playAud) audioEngine.playRandom()

            responseState.activeSymbol = sym
            responseState.respondedThisTrial = false
            responseState.trialStartNano = System.nanoTime()
            currentSymbol = sym
            delay(520L)

            // Void interval (still accepts response)
            currentSymbol = null
            delay(580L)

            if (sym == target && !responseState.respondedThisTrial) {
                responseState.omissions++
            }
            responseState.activeSymbol = null
            distractorActive = false
        }

        val totalTargets = (responseState.hits + responseState.omissions).coerceAtLeast(1)
        val totalNonTargets = (totalTrials - totalTargets).coerceAtLeast(1)
        val hitRate = (responseState.hits.toDouble() / totalTargets).coerceIn(0.02, 0.98)
        val faRate = (responseState.commissions.toDouble() / totalNonTargets).coerceIn(0.02, 0.98)
        val meanRt = if (responseState.rtListMs.isNotEmpty()) responseState.rtListMs.average() else 0.0
        val attention = ((responseState.hits.toDouble() / totalTargets) * 100.0).coerceIn(0.0, 100.0)
        val impulsivity = ((1.0 - responseState.commissions.toDouble() / totalNonTargets) * 100.0).coerceIn(0.0, 100.0)
        val timeliness = if (meanRt > 0) (100.0 - abs(meanRt - 430.0) * 0.14).coerceIn(10.0, 100.0) else 0.0
        val dPrime = (approxZ(hitRate) - approxZ(faRate))
        val sessionId = SimpleDateFormat("yyMMddHHmmss", Locale.US).format(Date())

        onFinish(
            DesktopSessionRecord(
                sessionId = sessionId,
                participantName = participantName,
                participantAge = participantAge,
                participantGender = participantGender,
                participantBirthDate = participantBirthDate,
                targetSymbolLabel = target.label,
                timestampEpochMs = System.currentTimeMillis(),
                totalTrials = totalTrials,
                targetHits = responseState.hits,
                omissions = responseState.omissions,
                commissions = responseState.commissions,
                attentionScore = attention,
                timelinessScore = timeliness,
                impulsivityScore = impulsivity,
                hyperactivityScore = ((attention + impulsivity) / 2.0),
                meanRtMs = meanRt,
                dPrime = dPrime
            )
        )
    }

    val inf = rememberInfiniteTransition()
    val phase by inf.animateFloat(0f, 6.28318f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .clickable { handleInput(System.nanoTime()) }
    ) {
        // Minimal zero-noise top bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { currentTrialIdx.toFloat() / totalTrials.coerceAtLeast(1) },
                modifier = Modifier.weight(1f).height(2.dp),
                color = StudioWhite.copy(alpha = 0.8f),
                trackColor = StudioSurfaceAlt
            )
            TextButton(onClick = onCancel) {
                Text("×", color = StudioMuted, fontSize = 20.sp)
            }
        }

        // Subtle peripheral 3D visual distractor layer
        if (distractorActive) {
            Canvas(
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    cameraDistance = 14f * density
                    rotationX = sin(phase) * 2.5f
                    rotationY = cos(phase) * 3.0f
                }
            ) {
                val w = size.width; val h = size.height
                val side = distractorSeed % 4
                val cx = when (side) { 0 -> w * 0.14f; 1 -> w * 0.86f; 2 -> w * 0.22f; else -> w * 0.78f }
                val cy = when (side) { 0 -> h * 0.28f; 1 -> h * 0.30f; 2 -> h * 0.72f; else -> h * 0.70f }
                val col = listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFFF59E0B), Color(0xFF10B981))[side]
                drawCircle(col.copy(alpha = 0.24f), 96f + sin(phase * 2f) * 20f, Offset(cx, cy))
                drawCircle(col.copy(alpha = 0.85f), 42f + cos(phase * 2f) * 8f, Offset(cx, cy))
            }
        }

        Box(modifier = Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            if (countdown > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.background(StudioSurface, RoundedCornerShape(24.dp)).border(1.dp, StudioBorderStrong, RoundedCornerShape(24.dp)).padding(36.dp)
                ) {
                    Text("$countdown", color = StudioWhite, fontSize = 72.sp, fontWeight = FontWeight.Black)
                    DesktopStimulusCard(symbol = target, cardSize = 132.dp)
                    Text("Yalnızca ${target.label.uppercase()} gördüğünüzde SPACE / ENTER veya tıklayın.", color = StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            } else if (currentSymbol != null) {
                DesktopStimulusCard(symbol = currentSymbol!!, cardSize = 250.dp)
            } else {
                Box(modifier = Modifier.size(250.dp).border(1.dp, StudioBorder, RoundedCornerShape(24.dp)))
            }
        }
    }
}

private fun approxZ(p: Double): Double {
    val x = p.coerceIn(0.01, 0.99)
    val t = kotlin.math.sqrt(-2.0 * ln(if (x < 0.5) x else 1.0 - x))
    val c0 = 2.515517; val c1 = 0.802853; val c2 = 0.010328
    val d1 = 1.432788; val d2 = 0.189269; val d3 = 0.001308
    val z = t - ((c0 + c1 * t + c2 * t * t) / (1.0 + d1 * t + d2 * t * t + d3 * t * t * t))
    return if (x < 0.5) -z else z
}

@Composable
fun DesktopReportScreen(record: DesktopSessionRecord, statusMessage: String, onSavePdf: () -> Unit, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("TEST SONUÇ RAPORU", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("${record.participantName} • #${record.sessionId} • Hedef: ${record.targetSymbolLabel}", color = StudioMuted, fontSize = 12.sp)
            listOf(
                "Dikkat (Attention)" to record.attentionScore,
                "Zamanlama (Timeliness)" to record.timelinessScore,
                "Dürtüsellik (Impulsivity)" to record.impulsivityScore,
                "Hiperaktivite Kontrolü" to record.hyperactivityScore
            ).forEach { (label, score) ->
                Column(modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, color = StudioSilver, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("%${String.format(Locale.US, "%.1f", score)}", color = StudioWhite, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { (score / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp), color = StudioWhite, trackColor = StudioSurfaceAlt)
                }
            }
            Text("Ortalama Tepki Süresi: ${record.meanRtMs.toInt()} ms • d' = ${String.format(Locale.US, "%.2f", record.dPrime)} • İhmal: ${record.omissions} • Dürtüsel: ${record.commissions}", color = StudioSilver, fontSize = 12.sp)
            if (statusMessage.isNotBlank()) Text(statusMessage, color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onSavePdf, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("PDF Kaydet (Farklı Kaydet)", fontWeight = FontWeight.Black) }
                OutlinedButton(onClick = onBack) { Text("Ana Sayfaya Dön", color = StudioWhite) }
            }
        }
    }
}

@Composable
fun DesktopHistoryScreen(
    records: List<DesktopSessionRecord>,
    statusMessage: String,
    onSaveSinglePdf: (DesktopSessionRecord) -> Unit,
    onSaveComparisonPdf: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("RAPOR ARŞİVİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
                if (records.size >= 2) {
                    OutlinedButton(onClick = onSaveComparisonPdf) { Text("Son 2 Testi Karşılaştırmalı PDF", color = StudioWhite, fontSize = 12.sp) }
                }
            }
            if (statusMessage.isNotBlank()) Text(statusMessage, color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (records.isEmpty()) {
                Text("Henüz kaydedilmiş oturum bulunmuyor.", color = StudioMuted)
            } else {
                records.forEach { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${r.participantName} • #${r.sessionId}", color = StudioWhite, fontWeight = FontWeight.Bold)
                            Text("Dikkat %${String.format(Locale.US, "%.1f", r.attentionScore)} • d'=${String.format(Locale.US, "%.2f", r.dPrime)} • RT ${r.meanRtMs.toInt()} ms • Hedef: ${r.targetSymbolLabel}", color = StudioMuted, fontSize = 11.5.sp)
                        }
                        OutlinedButton(onClick = { onSaveSinglePdf(r) }) { Text("PDF İndir", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopGamesGateScreen(onEnter: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp).background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ODAK OYUNLARI", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text("Önemli Not: Odak oyunlarını CPT testinden önce oynamak test performansını etkileyebilir. Oyunları test sonrasında oynamanız önerilir.", color = StudioSilver, fontSize = 12.5.sp, textAlign = TextAlign.Center)
            Button(onClick = onEnter, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) {
                Text("Anladım, Eriksen Flanker Egzersizini Aç", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun DesktopFlankerGameScreen(onBack: () -> Unit) {
    var centerRight by remember { mutableStateOf(Random.nextBoolean()) }
    var congruent by remember { mutableStateOf(Random.nextBoolean()) }
    var score by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }

    fun answer(choseRight: Boolean) {
        total++
        if (choseRight == centerRight) score++
        centerRight = Random.nextBoolean()
        congruent = Random.nextBoolean()
    }

    val centerArrow = if (centerRight) "→" else "←"
    val flankArrow = if (congruent) centerArrow else if (centerRight) "←" else "→"
    val rowLine = "$flankArrow  $flankArrow  $centerArrow  $flankArrow  $flankArrow"
    val flankOnly = "$flankArrow  $flankArrow  $flankArrow  $flankArrow  $flankArrow"

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("ERIKSEN FLANKER (3×5 MATRİS)", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Yalnızca TAM ORTADAKİ okun yönünü seçin.", color = StudioSilver, fontSize = 13.sp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(28.dp)) {
                Text(flankOnly, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text(rowLine, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text(flankOnly, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { answer(false) }, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("← SOL", fontWeight = FontWeight.Black, fontSize = 15.sp) }
                Button(onClick = { answer(true) }, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("SAĞ →", fontWeight = FontWeight.Black, fontSize = 15.sp) }
            }
            Text("Doğru: $score / $total", color = StudioSilver, fontSize = 12.sp)
            TextButton(onClick = onBack) { Text("Geri Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopStudioScreen(statusMessage: String, onCheckUpdate: () -> Unit) {
    val email = "sayinenes66123@gmail.com"
    val logo = remember {
        runCatching {
            val s = DesktopAudioEngine::class.java.getResourceAsStream("/images/studio_logo.png")
            if (s != null) loadImageBitmap(s) else null
        }.getOrNull()
    }
    val apps = listOf(
        "Odak-CPT" to "Çeldiricili sürekli performans testi, 20 stüdyo WAV sesi ve çevrimdışı PDF raporlama.",
        "KYKTagram" to "KYK ve kampüs yaşamını tek çatı altında toplayan sade ve hızlı topluluk uygulaması.",
        "SalyaKasa" to "İnternetsiz çalışan, gizlilik odaklı kişisel bütçe ve birikim asistanı.",
        "SalyaDpi" to "Yerel DNS/DoH yönetimi, bağlantı profilleri ve izleyici filtreleme aracı.",
        "Vara" to "Dikkat dağıtmayan monokrom günlük planlama ve düzen aracı.",
        "SpotLog" to "Konum, anı ve gözlem notlarını çevrimdışı saklayan sade günlük.",
        "SalyaBelge" to "Belge tarama, düzenleme, birleştirme ve PDF dışa aktarma stüdyosu."
    )

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (logo != null) {
                    Image(bitmap = logo, contentDescription = "Logo", modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)))
                }
                Text("SALYASÜMÜKOĞULLARI STUDIO", color = StudioWhite, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                Text("Sade, reklamsız, gizlilik ve yerel veri öncelikli yazılım ürünleri.", color = StudioMuted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { runCatching { Desktop.getDesktop().browse(URI("https://github.com/m4nyax")) } }) { Text("GitHub", color = StudioWhite) }
                    OutlinedButton(onClick = onCheckUpdate) { Text("Güncelleme Kontrolü", color = StudioWhite) }
                }
                if (statusMessage.isNotBlank()) Text(statusMessage, color = StudioWhite, fontSize = 11.5.sp)
            }

            apps.forEach { (title, desc) ->
                Column(modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(14.dp)) {
                    Text(title, color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(desc, color = StudioSilver, fontSize = 11.5.sp)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("İLETİŞİM", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(email, color = StudioWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { runCatching { Desktop.getDesktop().mail(URI("mailto:$email")) } }) { Text("E-posta Gönder", color = StudioWhite) }
                    TextButton(onClick = { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(email), null) }) { Text("Kopyala", color = StudioSilver) }
                }
            }

            Text(
                text = buildAnnotatedString {
                    append("Muhammed Enes ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = StudioWhite)) { append("SAYIN") }
                },
                color = StudioSilver,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
    }
}
