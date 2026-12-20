package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import kotlin.math.ln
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
    onOpenGames: () -> Unit,
    onOpenDistractorLab: () -> Unit,
    onStartTest: () -> Unit
) {
    val targets = remember { DesktopStimulus.entries.filter { it.isTarget } }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ODAK", color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("d-CPT Test Merkezi v$APP_VERSION • F11 Tam Ekran • Space / Enter • Ctrl+B Hızlı Not", color = StudioMuted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenGames, shape = RoundedCornerShape(8.dp)) {
                            Text("Odak Oyunları (6 Egzersiz)", color = StudioWhite, fontSize = 11.5.sp)
                        }
                        OutlinedButton(onClick = onOpenDistractorLab, shape = RoundedCornerShape(8.dp)) {
                            Text("Çeldirici Lab (20 Ses + 6 Görsel)", color = StudioSilver, fontSize = 11.5.sp)
                        }
                    }
                }
                DesktopStimulusCard(symbol = target, cardSize = 92.dp)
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

            // Target (ALL 10 shapes in 5+5) & Test Parameters Card
            Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("TEST AYARLARI (10 HEDEF ŞEKİL)", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                targets.chunked(5).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { sym ->
                            val sel = target == sym
                            OutlinedButton(
                                onClick = { onTarget(sym) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    sym.label.removePrefix("Dolu "),
                                    color = if (sel) StudioWhite else StudioMuted,
                                    fontWeight = if (sel) FontWeight.Black else FontWeight.Normal,
                                    fontSize = 11.5.sp
                                )
                            }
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
                    Text("Çeldirici Ses: %${(volume * 100).toInt()}", color = StudioSilver, fontSize = 12.sp, modifier = Modifier.width(136.dp))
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
                "Tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip/değerlendirme aracıdır. Tüm veriler yalnızca bu bilgisayarda (%APPDATA%\\Odak) saklanır.",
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
    var distractorProgress by remember { mutableFloatStateOf(0f) }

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

    LaunchedEffect(distractorActive, distractorSeed) {
        if (!distractorActive) return@LaunchedEffect
        distractorProgress = 0f
        var step = 0
        while (distractorActive && step < 44) {
            distractorProgress = (step / 44f).coerceIn(0f, 1f)
            delay(24L)
            step++
        }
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

        DesktopAdhdStorage.markFocusDayCompleted()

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

        // Layered vector + 3D perspective distractor layer matching Android quality
        if (distractorActive) {
            DesktopVisualDistractorCanvas(
                kindIndex = distractorSeed,
                progress = distractorProgress,
                phase = phase
            )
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
                OutlinedButton(onClick = onBack) { Text("Test Merkezine Dön", color = StudioWhite) }
            }
        }
    }
}

