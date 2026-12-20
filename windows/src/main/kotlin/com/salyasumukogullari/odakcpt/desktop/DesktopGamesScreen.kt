package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class DesktopFocusGameType(
    val key: String,
    val badge: String,
    val title: String,
    val shortTitle: String,
    val skill: String,
    val durationLabel: String,
    val goal: String,
    val scoring: String,
    val tip: String,
    val shortcutHint: String,
    val steps: List<String>
) {
    SCHULTE(
        key = "schulte",
        badge = "5×5",
        title = "Schulte Tablosu",
        shortTitle = "Schulte",
        skill = "Görsel Tarama & Seçici Dikkat",
        durationLabel = "1–2 dk",
        goal = "Karışık 5×5 tablodaki sayıları 1'den 25'e kadar sırayla ve en kısa sürede bul.",
        scoring = "Tamamlama süresi (sn) ölçülür. Daha düşük süre ve daha az hata daha iyidir.",
        tip = "Gözlerini tek tek dolaştırmak yerine tablonun merkezine odaklanıp çevresel görüşünü kullan.",
        shortcutHint = "Fare ile tıkla",
        steps = listOf(
            "Üstteki Volt Limon hedef kutusundan sıradaki sayıyı oku.",
            "5×5 ızgarada o sayıyı bulup tıkla; bulunan sayılar söner ve hedef otomatik güncellenir.",
            "Dönen Mod'da tablo her doğru sayıdan sonra yumuşakça döner."
        )
    ),
    FLANKER(
        key = "flanker",
        badge = "←→",
        title = "Eriksen Flanker",
        shortTitle = "Flanker",
        skill = "Çeldirici Baskılama & Odak",
        durationLabel = "2 dk",
        goal = "Yanlardaki okları görmezden gelerek yalnızca ORTADAKİ okun yönünü seç.",
        scoring = "20 denemede isabet yüzdesi (%) ve ortalama tepki süresi (ms) kaydedilir.",
        tip = "Yan oklar bazen ters yöne bakar. Önce merkezdeki oka odaklan, sonra karar ver.",
        shortcutHint = "← / → veya A / D",
        steps = listOf(
            "Ortadaki 5 oklu dizide yalnızca tam ortadaki (3.) okun yönünü takip et.",
            "Sola bakıyorsa ← / A tuşuna, sağa bakıyorsa → / D tuşuna bas (veya tıkla).",
            "Hızdan önce doğruluğa odaklan; 20 deneme sonunda skorun kaydedilir."
        )
    ),
    STROOP(
        key = "stroop",
        badge = "S/S",
        title = "Konum Stroop Testi",
        shortTitle = "Stroop",
        skill = "Dürtü Kontrolü & Bilişsel Esneklik",
        durationLabel = "2 dk",
        goal = "Kelimenin ekranda nerede durduğunu değil, YAZDIĞI anlamı seç.",
        scoring = "20 denemede isabet yüzdesi (%) ve ortalama tepki süresi (ms) kaydedilir.",
        tip = "'SAĞ' kelimesi kutunun solunda görünse bile doğru cevap SAĞ'dır.",
        shortcutHint = "← / → veya A / D",
        steps = listOf(
            "Kutuda 'SOL' veya 'SAĞ' kelimesi rastgele sol ya da sağ tarafa yaslanır.",
            "Konum çeldiricisine kapılma; yalnızca kelimenin anlamına göre karar ver.",
            "Klavyede ← / → (veya A / D) tuşlarıyla ya da butonlarla yanıt ver."
        )
    ),
    TRAIL_MAKING(
        key = "trail",
        badge = "1-A",
        title = "İz Sürme (A & B)",
        shortTitle = "İz Sürme",
        skill = "Görev Değiştirme & İşlem Hızı",
        durationLabel = "2–3 dk",
        goal = "Bölüm A'da sayıları (1→12), Bölüm B'de bir sayı bir harf sırasını (1→A→2→B...) takip et.",
        scoring = "Tamamlama süresi (sn) ölçülür. Düşük süre ve sıfır hata hedeflenir.",
        tip = "Üstteki hedef kutusu sıradaki adımı gösterir; Bölüm B görev değiştirme hızını zorlar.",
        shortcutHint = "Fare ile tıkla",
        steps = listOf(
            "Bölüm A (1–12) veya Bölüm B (1-A-2-B) modunu seç.",
            "Üstteki büyük hedef kutusunda yazan öğeyi ızgarada bulup tıkla.",
            "Hatalı tıklamalar kaydedilir; 12 öğeyi eksiksiz tamamla."
        )
    ),
    SEQUENCE_MEMORY(
        key = "memory",
        badge = "3×3",
        title = "Sıra Hafızası",
        shortTitle = "Hafıza",
        skill = "Çalışma Belleği (Adaptif)",
        durationLabel = "3 dk",
        goal = "3×3 ızgarada sırayla yanan kareleri aklında tut ve aynı sırayla tekrar et.",
        scoring = "Ulaşılan maksimum seviye kaydedilir. Her doğru turda diziye 1 yeni kare eklenir.",
        tip = "Yanan kareleri 'sol üst, orta, sağ alt' gibi zihinsel desen olarak kodla.",
        shortcutHint = "1–9 tuşları veya fare",
        steps = listOf(
            "Durum 'İZLE' iken Volt Limon renginde yanan kareleri dikkatle takip et.",
            "Durum 'SENİN SIRAN' olduğunda kareleri aynı sırayla tıkla (veya 1–9 tuşlarına bas).",
            "Tek yanlışta tur biter; rekorun otomatik kaydedilir."
        )
    ),
    PVT(
        key = "pvt",
        badge = "ms",
        title = "PVT Refleks Sayacı",
        shortTitle = "PVT",
        skill = "Sürdürülen Dikkat & Uyanıklık",
        durationLabel = "2–3 dk",
        goal = "Bekleme alanı Volt Limon rengine dönüp sayaç başladığı anda hemen bas.",
        scoring = "8 turda ortalama tepki süresi (ms) ve 500 ms üstü gecikmeler (lapse) ölçülür.",
        tip = "Tahmin edip erken basma; erken basımlar sayılır ve dikkatin sürekliliğini bozar.",
        shortcutHint = "Space veya tıkla",
        steps = listOf(
            "Büyük tepki alanında 'BEKLE...' yazarken dokunma veya Space'e basma.",
            "Alan Volt Limon'a dönüp ms sayacı başladığı anda Space'e bas veya tıkla.",
            "8 tur sonunda ortalama tepki süren, erken basım ve lapse sayın gösterilir."
        )
    )
}

