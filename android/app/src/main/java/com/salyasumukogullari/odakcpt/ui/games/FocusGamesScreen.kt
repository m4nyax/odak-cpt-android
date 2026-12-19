package com.salyasumukogullari.odakcpt.ui.games

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.GameStatsStorage
import com.salyasumukogullari.odakcpt.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

enum class FocusGameType(
    val key: String,
    val badge: String,
    val title: String,
    val shortTitle: String,
    val skill: String,
    val durationLabel: String,
    val goal: String,
    val scoring: String,
    val tip: String,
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
        steps = listOf(
            "Tablonun üstündeki büyük beyaz hedef kutusundan bulunacak sayıyı oku.",
            "5×5 ızgarada o sayıyı bulup dokun; bulunan sayılar söner ve hedef otomatik güncellenir.",
            "Dönen Mod'da tablo her doğru sayıdan sonra yumuşakça döner; odak ve taramayı zorlaştırır."
        )
    ),
    FLANKER(
        key = "flanker",
        badge = "←→",
        title = "Eriksen Flanker",
        shortTitle = "Flanker",
        skill = "Çeldirici Baskılama & Odak",
        durationLabel = "2 dk",
        goal = "Yanlardaki okları görmezden gelerek yalnızca ORTADAKİ okun yönüne bas.",
        scoring = "İsabet yüzdesi (%) ve ortalama tepki süresi (ms) kaydedilir. 20 denemeden oluşur.",
        tip = "Yan oklar bazen ters yöne bakar. Önce merkezdeki küçük çizgiye bak, sonra karar ver.",
        steps = listOf(
            "Ekranın ortasındaki 5 oklu dizide yalnızca tam ortadaki (3.) okun yönünü takip et.",
            "Ortadaki ok sola (←) bakıyorsa SOL, sağa (→) bakıyorsa SAĞ butonuna dokun.",
            "Hızdan önce doğruluğa odaklan; her cevaptan sonra kısa geri bildirim görünür."
        )
    ),
    STROOP(
        key = "stroop",
        badge = "S/S",
        title = "Siyah-Beyaz Stroop",
        shortTitle = "Stroop",
        skill = "Dürtü Kontrolü & Bilişsel Esneklik",
        durationLabel = "2 dk",
        goal = "Kelimenin ekranda nerede durduğunu değil, YAZDIĞI anlamı seç.",
        scoring = "İsabet yüzdesi (%) ve ortalama tepki süresi (ms) kaydedilir. 20 denemeden oluşur.",
        tip = "Örneğin 'SAĞ' kelimesi kutunun solunda görünse bile doğru cevap SAĞ'dır.",
        steps = listOf(
            "Ekrandaki kutuda 'SOL' veya 'SAĞ' kelimesi rastgele sol ya da sağ tarafa yaslanır.",
            "Konumun oluşturduğu çeldiriciye kapılma; yalnızca kelimenin kendisine göre karar ver.",
            "Alttaki SOL veya SAĞ butonuna mümkün olduğunca hızlı ve doğru dokun."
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
        scoring = "Tamamlama süresi (sn) ölçülür. Daha düşük süre ve sıfıra yakın hata hedeflenir.",
        tip = "Üstteki 'Sıradaki' kutusunda hem mevcut hedef hem de önceki/sonraki adım zinciri gösterilir.",
        steps = listOf(
            "Bölüm A (1–12) veya Bölüm B (1-A-2-B) modunu seç; mod değişince tablo yeniden karışır.",
            "Üstteki büyük beyaz kutuda yazan hedefi kartlar arasında bulup dokun.",
            "Yanlış karta basarsan kart kısa süre uyarılır ve hata sayacı artar; doğru sırayı takip et."
        )
    ),
    SEQUENCE_MEMORY(
        key = "memory",
        badge = "3×3",
        title = "Sıra Hafızası",
        shortTitle = "Hafıza",
        skill = "Çalışma Belleği (Adaptif)",
        durationLabel = "3 dk",
        goal = "3×3 ızgarada sırayla yanan kareleri aklında tut ve aynı sırayla dokun.",
        scoring = "Ulaşılan maksimum seviye kaydedilir. Her doğru turda diziye 1 yeni kare eklenir.",
        tip = "Yanan kareleri kendi içinde konum olarak (ör. 'sol üst, orta, sağ alt') kodlamak hatırlamayı kolaylaştırır.",
        steps = listOf(
            "Üstteki durum rozeti 'İZLE' iken yanan beyaz kareleri dikkatle takip et.",
            "Rozet 'SENİN SIRAN' olduğunda kareleri aynı sırayla dokun; alttaki noktalar kalan adımı gösterir.",
            "Tek bir yanlış dokunuşta tur biter; skoru kaydedebilir veya hemen tekrar deneyebilirsin."
        )
    ),
    PVT(
        key = "pvt",
        badge = "ms",
        title = "PVT Refleks Sayacı",
        shortTitle = "PVT",
        skill = "Sürdürülen Dikkat & Uyanıklık",
        durationLabel = "2–3 dk",
        goal = "Bekleme ekranı beyaza dönüp sayaç başladığı anda tepki alanına hemen dokun.",
        scoring = "Ortalama tepki süresi (ms) ve 500 ms üstü gecikmeler (lapse) ölçülür. 8 tur sürer.",
        tip = "Tahmin edip erken basma; erken basımlar sayılır ve dikkatinin sürekliliğini ölçmeyi bozar.",
        steps = listOf(
            "Üst çubuğun altındaki büyük tepki alanında 'BEKLE...' yazısı görünürken dokunma.",
            "Alan beyaza dönüp milisaniye sayacı başladığında mümkün olan en hızlı şekilde dokun.",
            "8 tur sonunda ortalama tepki süren, erken basım ve lapse (>500 ms) sayın gösterilir."
        )
    )
}