@Composable
fun DesktopHistoryScreen(
    records: List<DesktopSessionRecord>,
    statusMessage: String,
    onOpenTrends: () -> Unit,
    onSaveSinglePdf: (DesktopSessionRecord) -> Unit,
    onSaveComparisonPdf: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("RAPOR ARŞİVİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenTrends) { Text("Trend Grafiği (7g/30g/Tümü)", color = StudioWhite, fontSize = 12.sp) }
                    if (records.size >= 2) {
                        OutlinedButton(onClick = onSaveComparisonPdf) { Text("Son 2 Testi Karşılaştırmalı PDF", color = StudioWhite, fontSize = 12.sp) }
                    }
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
fun DesktopGamesGateScreen(onEnter: () -> Unit, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 540.dp).background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ODAK OYUNLARI (6 EGZERSİZ)", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(
                "Önemli Not: Odak oyunlarını d-CPT testinden önce oynamak test performansını etkileyebilir. Oyunları test sonrasında veya dinlenme aralarında oynamanız önerilir.",
                color = StudioSilver,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onBack) { Text("Geri", color = StudioSilver) }
                Button(onClick = onEnter, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) {
                    Text("Anladım, Oyunları Aç", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun DesktopGamesHubScreen(onBack: () -> Unit) {
    var activeGame by remember { mutableIntStateOf(0) } // 0=Menu, 1=Flanker, 2=GoNoGo, 3=DigitSpan, 4=Stroop, 5=VisualSearch, 6=Rhythm
    val titles = listOf(
        1 to ("Eriksen Flanker (3×5)" to "Çevredeki çeldirici oklara aldırmadan tam ortadaki okun yönünü seç."),
        2 to ("Go / No-Go" to "Yeşil/Beyaz uyarıcı gelince bas, Kırmızı dur işaretinde elini çek."),
        3 to ("Sayı Dizisi (Working Memory)" to "Kısa süre görünen sayı dizisini aklında tutup doğru gir."),
        4 to ("Stroop Renk Testi" to "Kelimenin anlamına değil, yazıldığı RENGİNE göre hızlıca karar ver."),
        5 to ("Görsel Arama" to "Benzer semboller arasındaki farklı hedefi en hızlı şekilde bul."),
        6 to ("Ritim Sabrı" to "Hedef süre dolduğunda sabırla bekleyip tam anında dokun.")
    )

    if (activeGame == 0) {
        Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ODAK OYUNLARI MERKEZİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    OutlinedButton(onClick = onBack) { Text("Geri Dön", color = StudioWhite) }
                }
                titles.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { (id, info) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(StudioSurface, RoundedCornerShape(14.dp))
                                    .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                                    .clickable { activeGame = id }
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(info.first, color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(info.second, color = StudioSilver, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    when (activeGame) {
        1 -> DesktopFlankerGameScreen { activeGame = 0 }
        2 -> DesktopGoNoGoGameScreen { activeGame = 0 }
        3 -> DesktopDigitSpanGameScreen { activeGame = 0 }
        4 -> DesktopStroopGameScreen { activeGame = 0 }
        5 -> DesktopVisualSearchGameScreen { activeGame = 0 }
        else -> DesktopRhythmGameScreen { activeGame = 0 }
    }
}

@Composable
fun DesktopFlankerGameScreen(onBack: () -> Unit) {
    var centerRight by remember { mutableStateOf(Random.nextBoolean()) }
    var congruent by remember { mutableStateOf(Random.nextBoolean()) }
    var score by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    fun answer(choseRight: Boolean) {
        total++; if (choseRight == centerRight) score++
        centerRight = Random.nextBoolean(); congruent = Random.nextBoolean()
    }
    val c = if (centerRight) "→" else "←"
    val f = if (congruent) c else if (centerRight) "←" else "→"
    val rowLine = "$f  $f  $c  $f  $f"
    val flankOnly = "$f  $f  $f  $f  $f"
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("ERIKSEN FLANKER (3×5 MATRİS)", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)).padding(28.dp)) {
                Text(flankOnly, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text(rowLine, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text(flankOnly, color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { answer(false) }, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("← SOL", fontWeight = FontWeight.Black) }
                Button(onClick = { answer(true) }, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("SAĞ →", fontWeight = FontWeight.Black) }
            }
            Text("Doğru: $score / $total", color = StudioSilver, fontSize = 12.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopGoNoGoGameScreen(onBack: () -> Unit) {
    var isGo by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var errors by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1300L)
            isGo = Random.nextFloat() < 0.7f
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("GO / NO-GO", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Box(
                modifier = Modifier.size(190.dp).background(if (isGo) StudioWhite else Color(0xFFDC2626), RoundedCornerShape(95.dp)).clickable {
                    if (isGo) score++ else errors++
                    isGo = Random.nextFloat() < 0.7f
                },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isGo) "BAS" else "DUR", color = if (isGo) StudioBlack else StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
            }
            Text("İsabet: $score • Dürtüsel Hata: $errors", color = StudioSilver, fontSize = 12.5.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopDigitSpanGameScreen(onBack: () -> Unit) {
    var level by remember { mutableIntStateOf(4) }
    var seq by remember { mutableStateOf(List(4) { Random.nextInt(1, 10) }.joinToString("")) }
    var showing by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    LaunchedEffect(seq) {
        showing = true
        delay(2200L)
        showing = false
    }
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.widthIn(max = 420.dp)) {
            Text("SAYI DİZİSİ ($level HANE)", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Box(modifier = Modifier.fillMaxWidth().height(90.dp).background(StudioSurface, RoundedCornerShape(16.dp)).border(1.dp, StudioBorder, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Text(if (showing) seq.toCharArray().joinToString("  ") else "• ".repeat(level), color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            OutlinedTextField(value = input, onValueChange = { if (it.all(Char::isDigit)) input = it }, label = { Text("Gördüğünüz sayıyı girin") }, singleLine = true)
            Button(
                onClick = {
                    if (input == seq) { level = (level + 1).coerceAtMost(9); msg = "Doğru! Seviye arttı." }
                    else { level = (level - 1).coerceAtLeast(3); msg = "Yanlış (Doğrusu: $seq)" }
                    input = ""
                    seq = List(level) { Random.nextInt(1, 10) }.joinToString("")
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) { Text("Kontrol Et", fontWeight = FontWeight.Black) }
            if (msg.isNotBlank()) Text(msg, color = StudioSilver, fontSize = 12.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopStroopGameScreen(onBack: () -> Unit) {
    val palette = listOf("KIRMIZI" to Color(0xFFEF4444), "MAVİ" to Color(0xFF3B82F6), "YEŞİL" to Color(0xFF10B981), "SARI" to Color(0xFFFACC15))
    var wordIdx by remember { mutableIntStateOf(0) }
    var colorIdx by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    fun pick(idx: Int) {
        total++; if (idx == colorIdx) score++
        wordIdx = Random.nextInt(palette.size)
        colorIdx = Random.nextInt(palette.size)
    }
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("STROOP RENK TESTİ (YAZININ RENGİNİ SEÇ)", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text(palette[wordIdx].first, color = palette[colorIdx].second, fontSize = 46.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                palette.forEachIndexed { i, (label, _) ->
                    OutlinedButton(onClick = { pick(i) }) { Text(label, color = StudioWhite, fontWeight = FontWeight.Bold) }
                }
            }
            Text("Doğru: $score / $total", color = StudioSilver, fontSize = 12.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopVisualSearchGameScreen(onBack: () -> Unit) {
    var oddIdx by remember { mutableIntStateOf(Random.nextInt(16)) }
    var score by remember { mutableIntStateOf(0) }
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("GÖRSEL ARAMA — FARKLI OLANI BUL", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            (0 until 4).forEach { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0 until 4).forEach { c ->
                        val idx = r * 4 + c
                        val isOdd = idx == oddIdx
                        Box(
                            modifier = Modifier.size(64.dp).background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).clickable {
                                if (isOdd) { score++; oddIdx = Random.nextInt(16) }
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isOdd) "◆" else "◇", color = StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Text("Bulunan: $score", color = StudioSilver, fontSize = 12.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
        }
    }
}

@Composable
fun DesktopRhythmGameScreen(onBack: () -> Unit) {
    var waiting by remember { mutableStateOf(false) }
    var targetMs by remember { mutableIntStateOf(3000) }
    var startNano by remember { mutableStateOf(0L) }
    var feedback by remember { mutableStateOf("Başlat'a bas, $targetMs ms geçtiğini hissettiğinde Dur'a bas.") }
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("RİTİM SABRI (ZAMAN ALGISI)", color = StudioMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text("Hedef Süre: ${targetMs / 1000} saniye", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Button(
                onClick = {
                    if (!waiting) {
                        waiting = true
                        startNano = System.nanoTime()
                        feedback = "Bekle... tam zamanı gelince tekrar bas."
                    } else {
                        val elapsedMs = ((System.nanoTime() - startNano) / 1_000_000L).toInt()
                        val diff = abs(elapsedMs - targetMs)
                        waiting = false
                        feedback = "Senin süren: $elapsedMs ms (Sapma: ${diff} ms)"
                        targetMs = listOf(2000, 3000, 4000, 5000).random()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) { Text(if (waiting) "DUR!" else "BAŞLAT", fontWeight = FontWeight.Black, fontSize = 16.sp) }
            Text(feedback, color = StudioSilver, fontSize = 12.5.sp)
            TextButton(onClick = onBack) { Text("Oyunlara Dön", color = StudioMuted) }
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
        "Odak (v$APP_VERSION)" to "DEHB günlük yaşam asistanı, d-CPT testi, 4 kanallı ses mikseri, 20 stüdyo WAV ve çevrimdışı PDF raporlama.",
        "KYKTagram" to "KYK ve kampüs yaşamını tek çatı altında toplayan sade ve hızlı topluluk uygulaması.",
        "SalyaKasa" to "İnternetsiz çalışan, gizlilik odaklı kişisel bütçe ve birikim asistanı.",
        "SalyaDpi" to "Yerel DNS/DoH yönetimi, bağlantı profilleri ve izleyici filtreleme aracı.",
        "Vara" to "Dikkat dağıtmayan monokrom günlük planlama ve düzen aracı.",
        "SpotLog" to "Konum, anı ve gözlem notlarını çevrimdışı saklayan sade günlük.",
        "SalyaBelge" to "Belge tarama, düzenleme, birleştirme ve PDF dışa aktarma stüdyosu."
    )

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 780.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