@Composable
fun DesktopGamesGateScreen(
    hasCompletedTest: Boolean,
    onGoToTest: () -> Unit,
    onEnter: () -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.Center) {
        DesktopCard(
            modifier = Modifier.widthIn(max = 580.dp).padding(24.dp),
            highlighted = false,
            padding = 28.dp,
            spacing = 14.dp
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                DesktopStatusBadge("AYRI MODÜL • 6 BİLİŞSEL EGZERSİZ", accent = true)
                DesktopSecondaryButton("Geri", onClick = onBack, height = 34.dp)
            }
            Text("ODAK OYUNLARI MERKEZİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VoltLemonSurface, RoundedCornerShape(14.dp))
                    .border(1.dp, VoltLemonBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ÖNEMLİ UYARI: TEST ÖNCESİ OYUN", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text(
                        "Odak oyunlarını d-CPT testi öncesinde oynamak pratik etkisi ve zihinsel yorgunluk oluşturarak test skorlarını etkileyebilir.",
                        color = StudioWhite,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                    Text(
                        if (hasCompletedTest) "Kayıtlı bir test oturumunuz mevcut. Dilerseniz şimdi egzersizlere geçebilirsiniz."
                        else "Önce d-CPT dikkat testini tamamlamanız, oyunları test sonrasında veya dinlenme aralarında oynamanız önerilir.",
                        color = StudioSilver,
                        fontSize = 11.5.sp
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DesktopSecondaryButton("Önce Test Merkezine Git", onClick = onGoToTest, modifier = Modifier.weight(1f), height = 46.dp)
                DesktopPrimaryButton(
                    text = if (hasCompletedTest) "Oyunları Aç" else "Anladım, Oyunları Aç",
                    onClick = onEnter,
                    modifier = Modifier.weight(1f),
                    height = 46.dp
                )
            }
        }
    }
}