@Composable
fun GamesHubScreen(
    stats: GameStatsStorage,
    distractorsEnabled: Boolean,
    onToggleDistractors: (Boolean) -> Unit,
    onPlayDistractor: () -> Unit,
    onPlayFeedback: (Boolean) -> Unit = {},
    onBack: () -> Unit
) {
    var activeGame by remember { mutableStateOf<FocusGameType?>(null) }
    var guideOpen by remember { mutableStateOf(false) }
    var guideSelected by remember { mutableStateOf<FocusGameType?>(null) }

    BackHandler(enabled = guideOpen || activeGame != null) {
        when {
            guideOpen -> guideOpen = false
            activeGame != null -> activeGame = null
        }
    }

    if (guideOpen) {
        GameGuideScreen(
            initialGame = guideSelected,
            onPlayGame = { game ->
                guideOpen = false
                activeGame = game
            },
            onClose = { guideOpen = false },
            insideActiveGame = activeGame != null && guideSelected == activeGame
        )
        return
    }

    when (val g = activeGame) {
        FocusGameType.SCHULTE -> SchulteGameScreen(
            distractorsEnabled = distractorsEnabled,
            onPlayDistractor = onPlayDistractor,
            onPlayFeedback = onPlayFeedback,
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { sec ->
                stats.recordPlay(g.key, "${String.format(Locale.US, "%.1f", sec)} sn", sec, lowerIsBetter = true)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        FocusGameType.FLANKER -> FlankerGameScreen(
            distractorsEnabled = distractorsEnabled,
            onPlayDistractor = onPlayDistractor,
            onPlayFeedback = onPlayFeedback,
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { acc, rt ->
                stats.recordPlay(g.key, "%${acc.toInt()} • ${rt.toInt()} ms", acc, lowerIsBetter = false)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        FocusGameType.STROOP -> StroopGameScreen(
            distractorsEnabled = distractorsEnabled,
            onPlayDistractor = onPlayDistractor,
            onPlayFeedback = onPlayFeedback,
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { acc, rt ->
                stats.recordPlay(g.key, "%${acc.toInt()} • ${rt.toInt()} ms", acc, lowerIsBetter = false)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        FocusGameType.TRAIL_MAKING -> TrailMakingGameScreen(
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { sec ->
                stats.recordPlay(g.key, "${String.format(Locale.US, "%.1f", sec)} sn", sec, lowerIsBetter = true)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        FocusGameType.SEQUENCE_MEMORY -> SequenceMemoryGameScreen(
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { maxLevel ->
                stats.recordPlay(g.key, "Seviye $maxLevel", maxLevel.toDouble(), lowerIsBetter = false)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        FocusGameType.PVT -> PvtGameScreen(
            onOpenGuide = {
                guideSelected = g
                guideOpen = true
            },
            onFinish = { meanMs, lapses ->
                stats.recordPlay(g.key, "${meanMs.toInt()} ms ($lapses lapse)", meanMs, lowerIsBetter = true)
                activeGame = null
            },
            onBack = { activeGame = null }
        )
        null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioBlack)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "SALYASÜMÜKOĞULLARI STUDIO",
                            color = StudioMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            "ODAK ANTRENMANI",
                            color = StudioWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
                    ) {
                        Text("Geri", color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // 3'lü Özet Şeridi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HubStatBox(
                        modifier = Modifier.weight(1f),
                        label = "TOPLAM",
                        value = "${stats.getTotalPlays()}",
                        sub = "oyun"
                    )
                    HubStatBox(
                        modifier = Modifier.weight(1f),
                        label = "SERİ",
                        value = "${stats.getStreakDays()}",
                        sub = "gün"
                    )
                    HubStatBox(
                        modifier = Modifier.weight(1f),
                        label = "EGZERSİZ",
                        value = "${FocusGameType.entries.size}",
                        sub = "modül"
                    )
                }

                // Öne Çıkan "Nasıl Oynanır?" Rehber Kartı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioWhite, RoundedCornerShape(14.dp))
                        .clickable {
                            guideSelected = null
                            guideOpen = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(StudioBlack, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("?", color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                        Column {
                            Text(
                                "OYUNLAR NASIL OYNANIR?",
                                color = StudioBlack,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.3.sp
                            )
                            Text(
                                "Görsel örnekler, kurallar ve ipuçları",
                                color = Color(0xFF3F3F46),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                    Text("→", color = StudioBlack, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }

                // Ses Çeldiricisi Ayarı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioObsidian, RoundedCornerShape(12.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Oyunlarda Ses Çeldiricisi",
                            color = StudioWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                        Text(
                            "Schulte, Flanker ve Stroop'ta sürpriz sesler • ${if (distractorsEnabled) "AÇIK" else "KAPALI"}",
                            color = StudioMuted,
                            fontSize = 10.5.sp
                        )
                    }
                    Switch(
                        checked = distractorsEnabled,
                        onCheckedChange = onToggleDistractors,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudioBlack,
                            checkedTrackColor = StudioWhite,
                            uncheckedThumbColor = StudioSilver,
                            uncheckedTrackColor = StudioSurfaceAlt,
                            uncheckedBorderColor = StudioBorderStrong
                        )
                    )
                }

                // Oyun Kartları
                Text(
                    "EGZERSİZLER",
                    color = StudioMuted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                FocusGameType.entries.forEach { game ->
                    GameHubCard(
                        game = game,
                        bestLabel = stats.getBestLabel(game.key),
                        onGuide = {
                            guideSelected = game
                            guideOpen = true
                        },
                        onPlay = { activeGame = game }
                    )
                }

                Text(
                    "Not: Oyun skorları cihaz içinde saklanır ve klinik d-CPT test raporlarınızdan ayrı tutulur.",
                    color = StudioMuted,
                    fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun HubStatBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String
) {
    Column(
        modifier = modifier
            .background(StudioSurface, RoundedCornerShape(12.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(value, color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text(sub, color = StudioSilver, fontSize = 10.sp)
    }
}

@Composable
private fun GameHubCard(
    game: FocusGameType,
    bestLabel: String,
    onGuide: () -> Unit,
    onPlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface, RoundedCornerShape(16.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(StudioObsidian, RoundedCornerShape(12.dp))
                    .border(1.2.dp, StudioBorderStrong, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    game.badge,
                    color = StudioWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        game.title,
                        color = StudioWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .background(StudioSurfaceAlt, RoundedCornerShape(6.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(game.durationLabel, color = StudioSilver, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(game.skill, color = StudioMuted, fontSize = 11.5.sp)
                Text(bestLabel, color = StudioSilver, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onGuide,
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("? Nasıl Oynanır", color = StudioSilver, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onPlay,
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("OYNA", fontSize = 12.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
            }
        }
    }
}

// ==============================================================================
// ORTAK OYUN ÜST ÇUBUĞU, KPI VE İLERLEME BİLEŞENLERİ
// ==============================================================================
@Composable
private fun GameTopBar(
    title: String,
    subtitle: String,
    onOpenGuide: () -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = StudioWhite, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 0.3.sp)
            Text(subtitle, color = StudioMuted, fontSize = 11.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(StudioSurface, CircleShape)
                    .border(1.dp, StudioBorderStrong, CircleShape)
                    .clickable(onClick = onOpenGuide),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = StudioWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
            ) {
                Text("Kapat", color = StudioSilver, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun GameKpiStrip(
    items: List<Pair<String, String>>,
    progress: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { (label, value) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(StudioSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, color = StudioMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text(value, color = StudioWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = StudioWhite,
            trackColor = StudioSurfaceAlt
        )
    }
}

// ==============================================================================
// 1. SCHULTE TABLOSU (5×5 Klasik + Dönen Mod) — Belirgin Hedef Kartı & Responsive
// ==============================================================================
@Composable
private fun SchulteGameScreen(
    distractorsEnabled: Boolean,
    onPlayDistractor: () -> Unit,
    onPlayFeedback: (Boolean) -> Unit = {},
    onOpenGuide: () -> Unit,
    onFinish: (Double) -> Unit,
    onBack: () -> Unit
) {
    var rotatingMode by remember { mutableStateOf(false) }
    var board by remember { mutableStateOf((1..25).shuffled()) }
    var nextTarget by remember { mutableIntStateOf(1) }
    var mistakes by remember { mutableIntStateOf(0) }
    var wrongCell by remember { mutableStateOf<Int?>(null) }
    var startMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    var elapsedSec by remember { mutableDoubleStateOf(0.0) }
    var finishedSec by remember { mutableStateOf<Double?>(null) }

    fun resetBoard(newMode: Boolean = rotatingMode) {
        rotatingMode = newMode
        board = (1..25).shuffled()
        nextTarget = 1
        mistakes = 0
        wrongCell = null
        startMs = SystemClock.uptimeMillis()
        elapsedSec = 0.0
        finishedSec = null
    }

    LaunchedEffect(finishedSec, startMs) {
        while (finishedSec == null) {
            elapsedSec = (SystemClock.uptimeMillis() - startMs) / 1000.0
            delay(100L)
        }
    }

    LaunchedEffect(wrongCell) {
        if (wrongCell != null) {
            delay(260L)
            wrongCell = null
        }
    }

    LaunchedEffect(distractorsEnabled, finishedSec) {
        if (distractorsEnabled && finishedSec == null) {
            while (true) {
                delay(Random.nextLong(2600L, 4800L))
                onPlayDistractor()
            }
        }
    }

    val targetRotation = if (rotatingMode) ((nextTarget - 1) * 15f) else 0f
    val rotDeg by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 280),
        label = "schulte_rot"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "SCHULTE TABLOSU",
                subtitle = if (rotatingMode) "Dönen 5×5 Görsel Tarama" else "Klasik 5×5 Görsel Tarama",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )

            // Mod seçici
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !rotatingMode,
                    onClick = { if (rotatingMode) resetBoard(false) },
                    label = { Text("Klasik 5×5", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioWhite,
                        selectedLabelColor = StudioBlack,
                        containerColor = StudioSurface,
                        labelColor = StudioSilver
                    )
                )
                FilterChip(
                    selected = rotatingMode,
                    onClick = { if (!rotatingMode) resetBoard(true) },
                    label = { Text("Dönen Mod", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioWhite,
                        selectedLabelColor = StudioBlack,
                        containerColor = StudioSurface,
                        labelColor = StudioSilver
                    )
                )
            }

            // BÜYÜK HEDEF KARTI (Artık en belirgin yerde!)
            if (finishedSec == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface, RoundedCornerShape(16.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(StudioWhite, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$nextTarget",
                                color = StudioBlack,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column {
                            Text(
                                "BULUNACAK SAYI",
                                color = StudioMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "$nextTarget / 25 • Kalan ${26 - nextTarget}",
                                color = StudioWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${String.format(Locale.US, "%.1f", elapsedSec)} sn",
                            color = StudioWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "Hata: $mistakes",
                            color = if (mistakes > 0) StudioWhite else StudioMuted,
                            fontSize = 11.5.sp,
                            fontWeight = if (mistakes > 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (nextTarget - 1) / 25f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = StudioWhite,
                    trackColor = StudioSurfaceAlt
                )
            }
        }

        if (finishedSec != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("TAMAMLANDI", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("${String.format(Locale.US, "%.1f", finishedSec)} sn", color = StudioWhite, fontSize = 46.sp, fontWeight = FontWeight.Black)
                Text("Hata sayısı: $mistakes", color = StudioSilver, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { resetBoard() },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
                    ) { Text("Tekrar", color = StudioWhite, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { onFinish(finishedSec!!) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                    ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
                }
            }
        } else {
            // Responsive 5×5 tablo — her ekran genişliğine sığar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(rotDeg),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (r in 0 until 5) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (c in 0 until 5) {
                                val num = board[r * 5 + c]
                                val done = num < nextTarget
                                val isWrong = wrongCell == num
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            when {
                                                isWrong -> StudioWhite
                                                done -> StudioObsidian
                                                else -> StudioSurface
                                            },
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = if (isWrong) 2.5.dp else 1.2.dp,
                                            color = when {
                                                isWrong -> StudioWhite
                                                done -> StudioBorder
                                                else -> StudioBorderStrong
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = !done) {
                                            if (num == nextTarget) {
                                                if (nextTarget == 25) {
                                                    finishedSec = (SystemClock.uptimeMillis() - startMs) / 1000.0
                                                } else {
                                                    nextTarget++
                                                }
                                            } else {
                                                mistakes++
                                                wrongCell = num
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$num",
                                        color = when {
                                            isWrong -> StudioBlack
                                            done -> StudioBorderStrong
                                            else -> StudioWhite
                                        },
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { resetBoard() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
        ) { Text("Yeni Tablo Oluştur", color = StudioWhite, fontWeight = FontWeight.SemiBold) }
    }
}

// ==============================================================================
// 2. ERIKSEN FLANKER (← ← → ← ←)
// ==============================================================================
@Composable
private fun FlankerGameScreen(
    distractorsEnabled: Boolean,
    onPlayDistractor: () -> Unit,
    onPlayFeedback: (Boolean) -> Unit = {},
    onOpenGuide: () -> Unit,
    onFinish: (Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val totalTrials = 20
    var trial by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    val rts = remember { mutableStateListOf<Double>() }
    var centerRight by remember { mutableStateOf(Random.nextBoolean()) }
    var congruent by remember { mutableStateOf(Random.nextBoolean()) }
    var onsetMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(420L)
            feedback = null
        }
    }

    fun nextTrial(userSaidRight: Boolean) {
        val rt = (SystemClock.uptimeMillis() - onsetMs).toDouble()
        rts.add(rt)
        val ok = userSaidRight == centerRight
        if (ok) {
            correct++
            feedback = "✓ Doğru (${rt.toInt()} ms)"
            onPlayFeedback(true)
        } else {
            wrong++
            feedback = "✗ Yanlış — Ortadaki ok ${if (centerRight) "SAĞ →" else "← SOL"}"
            onPlayFeedback(false)
        }
        if (distractorsEnabled && Random.nextFloat() < 0.35f) onPlayDistractor()
        if (trial + 1 >= totalTrials) {
            finished = true
        } else {
            trial++
            centerRight = Random.nextBoolean()
            congruent = Random.nextBoolean()
            onsetMs = SystemClock.uptimeMillis()
        }
    }

    val centerArrow = if (centerRight) "→" else "←"
    val flankArrow = if (congruent) centerArrow else if (centerRight) "←" else "→"
    // 3 satır x 5 sütun Eriksen Flanker matrisi (alt ve üst satırlar tamamen çeldirici)
    val flankerRows = listOf(
        List(5) { flankArrow },
        listOf(flankArrow, flankArrow, centerArrow, flankArrow, flankArrow),
        List(5) { flankArrow }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "ERIKSEN FLANKER",
                subtitle = "Çeldirici Baskılama Testi",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )
            GameKpiStrip(
                items = listOf(
                    "DENEME" to "${if (finished) totalTrials else trial + 1}/$totalTrials",
                    "DOĞRU" to "$correct",
                    "HATA" to "$wrong"
                ),
                progress = if (finished) 1f else trial.toFloat() / totalTrials
            )
        }

        if (finished) {
            val acc = (correct * 100.0) / totalTrials
            val meanRt = if (rts.isNotEmpty()) rts.average() else 0.0
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("TAMAMLANDI", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("%${acc.toInt()} İSABET", color = StudioWhite, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Text("Ortalama Tepki: ${meanRt.toInt()} ms • $correct doğru / $wrong hata", color = StudioSilver, textAlign = TextAlign.Center)
                Button(
                    onClick = { onFinish(acc, meanRt) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
            }
            Spacer(Modifier.height(8.dp))
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Belirgin kural şeridi
                Box(
                    modifier = Modifier
                        .background(StudioWhite, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(
                        "YALNIZCA ORTADAKİ OK",
                        color = StudioBlack,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }

                // 3x5 ok matrisi (altlı üstlü çeldirici oklar, ortadaki okun altında çizgi YOK)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioObsidian, RoundedCornerShape(20.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                        .padding(vertical = 26.dp, horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    flankerRows.forEach { rowArrows ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowArrows.forEach { symbol ->
                                Text(
                                    symbol,
                                    color = StudioWhite,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                // Sabit yükseklikte geri bildirim satırı (düzen kaymaz)
                Box(modifier = Modifier.height(26.dp), contentAlignment = Alignment.Center) {
                    feedback?.let {
                        Text(it, color = StudioSilver, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { nextTrial(false) },
                    modifier = Modifier.weight(1f).height(68.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("← SOL", fontWeight = FontWeight.Black, fontSize = 17.sp) }
                Button(
                    onClick = { nextTrial(true) },
                    modifier = Modifier.weight(1f).height(68.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("SAĞ →", fontWeight = FontWeight.Black, fontSize = 17.sp) }
            }
        }
    }
}

// ==============================================================================
// 3. SİYAH-BEYAZ STROOP (Kelime vs Ekran Konumu Çatışması)
// ==============================================================================
@Composable
private fun StroopGameScreen(
    distractorsEnabled: Boolean,
    onPlayDistractor: () -> Unit,
    onPlayFeedback: (Boolean) -> Unit = {},
    onOpenGuide: () -> Unit,
    onFinish: (Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val totalTrials = 20
    var trial by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(0) }
    val rts = remember { mutableStateListOf<Double>() }
    var wordIsRight by remember { mutableStateOf(Random.nextBoolean()) }
    var placeIsRight by remember { mutableStateOf(Random.nextBoolean()) }
    var onsetMs by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(420L)
            feedback = null
        }
    }

    fun answer(choseRight: Boolean) {
        val rt = (SystemClock.uptimeMillis() - onsetMs).toDouble()
        rts.add(rt)
        if (choseRight == wordIsRight) {
            correct++
            feedback = "✓ Doğru (${rt.toInt()} ms)"
            onPlayFeedback(true)
        } else {
            wrong++
            feedback = "✗ Yanlış — Kelime: ${if (wordIsRight) "SAĞ" else "SOL"}"
            onPlayFeedback(false)
        }
        if (distractorsEnabled && Random.nextFloat() < 0.35f) onPlayDistractor()
        if (trial + 1 >= totalTrials) {
            finished = true
        } else {
            trial++
            wordIsRight = Random.nextBoolean()
            placeIsRight = Random.nextBoolean()
            onsetMs = SystemClock.uptimeMillis()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "SİYAH-BEYAZ STROOP",
                subtitle = "Kelime / Konum Çatışma Testi",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )
            GameKpiStrip(
                items = listOf(
                    "DENEME" to "${if (finished) totalTrials else trial + 1}/$totalTrials",
                    "DOĞRU" to "$correct",
                    "HATA" to "$wrong"
                ),
                progress = if (finished) 1f else trial.toFloat() / totalTrials
            )
        }

        if (finished) {
            val acc = (correct * 100.0) / totalTrials
            val meanRt = if (rts.isNotEmpty()) rts.average() else 0.0
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("TAMAMLANDI", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("%${acc.toInt()} İSABET", color = StudioWhite, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Text("Ortalama Tepki: ${meanRt.toInt()} ms • $correct doğru / $wrong hata", color = StudioSilver, textAlign = TextAlign.Center)
                Button(
                    onClick = { onFinish(acc, meanRt) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
            }
            Spacer(Modifier.height(8.dp))
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(StudioWhite, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(
                        "KONUMU DEĞİL, KELİMEYİ SEÇ",
                        color = StudioBlack,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(StudioObsidian, RoundedCornerShape(20.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                        .padding(horizontal = 28.dp),
                    contentAlignment = if (placeIsRight) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Text(
                        text = if (wordIsRight) "SAĞ" else "SOL",
                        color = StudioWhite,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Box(modifier = Modifier.height(26.dp), contentAlignment = Alignment.Center) {
                    feedback?.let {
                        Text(it, color = StudioSilver, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { answer(false) },
                    modifier = Modifier.weight(1f).height(68.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("SOL", fontWeight = FontWeight.Black, fontSize = 17.sp) }
                Button(
                    onClick = { answer(true) },
                    modifier = Modifier.weight(1f).height(68.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("SAĞ", fontWeight = FontWeight.Black, fontSize = 17.sp) }
            }
        }
    }
}

// ==============================================================================
// 4. İZ SÜRME (TRAIL MAKING A & B) — Belirgin Hedef Kutusu + Adım Zinciri
// ==============================================================================
@Composable
private fun TrailMakingGameScreen(
    onOpenGuide: () -> Unit,
    onFinish: (Double) -> Unit,
    onBack: () -> Unit
) {
    var partB by remember { mutableStateOf(true) }
    val sequenceA = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12")
    val sequenceB = listOf("1", "A", "2", "B", "3", "C", "4", "D", "5", "E", "6", "F")
    val seq = if (partB) sequenceB else sequenceA

    var shuffled by remember(partB) { mutableStateOf(seq.shuffled()) }
    var step by remember(partB) { mutableIntStateOf(0) }
    var mistakes by remember(partB) { mutableIntStateOf(0) }
    var wrongToken by remember { mutableStateOf<String?>(null) }
    var startMs by remember(partB) { mutableLongStateOf(SystemClock.uptimeMillis()) }
    var elapsedSec by remember(partB) { mutableDoubleStateOf(0.0) }
    var finishedSec by remember(partB) { mutableStateOf<Double?>(null) }

    fun resetTrail() {
        shuffled = seq.shuffled()
        step = 0
        mistakes = 0
        wrongToken = null
        startMs = SystemClock.uptimeMillis()
        elapsedSec = 0.0
        finishedSec = null
    }

    LaunchedEffect(partB, finishedSec, startMs) {
        while (finishedSec == null) {
            elapsedSec = (SystemClock.uptimeMillis() - startMs) / 1000.0
            delay(100L)
        }
    }

    LaunchedEffect(wrongToken) {
        if (wrongToken != null) {
            delay(280L)
            wrongToken = null
        }
    }

    val currentTarget = seq.getOrNull(step) ?: "✓"
    val prevToken = if (step > 0) seq[step - 1] else null
    val nextAfter = seq.getOrNull(step + 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "İZ SÜRME (${if (partB) "BÖLÜM B" else "BÖLÜM A"})",
                subtitle = if (partB) "Sayı ve harf sırasıyla ilerle" else "1'den 12'ye sırayla ilerle",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !partB,
                    onClick = { partB = false },
                    label = { Text("Bölüm A (1–12)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioWhite,
                        selectedLabelColor = StudioBlack,
                        containerColor = StudioSurface,
                        labelColor = StudioSilver
                    )
                )
                FilterChip(
                    selected = partB,
                    onClick = { partB = true },
                    label = { Text("Bölüm B (1-A-2-B)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioWhite,
                        selectedLabelColor = StudioBlack,
                        containerColor = StudioSurface,
                        labelColor = StudioSilver
                    )
                )
            }

            // BÜYÜK HEDEF KARTI + Önceki → [ŞİMDİ] → Sonraki zinciri
            if (finishedSec == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface, RoundedCornerShape(16.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("SIRADAKİ", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (prevToken != null) {
                                    Text("$prevToken ✓", color = StudioBorderStrong, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("→", color = StudioBorderStrong, fontSize = 13.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background(StudioWhite, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(currentTarget, color = StudioBlack, fontSize = 26.sp, fontWeight = FontWeight.Black)
                                }
                                if (nextAfter != null) {
                                    Text("→", color = StudioBorderStrong, fontSize = 13.sp)
                                    Text(nextAfter, color = StudioSilver, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${String.format(Locale.US, "%.1f", elapsedSec)} sn", color = StudioWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Text("${step}/${seq.size} • Hata: $mistakes", color = if (mistakes > 0) StudioWhite else StudioMuted, fontSize = 11.sp)
                    }
                }
                LinearProgressIndicator(
                    progress = { step.toFloat() / seq.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = StudioWhite,
                    trackColor = StudioSurfaceAlt
                )
            }
        }

        if (finishedSec != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("TAMAMLANDI", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("${String.format(Locale.US, "%.1f", finishedSec)} sn", color = StudioWhite, fontSize = 42.sp, fontWeight = FontWeight.Black)
                Text("Hata sayısı: $mistakes", color = StudioSilver)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { resetTrail() },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
                    ) { Text("Tekrar", color = StudioWhite, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { onFinish(finishedSec!!) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                    ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
                }
            }
        } else {
            // Responsive 4×3 kart ızgarası
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (c in 0 until 3) {
                            val token = shuffled[r * 3 + c]
                            val idxInSeq = seq.indexOf(token)
                            val done = idxInSeq < step
                            val isWrong = wrongToken == token
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .background(
                                        when {
                                            isWrong -> StudioWhite
                                            done -> StudioObsidian
                                            else -> StudioSurface
                                        },
                                        RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = if (isWrong) 2.5.dp else 1.2.dp,
                                        color = when {
                                            isWrong -> StudioWhite
                                            done -> StudioBorder
                                            else -> StudioWhite
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = !done) {
                                        if (token == seq[step]) {
                                            if (step + 1 == seq.size) {
                                                finishedSec = (SystemClock.uptimeMillis() - startMs) / 1000.0
                                            } else {
                                                step++
                                            }
                                        } else {
                                            mistakes++
                                            wrongToken = token
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    token,
                                    color = when {
                                        isWrong -> StudioBlack
                                        done -> StudioBorderStrong
                                        else -> StudioWhite
                                    },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { resetTrail() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
        ) { Text("Kartları Yeniden Karıştır", color = StudioWhite, fontWeight = FontWeight.SemiBold) }
    }
}

// ==============================================================================
// 5. SIRA HAFIZASI (Çalışma Belleği) — Durum Rozeti, Adım Noktaları, Tap Flash
// ==============================================================================
@Composable
private fun SequenceMemoryGameScreen(
    onOpenGuide: () -> Unit,
    onFinish: (Int) -> Unit,
    onBack: () -> Unit
) {
    var level by remember { mutableIntStateOf(1) }
    var sequence by remember { mutableStateOf(listOf(Random.nextInt(9))) }
    var userInput by remember { mutableStateOf(listOf<Int>()) }
    var highlightedCell by remember { mutableStateOf<Int?>(null) }
    var tappedFlashCell by remember { mutableStateOf<Int?>(null) }
    var showingPattern by remember { mutableStateOf(true) }
    var gameOver by remember { mutableStateOf(false) }

    fun restart() {
        level = 1
        sequence = listOf(Random.nextInt(9))
        userInput = emptyList()
        highlightedCell = null
        tappedFlashCell = null
        showingPattern = true
        gameOver = false
    }

    LaunchedEffect(level, gameOver) {
        if (!gameOver) {
            showingPattern = true
            userInput = emptyList()
            delay(480L)
            sequence.forEach { cell ->
                highlightedCell = cell
                delay(480L)
                highlightedCell = null
                delay(220L)
            }
            showingPattern = false
        }
    }

    LaunchedEffect(tappedFlashCell) {
        if (tappedFlashCell != null) {
            delay(150L)
            tappedFlashCell = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "SIRA HAFIZASI",
                subtitle = "Adaptif Çalışma Belleği Egzersizi",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )

            // Durum & Adım Noktaları Paneli
            if (!gameOver) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface, RoundedCornerShape(16.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(if (showingPattern) StudioSurfaceAlt else StudioWhite, RoundedCornerShape(8.dp))
                                .border(1.dp, StudioWhite, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                if (showingPattern) "İZLE" else "SENİN SIRAN",
                                color = if (showingPattern) StudioWhite else StudioBlack,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            "Seviye $level • ${sequence.size} Kare",
                            color = StudioWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Adım noktaları
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (i in 0 until sequence.size) {
                                val filled = !showingPattern && i < userInput.size
                                Box(
                                    modifier = Modifier
                                        .size(if (filled) 12.dp else 10.dp)
                                        .background(if (filled) StudioWhite else Color.Transparent, CircleShape)
                                        .border(1.5.dp, if (filled) StudioWhite else StudioBorderStrong, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (gameOver) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("MAKSİMUM SEVİYE", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("$level", color = StudioWhite, fontSize = 56.sp, fontWeight = FontWeight.Black)
                Text("Hafıza dizisi uzunluğu: ${sequence.size}", color = StudioSilver, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { restart() },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
                    ) { Text("Tekrar", color = StudioWhite, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { onFinish(level) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                    ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (r in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (c in 0 until 3) {
                                val cell = r * 3 + c
                                val lit = highlightedCell == cell || tappedFlashCell == cell
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (lit) StudioWhite else StudioSurface, RoundedCornerShape(18.dp))
                                        .border(
                                            width = if (lit) 2.5.dp else 1.5.dp,
                                            color = if (lit) StudioWhite else StudioBorderStrong,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable(enabled = !showingPattern) {
                                            tappedFlashCell = cell
                                            val expected = sequence[userInput.size]
                                            if (cell == expected) {
                                                val updated = userInput + cell
                                                userInput = updated
                                                if (updated.size == sequence.size) {
                                                    level++
                                                    sequence = sequence + Random.nextInt(9)
                                                }
                                            } else {
                                                gameOver = true
                                            }
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            if (gameOver) "Doğru sıra bozuldu." else if (showingPattern) "Karelerin yanma sırasını aklında tut..." else "Kalan dokunuş: ${sequence.size - userInput.size}",
            color = StudioSilver,
            fontSize = 12.5.sp
        )
    }
}

// ==============================================================================
// 6. PVT (PSİKOMOTOR UYANIKLIK & REFLEKS SAYACI) — İzole Dokunma Alanı & Noktalar
// ==============================================================================
@Composable
private fun PvtGameScreen(
    onOpenGuide: () -> Unit,
    onFinish: (Double, Int) -> Unit,
    onBack: () -> Unit
) {
    val totalRounds = 8
    var round by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf("WAIT") } // WAIT, GO, DONE
    var goStartMs by remember { mutableLongStateOf(0L) }
    var liveElapsedMs by remember { mutableLongStateOf(0L) }
    val results = remember { mutableStateListOf<Double>() }
    var falseStarts by remember { mutableIntStateOf(0) }
    var lapses by remember { mutableIntStateOf(0) }
    var msg by remember { mutableStateOf("Beyaz ekran ve sayaç başlayınca aşağıdaki alana dokun.") }

    LaunchedEffect(round, state) {
        if (state == "WAIT" && round < totalRounds) {
            delay(Random.nextLong(1400L, 4200L))
            goStartMs = SystemClock.uptimeMillis()
            liveElapsedMs = 0L
            state = "GO"
        }
        if (state == "GO") {
            while (state == "GO") {
                liveElapsedMs = SystemClock.uptimeMillis() - goStartMs
                delay(16L)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GameTopBar(
                title = "PVT REFLEKS SAYACI",
                subtitle = "Sürdürülen Dikkat & Tepki Hızı",
                onOpenGuide = onOpenGuide,
                onBack = onBack
            )
            GameKpiStrip(
                items = listOf(
                    "TUR" to "${if (state == "DONE") totalRounds else round + 1}/$totalRounds",
                    "ERKEN" to "$falseStarts",
                    "LAPSE" to "$lapses"
                ),
                progress = if (state == "DONE") 1f else round.toFloat() / totalRounds
            )
            // 8 tur noktası
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    for (i in 0 until totalRounds) {
                        val done = i < results.size
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(if (done) StudioWhite else Color.Transparent, CircleShape)
                                .border(1.5.dp, if (done) StudioWhite else StudioBorderStrong, CircleShape)
                        )
                    }
                }
            }
        }

        if (state == "DONE") {
            val meanMs = if (results.isNotEmpty()) results.average() else 0.0
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(20.dp))
                    .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(20.dp))
                    .padding(28.dp)
            ) {
                Text("ORTALAMA TEPKİ", color = StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("${meanMs.toInt()} ms", color = StudioWhite, fontSize = 50.sp, fontWeight = FontWeight.Black)
                Text("$lapses lapse (>500 ms) • $falseStarts erken basım", color = StudioSilver, textAlign = TextAlign.Center)
                Button(
                    onClick = { onFinish(meanMs, lapses) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("Kaydet & Dön", fontWeight = FontWeight.Black) }
            }
            Spacer(Modifier.height(8.dp))
        } else {
            // İzole büyük tepki alanı (Kapat veya ? butonlarına yanlışlıkla basmayı önler)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 22.dp)
                    .background(if (state == "GO") StudioWhite else StudioObsidian, RoundedCornerShape(24.dp))
                    .border(2.dp, if (state == "GO") StudioWhite else StudioBorderStrong, RoundedCornerShape(24.dp))
                    .clickable {
                        when (state) {
                            "WAIT" -> {
                                falseStarts++
                                msg = "Erken bastın! Sayaç başlamadan dokunma."
                            }
                            "GO" -> {
                                val rt = (SystemClock.uptimeMillis() - goStartMs).toDouble()
                                results.add(rt)
                                if (rt > 500.0) lapses++
                                msg = "Son tepki: ${rt.toInt()} ms" + when {
                                    rt > 500.0 -> " (Lapse >500 ms)"
                                    rt < 260.0 -> " — Çok hızlı!"
                                    else -> ""
                                }
                                if (round + 1 >= totalRounds) {
                                    state = "DONE"
                                } else {
                                    round++
                                    state = "WAIT"
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (state == "GO") "${liveElapsedMs} ms" else "BEKLE...",
                        color = if (state == "GO") StudioBlack else StudioMuted,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (state == "GO") "ŞİMDİ DOKUN!" else "Beyaza dönünce dokun",
                        color = if (state == "GO") Color(0xFF27272A) else StudioBorderStrong,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(msg, color = StudioSilver, fontSize = 12.5.sp, textAlign = TextAlign.Center)
            }
        }
    }
}