@Composable
fun DesktopGamesHubScreen(
    audioEngine: DesktopAudioEngine,
    distractorsEnabled: Boolean,
    onToggleDistractors: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var activeGame by remember { mutableStateOf<DesktopFocusGameType?>(null) }
    var guideOpen by remember { mutableStateOf(false) }
    var guideSelected by remember { mutableStateOf<DesktopFocusGameType?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    if (guideOpen) {
        DesktopGameGuideScreen(
            initialGame = guideSelected,
            insideActiveGame = activeGame != null && guideSelected == activeGame,
            onPlayGame = { g -> guideOpen = false; activeGame = g },
            onClose = { guideOpen = false }
        )
        return
    }

    when (val g = activeGame) {
        DesktopFocusGameType.SCHULTE -> DesktopSchulteGame(
            distractorsEnabled = distractorsEnabled,
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { sec ->
                DesktopStorage.recordGamePlay(g.key, "${String.format(Locale.US, "%.1f", sec)} sn", sec, lowerIsBetter = true)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        DesktopFocusGameType.FLANKER -> DesktopFlankerGame(
            distractorsEnabled = distractorsEnabled,
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { acc, rt ->
                DesktopStorage.recordGamePlay(g.key, "%${acc.toInt()} • ${rt.toInt()} ms", acc, lowerIsBetter = false)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        DesktopFocusGameType.STROOP -> DesktopStroopGame(
            distractorsEnabled = distractorsEnabled,
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { acc, rt ->
                DesktopStorage.recordGamePlay(g.key, "%${acc.toInt()} • ${rt.toInt()} ms", acc, lowerIsBetter = false)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        DesktopFocusGameType.TRAIL_MAKING -> DesktopTrailMakingGame(
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { sec ->
                DesktopStorage.recordGamePlay(g.key, "${String.format(Locale.US, "%.1f", sec)} sn", sec, lowerIsBetter = true)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        DesktopFocusGameType.SEQUENCE_MEMORY -> DesktopSequenceMemoryGame(
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { maxLvl ->
                DesktopStorage.recordGamePlay(g.key, "Seviye $maxLvl", maxLvl.toDouble(), lowerIsBetter = false)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        DesktopFocusGameType.PVT -> DesktopPvtGame(
            audioEngine = audioEngine,
            onOpenGuide = { guideSelected = g; guideOpen = true },
            onFinish = { meanMs, lapses ->
                DesktopStorage.recordGamePlay(g.key, "${meanMs.toInt()} ms ($lapses lapse)", meanMs, lowerIsBetter = true)
                refreshKey++
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        null -> {
            val totalPlays = remember(refreshKey) { DesktopStorage.getGameTotalPlays() }
            val streakDays = remember(refreshKey) { DesktopStorage.getGameStreakDays() }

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
                            Text("ODAK OYUNLARI", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("6 bilimsel bilişsel egzersiz • Klavye & fare desteği • d-CPT'den ayrı skor kaydı", color = StudioMuted, fontSize = 12.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DesktopSecondaryButton("Nasıl Oynanır?", accent = true, onClick = { guideSelected = null; guideOpen = true })
                            DesktopSecondaryButton("Geri", onClick = onBack)
                        }
                    }

                    // Stats + Distractor Toggle Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DesktopMetricTile("Toplam Oturum", "$totalPlays", "Tamamlanan oyun", accent = true, modifier = Modifier.weight(1f))
                        DesktopMetricTile("Aktif Gün Serisi", "$streakDays gün", "Düzenli antrenman", modifier = Modifier.weight(1f))
                        Row(
                            modifier = Modifier
                                .weight(1.8f)
                                .background(StudioSurface, RoundedCornerShape(14.dp))
                                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Oyun İçi Sesli Çeldirici", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Schulte, Flanker ve Stroop sırasında rastgele ses çalar", color = StudioMuted, fontSize = 11.sp)
                            }
                            Switch(checked = distractorsEnabled, onCheckedChange = onToggleDistractors, colors = desktopSwitchColors())
                        }
                    }

                    // 2x3 Game Cards Grid
                    DesktopFocusGameType.entries.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            pair.forEach { game ->
                                val bestLabel = remember(refreshKey) { DesktopStorage.getGameBestLabel(game.key) }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(StudioSurface)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(18.dp))
                                        .clickable { activeGame = game }
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .background(VoltLemonSurface, RoundedCornerShape(11.dp))
                                                    .border(1.dp, VoltLemonBorder, RoundedCornerShape(11.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(game.badge, color = VoltLemon, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                            }
                                            Column {
                                                Text(game.title, color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 15.5.sp)
                                                Text(game.skill, color = StudioMuted, fontSize = 11.sp)
                                            }
                                        }
                                        DesktopStatusBadge(game.durationLabel)
                                    }
                                    Text(game.goal, color = StudioSilver, fontSize = 12.sp, lineHeight = 17.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(bestLabel, color = VoltLemon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(game.shortcutHint, color = StudioMuted, fontSize = 10.5.sp)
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
private fun DesktopGameTopBar(
    title: String,
    subtitle: String,
    onGuide: () -> Unit,
    onBack: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(title.uppercase(), color = VoltLemon, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
            Text(subtitle, color = StudioWhite, fontSize = 19.sp, fontWeight = FontWeight.Black)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DesktopSecondaryButton("Rehber", accent = true, onClick = onGuide, height = 38.dp)
            DesktopSecondaryButton("Oyunlara Dön", onClick = onBack, height = 38.dp)
        }
    }
}

// =====================================================================
// 1. SCHULTE TABLOSU (5x5 + DÖNEN MOD)
// =====================================================================
@Composable
private fun DesktopSchulteGame(
    distractorsEnabled: Boolean,
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Double) -> Unit,
    onBack: () -> Unit
) {
    var rotatingMode by remember { mutableStateOf(false) }
    var numbers by remember { mutableStateOf((1..25).shuffled()) }
    var nextTarget by remember { mutableIntStateOf(1) }
    var errors by remember { mutableIntStateOf(0) }
    var startMs by remember { mutableLongStateOf(0L) }
    var elapsedSec by remember { mutableStateOf(0.0) }
    var finished by remember { mutableStateOf(false) }
    var rotationDeg by remember { mutableStateOf(0f) }
    val animRot by animateFloatAsState(rotationDeg, tween(360))

    LaunchedEffect(startMs, finished) {
        while (startMs > 0L && !finished) {
            elapsedSec = (System.currentTimeMillis() - startMs) / 1000.0
            delay(80L)
        }
    }

    LaunchedEffect(distractorsEnabled, startMs, finished) {
        while (distractorsEnabled && startMs > 0L && !finished) {
            delay(Random.nextLong(2600L, 5200L))
            if (!finished) audioEngine.playRandom()
        }
    }

    fun reset(rot: Boolean) {
        rotatingMode = rot
        numbers = (1..25).shuffled()
        nextTarget = 1
        errors = 0
        startMs = 0L
        elapsedSec = 0.0
        finished = false
        rotationDeg = 0f
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DesktopGameTopBar("Schulte 5×5", "1'den 25'e Sıralı Görsel Tarama", onOpenGuide, onBack)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                DesktopMetricTile("Sıradaki Hedef", if (finished) "BİTTİ" else "$nextTarget", accent = true, modifier = Modifier.weight(1f))
                DesktopMetricTile("Süre", "${String.format(Locale.US, "%.1f", elapsedSec)} sn", modifier = Modifier.weight(1f))
                DesktopMetricTile("Hata", "$errors", modifier = Modifier.weight(0.8f))
                DesktopPillChip(if (rotatingMode) "Dönen Mod: AÇIK" else "Dönen Mod: KAPALI", rotatingMode, { reset(!rotatingMode) })
            }

            if (finished) {
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("TEBRİKLER — TABLO TAMAMLANDI!", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("Süre: ${String.format(Locale.US, "%.2f", elapsedSec)} saniye • Hata: $errors", color = StudioWhite, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet ve Çık", onClick = { onFinish(elapsedSec) })
                        DesktopSecondaryButton("Tekrar Oyna", onClick = { reset(rotatingMode) })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .rotate(animRot)
                        .background(StudioSurface, RoundedCornerShape(20.dp))
                        .border(1.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    numbers.chunked(5).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { n ->
                                val found = n < nextTarget
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (found) StudioObsidian else StudioSurfaceAlt)
                                        .border(1.dp, if (found) StudioBorder else StudioBorderStrong, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !found) {
                                            if (startMs == 0L) startMs = System.currentTimeMillis()
                                            if (n == nextTarget) {
                                                audioEngine.playFeedbackTone(true)
                                                if (nextTarget == 25) {
                                                    elapsedSec = (System.currentTimeMillis() - startMs) / 1000.0
                                                    finished = true
                                                } else {
                                                    nextTarget++
                                                    if (rotatingMode) rotationDeg += 90f
                                                }
                                            } else {
                                                errors++
                                                audioEngine.playFeedbackTone(false)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$n",
                                        color = if (found) StudioBorderStrong else StudioWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black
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

// =====================================================================
// 2. ERIKSEN FLANKER (20 TUR + KLAVYE ←/→ & A/D)
// =====================================================================
@Composable
private fun DesktopFlankerGame(
    distractorsEnabled: Boolean,
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val totalRounds = 20
    var round by remember { mutableIntStateOf(1) }
    var centerRight by remember { mutableStateOf(Random.nextBoolean()) }
    var congruent by remember { mutableStateOf(Random.nextBoolean()) }
    var hits by remember { mutableIntStateOf(0) }
    var rtSum by remember { mutableStateOf(0.0) }
    var rtCount by remember { mutableIntStateOf(0) }
    var trialStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var feedback by remember { mutableStateOf("Ortadaki okun yönünü seç (← / → veya A / D)") }
    var finished by remember { mutableStateOf(false) }
    val focusReq = remember { FocusRequester() }

    LaunchedEffect(Unit) { runCatching { focusReq.requestFocus() } }

    fun answer(choseRight: Boolean) {
        if (finished) return
        val rt = (System.currentTimeMillis() - trialStartMs).coerceAtLeast(80L).toDouble()
        val ok = choseRight == centerRight
        if (ok) {
            hits++; rtSum += rt; rtCount++
            feedback = "DOĞRU • ${rt.toInt()} ms"
        } else {
            feedback = "YANLIŞ — Ortadaki ok ${if (centerRight) "SAĞ" else "SOL"} idi"
        }
        audioEngine.playFeedbackTone(ok)
        if (distractorsEnabled && Random.nextFloat() < 0.35f) audioEngine.playRandom()

        if (round >= totalRounds) {
            finished = true
        } else {
            round++
            centerRight = Random.nextBoolean()
            congruent = Random.nextBoolean()
            trialStartMs = System.currentTimeMillis()
        }
    }

    val c = if (centerRight) "→" else "←"
    val f = if (congruent) c else if (centerRight) "←" else "→"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .focusRequester(focusReq)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown && !finished) {
                    when (ev.key) {
                        Key.DirectionLeft, Key.A -> { answer(false); true }
                        Key.DirectionRight, Key.D -> { answer(true); true }
                        else -> false
                    }
                } else false
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DesktopGameTopBar("Eriksen Flanker", "Çeldirici Okları Baskıla • 20 Deneme", onOpenGuide, onBack)

            LinearProgressIndicator(
                progress = { if (finished) 1f else (round - 1).toFloat() / totalRounds },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                color = VoltLemon,
                trackColor = StudioSurfaceAlt
            )

            if (finished) {
                val acc = hits * 100.0 / totalRounds
                val avgRt = if (rtCount > 0) rtSum / rtCount else 0.0
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("EGZERSİZ TAMAMLANDI", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("İsabet: %${acc.toInt()} ($hits/$totalRounds) • Ort. Tepki: ${avgRt.toInt()} ms", color = StudioWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet", onClick = { onFinish(acc, avgRt) })
                        DesktopSecondaryButton("Tekrar Oyna", onClick = {
                            round = 1; hits = 0; rtSum = 0.0; rtCount = 0; finished = false
                            trialStartMs = System.currentTimeMillis()
                        })
                    }
                }
            } else {
                Spacer(Modifier.height(14.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface, RoundedCornerShape(22.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(22.dp))
                        .padding(vertical = 38.dp)
                ) {
                    Text("TUR $round / $totalRounds", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(f, f, c, f, f).forEachIndexed { idx, arrow ->
                            Text(
                                arrow,
                                color = if (idx == 2) VoltLemon else StudioWhite,
                                fontSize = if (idx == 2) 56.sp else 46.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Box(modifier = Modifier.size(width = 36.dp, height = 3.dp).background(VoltLemon, RoundedCornerShape(2.dp)))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DesktopPrimaryButton("← SOL (A)", onClick = { answer(false) }, modifier = Modifier.weight(1f), height = 56.dp)
                    DesktopPrimaryButton("SAĞ → (D)", onClick = { answer(true) }, modifier = Modifier.weight(1f), height = 56.dp)
                }
                Text(feedback, color = StudioSilver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// =====================================================================
// 3. KONUM STROOP TESTİ (20 TUR + KLAVYE ←/→ & A/D)
// =====================================================================
@Composable
private fun DesktopStroopGame(
    distractorsEnabled: Boolean,
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val totalRounds = 20
    var round by remember { mutableIntStateOf(1) }
    var wordIsRight by remember { mutableStateOf(Random.nextBoolean()) }
    var positionedRight by remember { mutableStateOf(Random.nextBoolean()) }
    var hits by remember { mutableIntStateOf(0) }
    var rtSum by remember { mutableStateOf(0.0) }
    var rtCount by remember { mutableIntStateOf(0) }
    var trialStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var feedback by remember { mutableStateOf("Konuma değil, YAZAN KELİMEYE göre seç (← / →)") }
    var finished by remember { mutableStateOf(false) }
    val focusReq = remember { FocusRequester() }

    LaunchedEffect(Unit) { runCatching { focusReq.requestFocus() } }

    fun answer(choseRight: Boolean) {
        if (finished) return
        val rt = (System.currentTimeMillis() - trialStartMs).coerceAtLeast(80L).toDouble()
        val ok = choseRight == wordIsRight
        if (ok) {
            hits++; rtSum += rt; rtCount++
            feedback = "DOĞRU • ${rt.toInt()} ms"
        } else {
            feedback = "YANLIŞ — Kelime '${if (wordIsRight) "SAĞ" else "SOL"}' idi"
        }
        audioEngine.playFeedbackTone(ok)
        if (distractorsEnabled && Random.nextFloat() < 0.35f) audioEngine.playRandom()
        if (round >= totalRounds) finished = true
        else {
            round++
            wordIsRight = Random.nextBoolean()
            positionedRight = Random.nextBoolean()
            trialStartMs = System.currentTimeMillis()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .focusRequester(focusReq)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown && !finished) {
                    when (ev.key) {
                        Key.DirectionLeft, Key.A -> { answer(false); true }
                        Key.DirectionRight, Key.D -> { answer(true); true }
                        else -> false
                    }
                } else false
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DesktopGameTopBar("Konum Stroop", "Kelimenin Konumuna Değil Anlamına Odaklan • 20 Deneme", onOpenGuide, onBack)

            LinearProgressIndicator(
                progress = { if (finished) 1f else (round - 1).toFloat() / totalRounds },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                color = VoltLemon,
                trackColor = StudioSurfaceAlt
            )

            if (finished) {
                val acc = hits * 100.0 / totalRounds
                val avgRt = if (rtCount > 0) rtSum / rtCount else 0.0
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("STROOP TAMAMLANDI", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("İsabet: %${acc.toInt()} ($hits/$totalRounds) • Ort. Tepki: ${avgRt.toInt()} ms", color = StudioWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet", onClick = { onFinish(acc, avgRt) })
                        DesktopSecondaryButton("Tekrar Oyna", onClick = {
                            round = 1; hits = 0; rtSum = 0.0; rtCount = 0; finished = false
                            trialStartMs = System.currentTimeMillis()
                        })
                    }
                }
            } else {
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(StudioSurface, RoundedCornerShape(22.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(22.dp))
                        .padding(horizontal = 42.dp),
                    contentAlignment = if (positionedRight) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Text(
                        text = if (wordIsRight) "SAĞ" else "SOL",
                        color = VoltLemon,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DesktopPrimaryButton("← SOL (A)", onClick = { answer(false) }, modifier = Modifier.weight(1f), height = 56.dp)
                    DesktopPrimaryButton("SAĞ → (D)", onClick = { answer(true) }, modifier = Modifier.weight(1f), height = 56.dp)
                }
                Text(feedback, color = StudioSilver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// =====================================================================
// 4. İZ SÜRME (TRAIL MAKING A & B)
// =====================================================================
@Composable
private fun DesktopTrailMakingGame(
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Double) -> Unit,
    onBack: () -> Unit
) {
    var partB by remember { mutableStateOf(false) }
    val seq = remember(partB) {
        if (!partB) (1..12).map { "$it" }
        else listOf("1", "A", "2", "B", "3", "C", "4", "D", "5", "E", "6", "F")
    }
    var board by remember(partB) { mutableStateOf(seq.shuffled()) }
    var nextIdx by remember(partB) { mutableIntStateOf(0) }
    var errors by remember(partB) { mutableIntStateOf(0) }
    var startMs by remember(partB) { mutableLongStateOf(0L) }
    var elapsedSec by remember(partB) { mutableStateOf(0.0) }
    var finished by remember(partB) { mutableStateOf(false) }

    LaunchedEffect(startMs, finished) {
        while (startMs > 0L && !finished) {
            elapsedSec = (System.currentTimeMillis() - startMs) / 1000.0
            delay(80L)
        }
    }

    fun reset(b: Boolean) {
        partB = b
        val s = if (!b) (1..12).map { "$it" } else listOf("1", "A", "2", "B", "3", "C", "4", "D", "5", "E", "6", "F")
        board = s.shuffled()
        nextIdx = 0; errors = 0; startMs = 0L; elapsedSec = 0.0; finished = false
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DesktopGameTopBar("İz Sürme (A & B)", "Bilişsel Esneklik & Görev Değiştirme", onOpenGuide, onBack)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                DesktopPillChip("Bölüm A (1→12)", !partB, { reset(false) })
                DesktopPillChip("Bölüm B (1→A→2→B)", partB, { reset(true) })
                Spacer(Modifier.weight(1f))
                DesktopStatusBadge(if (finished) "TAMAMLANDI" else "SIRADAKİ: ${seq[nextIdx]}", accent = true)
                DesktopStatusBadge("${String.format(Locale.US, "%.1f", elapsedSec)} sn • $errors hata")
            }

            if (finished) {
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("İZ SÜRME TAMAMLANDI!", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("Süre: ${String.format(Locale.US, "%.2f", elapsedSec)} sn • Hata: $errors", color = StudioWhite, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet", onClick = { onFinish(elapsedSec) })
                        DesktopSecondaryButton("Tekrar Oyna", onClick = { reset(partB) })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .background(StudioSurface, RoundedCornerShape(20.dp))
                        .border(1.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    board.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { label ->
                                val idxInSeq = seq.indexOf(label)
                                val done = idxInSeq < nextIdx
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (done) VoltLemonSurface else StudioSurfaceAlt)
                                        .border(1.2.dp, if (done) VoltLemonBorder else StudioBorderStrong, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !done) {
                                            if (startMs == 0L) startMs = System.currentTimeMillis()
                                            if (label == seq[nextIdx]) {
                                                audioEngine.playFeedbackTone(true)
                                                if (nextIdx == seq.lastIndex) {
                                                    elapsedSec = (System.currentTimeMillis() - startMs) / 1000.0
                                                    finished = true
                                                } else nextIdx++
                                            } else {
                                                errors++
                                                audioEngine.playFeedbackTone(false)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = if (done) VoltLemon else StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// 5. SIRA HAFIZASI (3x3 ADAPTİF + 1-9 KLAVYE)
// =====================================================================
@Composable
private fun DesktopSequenceMemoryGame(
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Int) -> Unit,
    onBack: () -> Unit
) {
    var level by remember { mutableIntStateOf(1) }
    var sequence by remember { mutableStateOf(listOf(Random.nextInt(9))) }
    var showing by remember { mutableStateOf(true) }
    var litCell by remember { mutableIntStateOf(-1) }
    var userStep by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusReq = remember { FocusRequester() }

    LaunchedEffect(Unit) { runCatching { focusReq.requestFocus() } }

    LaunchedEffect(sequence) {
        showing = true
        userStep = 0
        delay(450L)
        for (cell in sequence) {
            litCell = cell
            audioEngine.playFeedbackTone(true)
            delay(500L)
            litCell = -1
            delay(180L)
        }
        showing = false
    }

    fun tapCell(idx: Int) {
        if (showing || gameOver) return
        if (idx == sequence[userStep]) {
            scope.launch {
                litCell = idx
                audioEngine.playFeedbackTone(true)
                delay(180L)
                litCell = -1
            }
            if (userStep == sequence.lastIndex) {
                level++
                sequence = sequence + Random.nextInt(9)
            } else {
                userStep++
            }
        } else {
            audioEngine.playFeedbackTone(false)
            gameOver = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .focusRequester(focusReq)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown && !showing && !gameOver) {
                    val idx = when (ev.key) {
                        Key.One, Key.NumPad1 -> 0; Key.Two, Key.NumPad2 -> 1; Key.Three, Key.NumPad3 -> 2
                        Key.Four, Key.NumPad4 -> 3; Key.Five, Key.NumPad5 -> 4; Key.Six, Key.NumPad6 -> 5
                        Key.Seven, Key.NumPad7 -> 6; Key.Eight, Key.NumPad8 -> 7; Key.Nine, Key.NumPad9 -> 8
                        else -> -1
                    }
                    if (idx >= 0) { tapCell(idx); true } else false
                } else false
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DesktopGameTopBar("Sıra Hafızası", "3×3 Çalışma Belleği (1–9 tuşları veya fare)", onOpenGuide, onBack)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                DesktopStatusBadge("SEVİYE $level", accent = true)
                DesktopStatusBadge(
                    text = when {
                        gameOver -> "TUR BİTTİ"
                        showing -> "İZLE..."
                        else -> "SENİN SIRAN (${userStep}/${sequence.size})"
                    },
                    danger = gameOver
                )
            }

            if (gameOver) {
                val achieved = (level - 1).coerceAtLeast(1)
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("OYUN BİTTİ — ULAŞILAN SEVİYE: $achieved", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet", onClick = { onFinish(achieved) })
                        DesktopSecondaryButton("Tekrar Başla", onClick = {
                            level = 1; gameOver = false; sequence = listOf(Random.nextInt(9))
                        })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .background(StudioSurface, RoundedCornerShape(22.dp))
                        .border(1.dp, StudioBorderStrong, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    (0 until 3).forEach { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            (0 until 3).forEach { c ->
                                val idx = r * 3 + c
                                val lit = litCell == idx
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (lit) VoltLemon else StudioSurfaceAlt)
                                        .border(1.5.dp, if (lit) VoltLemonBright else StudioBorderStrong, RoundedCornerShape(16.dp))
                                        .clickable(enabled = !showing) { tapCell(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${idx + 1}", color = if (lit) StudioBlack else StudioMuted, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// 6. PVT REFLEKS SAYACI (8 TUR + SPACEBAR MS ÖLÇÜMÜ)
// =====================================================================
@Composable
private fun DesktopPvtGame(
    audioEngine: DesktopAudioEngine,
    onOpenGuide: () -> Unit,
    onFinish: (Double, Int) -> Unit,
    onBack: () -> Unit
) {
    val totalTrials = 8
    var trial by remember { mutableIntStateOf(1) }
    var state by remember { mutableStateOf("WAIT") } // WAIT, GO, FEEDBACK, DONE
    var goStartNano by remember { mutableLongStateOf(0L) }
    var liveMs by remember { mutableLongStateOf(0L) }
    var rts by remember { mutableStateOf(listOf<Double>()) }
    var earlyPresses by remember { mutableIntStateOf(0) }
    var lastMsg by remember { mutableStateOf("Alan Volt Limon'a dönünce hemen SPACE'e bas veya tıkla.") }
    val focusReq = remember { FocusRequester() }

    LaunchedEffect(Unit) { runCatching { focusReq.requestFocus() } }

    LaunchedEffect(trial, state) {
        if (state == "WAIT") {
            delay(Random.nextLong(1400L, 4200L))
            goStartNano = System.nanoTime()
            liveMs = 0L
            state = "GO"
        } else if (state == "GO") {
            while (state == "GO") {
                liveMs = (System.nanoTime() - goStartNano) / 1_000_000L
                delay(16L)
            }
        } else if (state == "FEEDBACK") {
            delay(950L)
            if (trial >= totalTrials) state = "DONE"
            else { trial++; state = "WAIT" }
        }
    }

    fun trigger() {
        when (state) {
            "WAIT" -> {
                earlyPresses++
                audioEngine.playFeedbackTone(false)
                lastMsg = "ERKEN BASIM! Yeşil/Volt Limon olmadan basma."
            }
            "GO" -> {
                val rt = ((System.nanoTime() - goStartNano) / 1_000_000.0).coerceAtLeast(90.0)
                rts = rts + rt
                audioEngine.playFeedbackTone(rt < 500.0)
                lastMsg = if (rt >= 500.0) "${rt.toInt()} ms (LAPSE >500 ms)" else "${rt.toInt()} ms — HARİKA!"
                state = "FEEDBACK"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .focusRequester(focusReq)
            .focusable()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown && (ev.key == Key.Spacebar || ev.key == Key.Enter) && state != "DONE") {
                    trigger(); true
                } else false
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DesktopGameTopBar("PVT Refleks Sayacı", "Sürdürülen Uyanıklık • 8 Tur • Space / Tıkla", onOpenGuide, onBack)

            LinearProgressIndicator(
                progress = { if (state == "DONE") 1f else (trial - 1).toFloat() / totalTrials },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                color = VoltLemon,
                trackColor = StudioSurfaceAlt
            )

            if (state == "DONE") {
                val avg = if (rts.isNotEmpty()) rts.average() else 0.0
                val lapses = rts.count { it >= 500.0 }
                DesktopCard(highlighted = true, padding = 24.dp) {
                    Text("PVT TAMAMLANDI", color = VoltLemon, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("Ortalama Tepki: ${avg.toInt()} ms • Lapse (>500 ms): $lapses • Erken Basım: $earlyPresses", color = StudioWhite, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopPrimaryButton("Skoru Kaydet", onClick = { onFinish(avg, lapses) })
                        DesktopSecondaryButton("Tekrar Oyna", onClick = {
                            trial = 1; rts = emptyList(); earlyPresses = 0; state = "WAIT"
                        })
                    }
                }
            } else {
                val isGo = state == "GO"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (isGo) VoltLemon else StudioSurface)
                        .border(2.dp, if (isGo) VoltLemonBright else StudioBorderStrong, RoundedCornerShape(26.dp))
                        .clickable { trigger() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when (state) {
                                "GO" -> "${liveMs} ms"
                                "FEEDBACK" -> lastMsg
                                else -> "BEKLE..."
                            },
                            color = if (isGo) StudioBlack else StudioWhite,
                            fontSize = if (isGo) 56.sp else 28.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isGo) "ŞİMDİ BAS! (SPACE / TIKLA)" else "Tur $trial / $totalTrials • Erken basım: $earlyPresses",
                            color = if (isGo) StudioBlack else StudioMuted,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// NASIL OYNANIR? REHBER SAYFASI (PC)
// =====================================================================
@Composable
fun DesktopGameGuideScreen(
    initialGame: DesktopFocusGameType?,
    insideActiveGame: Boolean,
    onPlayGame: (DesktopFocusGameType) -> Unit,
    onClose: () -> Unit
) {
    var filter by remember(initialGame) { mutableStateOf(initialGame) }
    val shown = if (filter == null) DesktopFocusGameType.entries else listOf(filter!!)

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("OYUN REHBERİ", color = VoltLemon, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                    Text("NASIL OYNANIR?", color = StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black)
                }
                DesktopSecondaryButton(if (insideActiveGame) "Oyuna Dön" else "Geri", onClick = onClose)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DesktopPillChip("Tümü", filter == null, { filter = null })
                DesktopFocusGameType.entries.forEach { g ->
                    DesktopPillChip(g.shortTitle, filter == g, { filter = g })
                }
            }

            shown.forEach { game ->
                DesktopCard(padding = 20.dp, spacing = 10.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DesktopStatusBadge(game.badge, accent = true)
                            Text(game.title, color = StudioWhite, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text("• ${game.skill}", color = StudioMuted, fontSize = 12.sp)
                        }
                        DesktopStatusBadge(game.shortcutHint)
                    }
                    Text(game.goal, color = StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Skorlama: ${game.scoring}", color = StudioSilver, fontSize = 12.sp)
                    game.steps.forEachIndexed { idx, step ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Box(modifier = Modifier.size(20.dp).background(VoltLemonSurface, CircleShape).border(1.dp, VoltLemonBorder, CircleShape), contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            Text(step, color = StudioSilver, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                    Text("İpucu: ${game.tip}", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        DesktopPrimaryButton(
                            text = if (insideActiveGame && filter == game) "Oyuna Dön" else "Bu Oyunu Oyna",
                            onClick = { if (insideActiveGame && filter == game) onClose() else onPlayGame(game) },
                            height = 40.dp
                        )
                    }
                }
            }
        }
    }
}
