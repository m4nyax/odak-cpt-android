package com.salyasumukogullari.odakcpt.desktop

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

// =====================================================================
// 1. d-CPT TEST MERKEZİ (HOME — TEMİZ 2 SÜTUNLU MASAÜSTÜ AKIŞI)
// =====================================================================
@Composable
fun DesktopHomeScreen(
    name: String, onName: (String) -> Unit,
    age: String, onAge: (String) -> Unit,
    gender: DesktopGender, onGender: (DesktopGender) -> Unit,
    birthDate: String, onBirthDate: (String, Int?) -> Unit,
    selectedForm: DesktopAgeForm, onFormSelect: (DesktopAgeForm) -> Unit,
    consentAccepted: Boolean, onConsentChange: (Boolean) -> Unit,
    savedProfiles: List<DesktopParticipantProfile>,
    onSelectProfile: (DesktopParticipantProfile) -> Unit,
    onSaveCurrentProfile: () -> Unit,
    onDeleteProfile: (String) -> Unit,
    colorblindSafeMode: Boolean,
    onToggleColorblind: (Boolean) -> Unit,
    targetPreview: DesktopStimulus,
    onGoCalibration: () -> Unit
) {
    val dobFmt = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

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
                    Text("d-CPT TEST MERKEZİ", color = StudioWhite, fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("8 aşamalı asenkron çeldiricili dikkat değerlendirmesi • Space / Enter veya tıklama ile tepki", color = StudioMuted, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("SIRADAKİ HEDEF", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text(targetPreview.displayName, color = VoltLemon, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                    DesktopStimulusCard(symbol = targetPreview, cardSize = 68.dp, highlightBorder = true)
                }
            }

            // Two-Column Clean Layout
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                // LEFT: Participant + Saved Profiles + Accessibility
                Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DesktopCard(padding = 20.dp, spacing = 12.dp) {
                        DesktopSectionLabel("KATILIMCI PROFİLİ")
                        OutlinedTextField(
                            value = name,
                            onValueChange = onName,
                            label = { Text("Ad Soyad veya Kod") },
                            singleLine = true,
                            colors = desktopTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = birthDate,
                                onValueChange = { raw ->
                                    val digits = raw.filter(Char::isDigit).take(8)
                                    val formatted = buildString {
                                        for (i in digits.indices) {
                                            if (i == 2 || i == 4) append('.')
                                            append(digits[i])
                                        }
                                    }
                                    val computedAge = runCatching {
                                        if (digits.length == 8) {
                                            val parsed = LocalDate.parse(formatted, dobFmt)
                                            if (!parsed.isAfter(LocalDate.now())) Period.between(parsed, LocalDate.now()).years else null
                                        } else null
                                    }.getOrNull()
                                    onBirthDate(formatted, computedAge)
                                },
                                label = { Text("Doğum (GG.AA.YYYY)") },
                                placeholder = { Text("15.05.2004") },
                                singleLine = true,
                                colors = desktopTextFieldColors(),
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = age,
                                onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) onAge(it) },
                                label = { Text("Yaş") },
                                singleLine = true,
                                colors = desktopTextFieldColors(),
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        Text("CİNSİYET", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopGender.entries.forEach { g ->
                                DesktopPillChip(g.label, gender == g, { onGender(g) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Saved Multi-Profiles
                    DesktopCard(padding = 18.dp, spacing = 10.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            DesktopSectionLabel("KAYITLI PROFİLLER (${savedProfiles.size})")
                            DesktopSecondaryButton(
                                text = "+ Profili Kaydet",
                                accent = name.isNotBlank(),
                                enabled = name.isNotBlank(),
                                height = 34.dp,
                                onClick = onSaveCurrentProfile
                            )
                        }
                        if (savedProfiles.isEmpty()) {
                            Text("Birden fazla katılımcı için ad/doğum tarihi kaydedip tek tıkla geçiş yapabilirsin.", color = StudioMuted, fontSize = 11.5.sp)
                        } else {
                            savedProfiles.take(5).forEach { p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(StudioObsidian)
                                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                                        .clickable { onSelectProfile(p) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, color = StudioWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${p.age} yaş • ${p.gender.label}" + (if (p.birthDate.isNotBlank()) " • ${p.birthDate}" else ""), color = StudioMuted, fontSize = 10.5.sp)
                                    }
                                    TextButton(onClick = { onDeleteProfile(p.id) }) { Text("Sil", color = StudioMuted, fontSize = 11.sp) }
                                }
                            }
                        }
                    }

                    // Accessibility Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(14.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Yüksek Kontrast / Renk Körlüğü Modu", color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            Text("Şekil ve etiket destekli erişilebilir görünüm", color = StudioMuted, fontSize = 10.5.sp)
                        }
                        Switch(checked = colorblindSafeMode, onCheckedChange = onToggleColorblind, colors = desktopSwitchColors())
                    }
                }

                // RIGHT: Protocol Selection + Consent + Go to Calibration
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DesktopCard(padding = 20.dp, spacing = 10.dp) {
                        DesktopSectionLabel("PROTOKOL SEÇİMİ", trailing = "8 AŞAMA")
                        DesktopAgeForm.entries.forEach { form ->
                            val sel = form == selectedForm
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) VoltLemon else StudioObsidian)
                                    .border(1.2.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(14.dp))
                                    .clickable { onFormSelect(form) }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(form.label, color = if (sel) StudioBlack else StudioWhite, fontWeight = FontWeight.Black, fontSize = 14.5.sp)
                                    Text(form.subtitle, color = if (sel) StudioBlack.copy(alpha = 0.72f) else StudioMuted, fontSize = 11.5.sp)
                                }
                                Text(if (sel) "SEÇİLİ" else "→", color = if (sel) StudioBlack else StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    // Consent Checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(StudioSurface)
                            .border(1.dp, if (consentAccepted) VoltLemonBorder else StudioBorder, RoundedCornerShape(14.dp))
                            .clickable { onConsentChange(!consentAccepted) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = consentAccepted, onCheckedChange = onConsentChange, colors = desktopCheckboxColors())
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Verilerin yalnızca bu bilgisayarda (%APPDATA%\\Odak — KVKK uyumlu, sıfır bulut) saklandığını ve Odak'ın tek başına tıbbi DEHB tanısı koymadığını onaylıyorum.",
                            color = StudioSilver,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }

                    DesktopPrimaryButton(
                        text = "KALİBRASYON & HAZIRLIĞA GEÇ →",
                        onClick = onGoCalibration,
                        enabled = consentAccepted,
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp
                    )
                }
            }
        }
    }
}

// =====================================================================
// 2. KALİBRASYON, ÖN BAĞLAM & ALIŞTIRMA (PC'YE YENİ EKLENDİ!)
// =====================================================================
@Composable
fun DesktopCalibrationScreen(
    selectedForm: DesktopAgeForm,
    targetSymbol: DesktopStimulus,
    onSelectTargetSymbol: (DesktopStimulus) -> Unit,
    onCycleTargetSymbol: () -> Unit,
    preContext: DesktopPreContext,
    onContextChange: (DesktopPreContext) -> Unit,
    distractorVolume: Float,
    onVolumeChange: (Float) -> Unit,
    focusLockEnabled: Boolean,
    onToggleFocusLock: (Boolean) -> Unit,
    lockTargetSymbol: Boolean = false,
    onToggleLockTarget: (Boolean) -> Unit = {},
    onTestSound: () -> Unit,
    onStartPractice: () -> Unit,
    onStartRealTest: () -> Unit,
    onBack: () -> Unit
) {
    val allTargets = remember { DesktopProtocolGenerator.targetSymbols }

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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("KALİBRASYON & HAZIRLIK", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                    Text("${selectedForm.label} • ${selectedForm.subtitle}", color = VoltLemon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                DesktopSecondaryButton("← Profile Dön", onClick = onBack)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                // LEFT: Target Symbol Preview + 10-shape picker
                DesktopCard(modifier = Modifier.weight(1f), padding = 22.dp, spacing = 14.dp) {
                    DesktopSectionLabel("BU TESTİN HEDEF SİMGESİ", trailing = "10 ŞEKİL")
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopStimulusCard(symbol = targetSymbol, cardSize = 160.dp, highlightBorder = true)
                        Text(targetSymbol.displayName.uppercase(), color = VoltLemon, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text(
                            "Yalnızca bu şekil göründüğünde SPACE / ENTER tuşuna basın veya ekrana tıklayın.",
                            color = StudioSilver,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        DesktopSecondaryButton("Rastgele / Sıradaki Hedef", accent = true, height = 36.dp, onClick = onCycleTargetSymbol)
                    }

                    allTargets.chunked(5).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { sym ->
                                DesktopPillChip(
                                    label = sym.displayName.removePrefix("Dolu "),
                                    selected = sym == targetSymbol,
                                    onClick = { onSelectTargetSymbol(sym) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // RIGHT: Pre-Session Context + Audio + Lock + Launch
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DesktopCard(padding = 20.dp, spacing = 12.dp) {
                        DesktopSectionLabel("TEST ÖNCESİ BAĞLAM GÜNLÜĞÜ")
                        Text("Uyku Kalitesi", color = StudioSilver, fontSize = 11.5.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopSleepQuality.entries.forEach { sq ->
                                DesktopPillChip(sq.label, preContext.sleepQuality == sq, { onContextChange(preContext.copy(sleepQuality = sq)) }, modifier = Modifier.weight(1f))
                            }
                        }
                        Text("Açlık Durumu", color = StudioSilver, fontSize = 11.5.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopHungerState.entries.forEach { h ->
                                DesktopPillChip(h.label, preContext.hungerState == h, { onContextChange(preContext.copy(hungerState = h)) }, modifier = Modifier.weight(1f))
                            }
                        }
                        Text("Ortam Gürültüsü", color = StudioSilver, fontSize = 11.5.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopAmbientNoise.entries.forEach { n ->
                                DesktopPillChip(n.label, preContext.ambientNoise == n, { onContextChange(preContext.copy(ambientNoise = n)) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    DesktopCard(padding = 20.dp, spacing = 10.dp) {
                        DesktopSectionLabel("SES & ODAK AYARLARI", trailing = "%${(distractorVolume * 100).toInt()}")
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Slider(value = distractorVolume, onValueChange = onVolumeChange, colors = desktopSliderColors(), modifier = Modifier.weight(1f))
                            DesktopSecondaryButton("Sesi Dene", height = 36.dp, onClick = onTestSound)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Odak Kilidi (Yanlış Çıkışı Önle)", color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("Test sırasında çıkış için onay penceresi ister", color = StudioMuted, fontSize = 10.5.sp)
                            }
                            Switch(checked = focusLockEnabled, onCheckedChange = onToggleFocusLock, colors = desktopSwitchColors())
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hedefi Sabitle (Karşılaştırma Modu)", color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("Sonraki testlerde aynı hedef şekille kıyaslama yap", color = StudioMuted, fontSize = 10.5.sp)
                            }
                            Switch(checked = lockTargetSymbol, onCheckedChange = onToggleLockTarget, colors = desktopSwitchColors())
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopSecondaryButton("Alıştırma Yap (8 Deneme)", accent = true, onClick = onStartPractice, modifier = Modifier.weight(1f), height = 52.dp)
                        DesktopPrimaryButton("TESTİ BAŞLAT (TAM EKRAN)", onClick = onStartRealTest, modifier = Modifier.weight(1.35f), height = 52.dp)
                    }
                }
            }
        }
    }
}

// =====================================================================
// 3. CANLI d-CPT TEST & ALIŞTIRMA EKRANI (GERÇEK 8 AŞAMA ASENKRON MOTOR)
// =====================================================================
@Composable
fun DesktopTestScreen(
    participantName: String,
    participantAge: Int,
    participantGender: DesktopGender,
    participantBirthDate: String,
    ageForm: DesktopAgeForm,
    target: DesktopStimulus,
    preContext: DesktopPreContext,
    isPractice: Boolean,
    customAudioPool: List<DesktopAudio> = emptyList(),
    previousRecords: List<DesktopSessionRecord>,
    audioEngine: DesktopAudioEngine,
    registerKeyHandler: (((Long) -> Unit)?) -> Unit,
    registerWrongKeyHandler: ((() -> Unit)?) -> Unit = {},
    registerFocusLossHandler: ((() -> Unit)?) -> Unit = {},
    onCancel: () -> Unit,
    onFinishPractice: () -> Unit,
    onFinishReal: (DesktopSessionReport) -> Unit
) {
    val trials = remember(ageForm, target, isPractice) {
        if (isPractice) DesktopProtocolGenerator.generatePracticeProtocol(target)
        else DesktopProtocolGenerator.generateProtocol(ageForm = ageForm, targetSymbol = target)
    }

    var countdownNumber by remember { mutableIntStateOf(3) }
    var countdownLabel by remember { mutableStateOf("3") }
    var currentStage by remember { mutableIntStateOf(1) }
    var stageLabel by remember { mutableStateOf(if (isPractice) "Alıştırma Başlıyor" else "Odaklanın — Test Başlıyor") }
    var progressFraction by remember { mutableFloatStateOf(0f) }
    var showingStimulus by remember { mutableStateOf(false) }
    var currentSymbol by remember { mutableStateOf<DesktopStimulus?>(null) }
    var activeDistractors by remember { mutableStateOf<List<ActiveDesktopVisualDistractor>>(emptyList()) }
    var feedbackFlash by remember { mutableStateOf<String?>(null) }
    var confirmExit by remember { mutableStateOf(false) }

    val adultMessages = remember { listOf("Yeni Mesaj: Şimdi bak!", "1 Cevapsız Arama", "Acil Hatırlatma • 1 dk", "Sistem Bildirimi: Pil %15", "Yeni E-posta Geldi") }
    val childMessages = remember { listOf("Hey! Buraya Bak!", "Sürpriz Balon!", "Dikkatini Dağıtma!") }

    val runtime = remember {
        object {
            var activeStageMode: DesktopDistractorMode = DesktopDistractorMode.NONE_START
            var currentSpec: DesktopTrialSpec? = null
            var presentationNano: Long = 0L
            var inStimulusWindow: Boolean = false
            val currentResponses = mutableListOf<DesktopResponseEvent>()
            val recordedTrials = mutableListOf<DesktopTrialRecord>()
            var distractorCounter = 0
            var wrongKeyPresses = 0
            var focusLossEvents = 0
        }
    }

    fun handleInput(nowNano: Long, fromKeyboard: Boolean) {
        if (countdownNumber > 0 || confirmExit) return
        var fb: String? = null
        synchronized(runtime.currentResponses) {
            val spec = runtime.currentSpec ?: return
            val rtMs = ((nowNano - runtime.presentationNano) / 1_000_000.0).coerceAtLeast(0.0)
            val phase = if (runtime.inStimulusWindow) DesktopResponsePhase.STIMULUS_WINDOW else DesktopResponsePhase.VOID_WINDOW
            val isRepeat = runtime.currentResponses.isNotEmpty()
            val isAnticipatory = !isRepeat && rtMs < 100.0

            runtime.currentResponses.add(
                DesktopResponseEvent(
                    uptimeMs = nowNano / 1_000_000L,
                    reactionTimeMs = rtMs,
                    phase = phase,
                    isRepeatPress = isRepeat,
                    isAnticipatory = isAnticipatory,
                    fromKeyboard = fromKeyboard
                )
            )
            if (isPractice) {
                fb = when {
                    isAnticipatory -> "ÇOK ERKEN (<100 ms) • Kartı görüp basın"
                    spec.symbol.isTarget && !isRepeat -> "DOĞRU HEDEF • ${rtMs.toInt()} ms"
                    spec.symbol.isTarget && isRepeat -> "TEKRARLI BASIM • Tek kez basın"
                    else -> "HEDEF DIŞI • Yalnızca ${target.displayName} gördüğünüzde basın"
                }
            }
        }
        if (fb != null) feedbackFlash = fb
    }

    DisposableEffect(Unit) {
        registerKeyHandler { nano -> handleInput(nano, fromKeyboard = true) }
        registerWrongKeyHandler {
            if (countdownNumber == 0 && !confirmExit) runtime.wrongKeyPresses++
        }
        registerFocusLossHandler {
            if (countdownNumber == 0 && !confirmExit) runtime.focusLossEvents++
        }
        onDispose {
            registerKeyHandler(null)
            registerWrongKeyHandler(null)
            registerFocusLossHandler(null)
        }
    }

    LaunchedEffect(trials) {
        val steps = listOf(3 to "3", 2 to "2", 1 to "1", 1 to "BAŞLA!")
        for ((idx, pair) in steps.withIndex()) {
            countdownNumber = pair.first
            countdownLabel = pair.second
            delay(if (idx == steps.lastIndex) 550L else 850L)
        }
        countdownNumber = 0
        countdownLabel = ""

        val sessionStartMs = System.currentTimeMillis()
        val isChildPack = ageForm.isChildPack

        // Bağımsız Asenkron Çeldirici Döngüsü (500 ms aralık — Android CptSessionEngine ile birebir)
        val distractorJob = launch {
            delay(400L)
            while (isActive) {
                val mode = runtime.activeStageMode
                val hasVis = mode.category == DesktopDistractorCategory.VISUAL || mode.category == DesktopDistractorCategory.COMBINED
                val hasAud = mode.category == DesktopDistractorCategory.AUDITORY || mode.category == DesktopDistractorCategory.COMBINED

                if (!hasVis && !hasAud) {
                    activeDistractors = emptyList()
                    delay(250L)
                    continue
                }

                val clipDur = Random.nextLong(1150L, 1850L)
                if (hasVis) {
                    val visPool = DesktopVisualDistractor.entries.filter { it.childFocused == isChildPack }.shuffled()
                    val count = if (mode.loadLevel >= 2) 2 else 1
                    val zones = listOf(0, 1, 2, 3).shuffled()
                    val msgs = if (isChildPack) childMessages else adultMessages
                    val items = (0 until count).map { i ->
                        ActiveDesktopVisualDistractor(
                            id = ++runtime.distractorCounter,
                            type = visPool[i % visPool.size],
                            zone = zones[i % zones.size],
                            startEpochMs = System.currentTimeMillis(),
                            durationMs = clipDur,
                            messageText = msgs[Random.nextInt(msgs.size)],
                            scaleFactor = Random.nextDouble(0.80, 1.45).toFloat()
                        )
                    }
                    activeDistractors = items
                    if (hasAud) {
                        if (customAudioPool.isNotEmpty()) audioEngine.playFromCustomPool(customAudioPool)
                        else audioEngine.play(items.first().type.pairedAudio())
                        if (items.size > 1) {
                            launch {
                                delay(Random.nextLong(220L, 420L))
                                if (isActive) {
                                    if (customAudioPool.isNotEmpty()) audioEngine.playFromCustomPool(customAudioPool)
                                    else audioEngine.play(items[1].type.pairedAudio())
                                }
                            }
                        }
                    }
                } else {
                    activeDistractors = emptyList()
                    if (hasAud) {
                        if (customAudioPool.isNotEmpty()) audioEngine.playFromCustomPool(customAudioPool)
                        else audioEngine.playAgeMatchedRandom(isChildPack)
                        if (mode.loadLevel >= 2) {
                            launch {
                                delay(Random.nextLong(220L, 420L))
                                if (isActive) {
                                    if (customAudioPool.isNotEmpty()) audioEngine.playFromCustomPool(customAudioPool)
                                    else audioEngine.playAgeMatchedRandom(isChildPack)
                                }
                            }
                        }
                    }
                }
                delay(clipDur)
                activeDistractors = emptyList()
                delay(500L)
            }
        }

        trials.forEachIndexed { idx, spec ->
            runtime.activeStageMode = spec.distractorMode
            synchronized(runtime.currentResponses) {
                runtime.currentResponses.clear()
                runtime.currentSpec = spec
                runtime.presentationNano = System.nanoTime()
                runtime.inStimulusWindow = true
            }
            currentStage = spec.stageIndex
            stageLabel = spec.distractorMode.stageTitle
            progressFraction = idx.toFloat() / trials.size.coerceAtLeast(1)
            showingStimulus = true
            currentSymbol = spec.symbol
            feedbackFlash = null

            delay(spec.stimulusDurationMs)

            synchronized(runtime.currentResponses) { runtime.inStimulusWindow = false }
            showingStimulus = false
            currentSymbol = null

            delay(spec.voidDurationMs)

            val snap = synchronized(runtime.currentResponses) {
                DesktopTrialRecord(
                    spec = spec,
                    presentationUptimeMs = runtime.presentationNano / 1_000_000L,
                    responses = runtime.currentResponses.toList()
                )
            }
            runtime.recordedTrials.add(snap)
        }

        distractorJob.cancel()
        activeDistractors = emptyList()
        progressFraction = 1f

        if (isPractice) {
            onFinishPractice()
        } else {
            val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).toInt().coerceAtLeast(1)
            DesktopAdhdStorage.markFocusDayCompleted()
            val report = DesktopCptScoringEngine.evaluateSession(
                participantName = participantName,
                participantAge = participantAge,
                ageForm = ageForm,
                participantGender = participantGender,
                participantBirthDate = participantBirthDate,
                targetSymbol = target,
                trials = runtime.recordedTrials.toList(),
                totalDurationSec = elapsedSec,
                preContext = preContext,
                previousSessions = previousRecords,
                wrongKeyPresses = runtime.wrongKeyPresses,
                focusLossEvents = runtime.focusLossEvents
            )
            onFinishReal(report)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .clickable { handleInput(System.nanoTime(), fromKeyboard = false) }
    ) {
        // Minimal top progress bar + exit button
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = VoltLemon,
                trackColor = StudioSurfaceAlt
            )
            Text(
                if (isPractice) "ALIŞTIRMA" else "AŞAMA $currentStage / 8",
                color = StudioMuted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            TextButton(onClick = { confirmExit = true }) {
                Text("×", color = StudioMuted, fontSize = 22.sp)
            }
        }

        DesktopVisualDistractorLayer(distractors = activeDistractors)

        Box(modifier = Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            if (countdownNumber > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .background(StudioSurface, RoundedCornerShape(26.dp))
                        .border(1.5.dp, VoltLemonBorder, RoundedCornerShape(26.dp))
                        .padding(horizontal = 42.dp, vertical = 34.dp)
                ) {
                    Text(if (isPractice) "ALIŞTIRMA BAŞLIYOR" else "TEST BAŞLIYOR", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                    Text(countdownLabel, color = StudioWhite, fontSize = if (countdownLabel.length > 2) 52.sp else 78.sp, fontWeight = FontWeight.Black)
                    DesktopStimulusCard(symbol = target, cardSize = 138.dp, highlightBorder = true)
                    Text(
                        "YALNIZCA ${target.displayName.uppercase()} GÖRDÜĞÜNÜZDE SPACE / ENTER VEYA TIKLAYIN",
                        color = StudioWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (showingStimulus && currentSymbol != null) {
                DesktopStimulusCard(symbol = currentSymbol!!, cardSize = 264.dp)
            } else {
                Box(
                    modifier = Modifier.size(264.dp).border(1.dp, StudioBorder, RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(7.dp).background(StudioBorderStrong, RoundedCornerShape(50)))
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            feedbackFlash?.let { msg ->
                Text(
                    msg,
                    color = VoltLemon,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .background(VoltLemonSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, VoltLemonBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Text("SAYIN STUDIO • ODAK v$APP_VERSION", color = StudioBorderStrong, fontSize = 10.sp, letterSpacing = 1.8.sp)
        }

        if (confirmExit) {
            AlertDialog(
                onDismissRequest = { confirmExit = false },
                containerColor = StudioSurface,
                title = { Text("Oturumu sonlandırmak istiyor musunuz?", color = StudioWhite, fontWeight = FontWeight.Black) },
                text = { Text("Tamamlanmamış oturum kaydedilmez.", color = StudioSilver) },
                confirmButton = {
                    DesktopPrimaryButton("Evet, Çık", height = 38.dp, onClick = { confirmExit = false; onCancel() })
                },
                dismissButton = {
                    TextButton(onClick = { confirmExit = false }) { Text("Devam Et", color = StudioSilver) }
                }
            )
        }
    }
}

// =====================================================================
// 4. TAM KLİNİK RAPOR EKRANI (4 İNDEKS + 8 AŞAMA EĞRİSİ + PDF + CSV)
// =====================================================================
@Composable
fun DesktopReportScreen(
    report: DesktopSessionReport,
    statusMessage: String,
    onSavePdf: () -> Unit,
    onSaveCsv: () -> Unit,
    onCopySummary: () -> Unit = {},
    onBack: () -> Unit
) {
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SAYIN STUDIO • RAPOR #${report.sessionId}", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        DesktopStatusBadge(report.validity.statusLabel, accent = report.validity.isValid, danger = !report.validity.isValid)
                    }
                    Text(report.participantName, color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Text(
                        "${report.participantAge} yaş • ${report.participantGender.label}" +
                            (if (report.participantBirthDate.isNotBlank()) " • Doğum: ${report.participantBirthDate}" else "") +
                            " • ${report.ageForm.label} • Hedef: ${report.targetSymbol.displayName}",
                        color = StudioSilver,
                        fontSize = 12.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesktopPrimaryButton("PDF Kaydet", onClick = onSavePdf, height = 42.dp)
                    DesktopSecondaryButton("CSV Ham Veri", accent = true, onClick = onSaveCsv, height = 42.dp)
                    DesktopSecondaryButton("Özeti Kopyala", onClick = onCopySummary, height = 42.dp)
                    DesktopSecondaryButton("Test Merkezi", onClick = onBack, height = 42.dp)
                }
            }

            if (statusMessage.isNotBlank()) {
                Text(statusMessage, color = VoltLemon, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }

            // 4 Main Indices
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(report.attention, report.timeliness, report.impulsivity, report.hyperactivity).forEachIndexed { idx, summary ->
                    DesktopCard(modifier = Modifier.weight(1f), highlighted = idx == 0, padding = 16.dp, spacing = 6.dp) {
                        Text(summary.name.uppercase(Locale("tr", "TR")), color = if (idx == 0) VoltLemon else StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                        Text("%${String.format(Locale.US, "%.1f", summary.scorePercent)}", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        LinearProgressIndicator(
                            progress = { (summary.scorePercent / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                            color = VoltLemon,
                            trackColor = StudioSurfaceAlt
                        )
                        Text("${summary.level.badgeCode} • ${summary.severity.code}", color = StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // SDT + RT Summary Strip
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DesktopMetricTile("Ayırt Edicilik (d')", String.format(Locale.US, "%.2f", report.sdt.dPrime), report.sdt.responseStyleLabel, accent = true, modifier = Modifier.weight(1.2f))
                DesktopMetricTile("Ort. Tepki (RT)", "${report.meanReactionTimeMs.toInt()} ms", "SD ${report.sdReactionTimeMs.toInt()} ms • CV %${String.format(Locale.US, "%.1f", report.cvReactionTimePercent)}", modifier = Modifier.weight(1f))
                DesktopMetricTile("Hatalar", "${report.omissionErrors} İhmal / ${report.commissionErrors} Dürtü", "${report.repeatHyperErrors} tekrarlı • ${report.wrongKeyErrors} yanlış tuş", modifier = Modifier.weight(1f))
                DesktopMetricTile("Çeldirici Etkisi", report.distractorSensitivity.mostSensitiveChannel, "Yorgunluk: ${String.format(Locale.US, "%.1f", report.fatigueDropPercent)} puan", modifier = Modifier.weight(1.2f))
            }

            // 1–8 Stage Curve + Clinical Notes side-by-side
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DesktopCard(modifier = Modifier.weight(1f), padding = 20.dp, spacing = 12.dp) {
                    DesktopSectionLabel("1–8. AŞAMA DİKKAT EĞRİSİ")
                    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        val w = size.width; val h = size.height
                        listOf(0f, 0.5f, 1f).forEach { f -> drawLine(StudioBorder, Offset(0f, h * f), Offset(w, h * f), strokeWidth = 1.2f) }
                        val pts = report.stageMetrics.map { it.attentionPercent.toFloat().coerceIn(0f, 100f) }
                        if (pts.size > 1) {
                            val path = Path()
                            pts.forEachIndexed { i, v ->
                                val x = (i.toFloat() / (pts.size - 1)) * w
                                val y = h - (v / 100f) * h
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                drawCircle(VoltLemon, 6f, Offset(x, y))
                            }
                            drawPath(path, VoltLemon, style = Stroke(width = 4f, cap = StrokeCap.Round))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        (1..8).forEach { Text("A$it", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }

                DesktopCard(modifier = Modifier.weight(1.1f), padding = 20.dp, spacing = 8.dp) {
                    DesktopSectionLabel("GÖZLEM & PSİKOMETRİK NOTLAR")
                    report.clinicalNotes.forEach { note ->
                        Text("— $note", color = StudioSilver, fontSize = 11.5.sp, lineHeight = 16.5.sp)
                    }
                }
            }
        }
    }
}

// =====================================================================
// 5. RAPOR ARŞİVİ (PIN KİLİDİ + KARŞILAŞTIRMALI PDF + SİLME)
// =====================================================================
@Composable
fun DesktopHistoryScreen(
    records: List<DesktopSessionRecord>,
    hasPin: Boolean,
    onVerifyPin: (String) -> Boolean,
    statusMessage: String,
    onOpenTrends: () -> Unit,
    onSaveSinglePdf: (DesktopSessionRecord) -> Unit,
    onSaveComparisonPdf: () -> Unit,
    onDeleteRecord: (String) -> Unit
) {
    var unlocked by remember(hasPin) { mutableStateOf(!hasPin) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("RAPOR ARŞİVİ", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.8.sp)
                    Text("${records.size} kayıtlı yerel oturum • %100 çevrimdışı", color = StudioMuted, fontSize = 12.sp)
                }
                if (unlocked) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DesktopPrimaryButton("Trend Grafiği", onClick = onOpenTrends, height = 40.dp)
                        if (records.size >= 2) {
                            DesktopSecondaryButton("Son 2 Testi Karşılaştır (PDF)", accent = true, onClick = onSaveComparisonPdf, height = 40.dp)
                        }
                    }
                }
            }

            if (statusMessage.isNotBlank()) {
                Text(statusMessage, color = VoltLemon, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }

            if (!unlocked) {
                DesktopCard(modifier = Modifier.widthIn(max = 460.dp), padding = 24.dp, spacing = 12.dp) {
                    DesktopSectionLabel("EBEVEYN / UZMAN PIN KİLİDİ", trailing = "SHA-256")
                    Text("Arşiv raporlarını görüntülemek için 4 haneli PIN kodunu girin.", color = StudioSilver, fontSize = 12.5.sp)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pinInput = it; pinError = false } },
                        label = { Text("4 Haneli PIN") },
                        singleLine = true,
                        colors = desktopTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError) Text("Hatalı PIN kodu.", color = StudioDanger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    DesktopPrimaryButton(
                        text = "Kilidi Aç",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (onVerifyPin(pinInput)) { unlocked = true; pinError = false }
                            else pinError = true
                        }
                    )
                }
            } else if (records.isEmpty()) {
                DesktopCard(padding = 36.dp) {
                    Text("Henüz kaydedilmiş test oturumu bulunmuyor.", color = StudioMuted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            } else {
                records.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(14.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${r.participantName} • #${r.sessionId}", color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 14.5.sp)
                                DesktopStatusBadge(r.ageFormLabel)
                            }
                            Text(
                                "Dikkat %${String.format(Locale.US, "%.1f", r.attentionScore)} • Zamanlama %${String.format(Locale.US, "%.1f", r.timelinessScore)} • d'=${String.format(Locale.US, "%.2f", r.dPrime)} • RT ${r.meanRtMs.toInt()} ms • Hedef: ${r.targetSymbolLabel}",
                                color = StudioSilver,
                                fontSize = 11.5.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DesktopSecondaryButton("PDF İndir", accent = true, height = 36.dp, onClick = { onSaveSinglePdf(r) })
                            TextButton(onClick = { onDeleteRecord(r.sessionId) }) { Text("Sil", color = StudioMuted, fontSize = 11.5.sp) }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// 6. GİZLİLİK, PIN, YEDEKLEME & KVKK EKRANI (PC'YE YENİ EKLENDİ!)
// =====================================================================
@Composable
fun DesktopPrivacyScreen(
    hasPin: Boolean,
    largeTextMode: Boolean,
    minimizeToTray: Boolean = true,
    statusMessage: String,
    onToggleLargeText: (Boolean) -> Unit,
    onToggleMinimizeToTray: (Boolean) -> Unit = {},
    onSavePin: (String?) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onWipeAll: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pinDraft by remember { mutableStateOf("") }
    var confirmWipe by remember { mutableStateOf(false) }
    val tabs = listOf("KVKK & Veri", "Lisans / EULA", "Sorumluluk Reddi", "Marka & Haklar")

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("GİZLİLİK, LİSANS & KVKK", color = StudioWhite, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp)
                Text("© 2026 SAYIN STUDIO • %100 Yerel ve Çevrimdışı Veri Mimarisi", color = StudioMuted, fontSize = 12.sp)
            }

            if (statusMessage.isNotBlank()) {
                Text(statusMessage, color = VoltLemon, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { idx, title ->
                    DesktopPillChip(title, selectedTab == idx, { selectedTab = idx }, modifier = Modifier.weight(1f))
                }
            }

            when (selectedTab) {
                0 -> {
                    DesktopCard(padding = 20.dp, spacing = 8.dp) {
                        DesktopSectionLabel("KVKK 6698 & GDPR AYDINLATMA ÖZETİ")
                        Text("• %100 cihaz içi (çevrimdışı) depolama: Hiçbir test sonucu, ad, doğum tarihi veya not uzak sunuculara gönderilmez.", color = StudioSilver, fontSize = 12.5.sp)
                        Text("• Reklam, analiz takipçisi veya üçüncü taraf veri satışı yoktur.", color = StudioSilver, fontSize = 12.5.sp)
                        Text("• Ebeveyn/Uzman PIN kodu tuzlu SHA-256 özeti olarak korunur.", color = StudioSilver, fontSize = 12.5.sp)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        DesktopCard(modifier = Modifier.weight(1f), padding = 20.dp, spacing = 12.dp) {
                            DesktopSectionLabel("ARŞİV PIN KİLİDİ", trailing = if (hasPin) "AKTİF" else "KAPALI")
                            OutlinedTextField(
                                value = pinDraft,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                                label = { Text("Yeni 4 Haneli PIN (Boş = Kaldır)") },
                                singleLine = true,
                                colors = desktopTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DesktopPrimaryButton("PIN Kaydet", height = 40.dp, onClick = {
                                    onSavePin(pinDraft.ifBlank { null })
                                    pinDraft = ""
                                })
                                if (hasPin) {
                                    DesktopSecondaryButton("PIN Kaldır", height = 40.dp, onClick = { onSavePin(null) })
                                }
                            }
                        }

                        DesktopCard(modifier = Modifier.weight(1f), padding = 20.dp, spacing = 12.dp) {
                            DesktopSectionLabel("YEDEKLEME & ERİŞİLEBİLİRLİK")
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Büyük Yazı / Erişilebilirlik Modu", color = StudioWhite, fontSize = 12.5.sp)
                                Switch(checked = largeTextMode, onCheckedChange = onToggleLargeText, colors = desktopSwitchColors())
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Kapatınca Sistem Tepsisine Küçült", color = StudioWhite, fontSize = 12.5.sp)
                                Switch(checked = minimizeToTray, onCheckedChange = onToggleMinimizeToTray, colors = desktopSwitchColors())
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DesktopSecondaryButton("Evrensel Yedek Al", accent = true, onClick = onExportBackup, modifier = Modifier.weight(1f))
                                DesktopSecondaryButton("Android/PC İçe Aktar", onClick = onImportBackup, modifier = Modifier.weight(1f))
                            }
                            DesktopSecondaryButton(
                                text = "TÜM YEREL VERİLERİ KALICI SİL",
                                danger = true,
                                onClick = { confirmWipe = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                1 -> DesktopCard(padding = 22.dp, spacing = 8.dp) {
                    DesktopSectionLabel("TESCİLLİ LİSANS & EULA")
                    Text("• Odak yazılımı, kaynak kodu, ses sentezleri ve arayüzleri SAYIN STUDIO'nun fikri mülkiyetindedir.", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• Yalnızca kişisel, ticari olmayan eğitim ve kendini takip amaçlı kullanım izni verilir.", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• Yazılı izin olmaksızın yeniden dağıtım, ticari satış veya tersine mühendislik yasaktır.", color = StudioSilver, fontSize = 12.5.sp)
                }
                2 -> DesktopCard(padding = 22.dp, spacing = 8.dp) {
                    DesktopSectionLabel("TIBBİ TANI & SORUMLULUK REDDİ")
                    Text("• Odak TIBBİ BİR CİHAZ DEĞİLDİR ve DEHB dahil hiçbir tıbbi/psikolojik tanı koymaz veya tedavi etmez.", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• Skorlar, Z-değeri tahminleri ve yaş/cinsiyet referans notları yalnızca gözlem ve öz-takip amaçlıdır.", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• Işığa duyarlılık, baş dönmesi veya göz yorgunluğu hissederseniz testi derhal sonlandırın.", color = StudioMuted, fontSize = 12.sp)
                }
                else -> DesktopCard(padding = 22.dp, spacing = 8.dp) {
                    DesktopSectionLabel("MARKA BAĞIMSIZLIĞI & BİLDİRİMLER")
                    Text("• Odak; MOXO®, Conners CPT® veya başka bir ticari klinik test markasıyla ilişkili değildir.", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• Kotlin / Compose Multiplatform / Coroutines: Apache License 2.0", color = StudioSilver, fontSize = 12.5.sp)
                    Text("• OpenPDF: LGPL / MPL • Sürüm: v$APP_VERSION • Geliştirici: SAYIN STUDIO (github.com/m4nyax)", color = StudioMuted, fontSize = 12.sp)
                }
            }
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            containerColor = StudioSurface,
            title = { Text("Tüm yerel veriler silinsin mi?", color = StudioDanger, fontWeight = FontWeight.Black) },
            text = { Text("Tüm test oturumları, profiller, notlar, görevler ve oyun istatistikleri kalıcı olarak silinecek.", color = StudioSilver) },
            confirmButton = {
                DesktopSecondaryButton("Evet, Kalıcı Sil", danger = true, height = 38.dp, onClick = { confirmWipe = false; onWipeAll() })
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("İptal", color = StudioSilver) }
            }
        )
    }
}

// =====================================================================
// 7. SAYIN STUDIO EKOSİSTEM VİTRİNİ (VEKTÖR ROZETLER + OTA)
// =====================================================================
private data class DesktopStudioProduct(
    val key: String,
    val name: String,
    val category: String,
    val summary: String,
    val status: String,
    val url: String
)

@Composable
fun DesktopStudioScreen(statusMessage: String, onCheckUpdate: () -> Unit) {
    val email = "sayinenes66123@gmail.com"
    val logo = remember {
        runCatching {
            val s = DesktopAudioEngine::class.java.getResourceAsStream("/images/studio_logo.png")
            if (s != null) loadImageBitmap(s) else null
        }.getOrNull()
    }
    val apps = remember {
        listOf(
            DesktopStudioProduct("odak_cpt", "Odak", "Bilişsel Performans", "DEHB günlük yaşam asistanı, 8 aşamalı d-CPT testi, 4 kanallı ses mikseri, 6 odak oyunu ve çevrimdışı PDF/CSV raporlama.", "v$APP_VERSION • Kurulu", "https://github.com/m4nyax/odak-cpt-android/releases/latest"),
            DesktopStudioProduct("kyktagram", "KYKTagram", "Öğrenci & Kampüs", "KYK ve kampüs yaşamını tek çatı altında toplayan sade, hızlı ve topluluk odaklı sosyal deneyim.", "GitHub Sürümü", "https://github.com/m4nyax/kyktagram/releases/latest"),
            DesktopStudioProduct("salyakasa", "SalyaKasa", "Kişisel Finans", "İnternetsiz çalışan, gizlilik odaklı bütçe, harcama ve birikim takip asistanı.", "Geliştirmede", "https://github.com/m4nyax"),
            DesktopStudioProduct("salyadpi", "SalyaDpi", "Ağ & Gizlilik", "Yerel DNS/DoH yönetimi, bağlantı profili optimizasyonu ve izleyici filtreleme aracı.", "Geliştirmede", "https://github.com/m4nyax"),
            DesktopStudioProduct("vara", "Vara", "Üretkenlik", "Sade arayüzlü, dikkat dağıtmayan günlük planlama ve kişisel düzen aracı.", "Planlanıyor", "https://github.com/m4nyax"),
            DesktopStudioProduct("spotlog", "SpotLog", "Kayıt & Arşiv", "Konum, anı ve gözlem notlarını düzenli kartlar halinde çevrimdışı saklayan günlük.", "Planlanıyor", "https://github.com/m4nyax"),
            DesktopStudioProduct("salyabelge", "SalyaBelge", "Belge & PDF", "Belgeleri hızlıca tarama, düzenleme, birleştirme ve PDF olarak dışa aktarma stüdyosu.", "Geliştirmede", "https://github.com/m4nyax")
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Card
            DesktopCard(highlighted = false, padding = 26.dp, spacing = 10.dp) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (logo != null) {
                        Image(bitmap = logo, contentDescription = "SAYIN STUDIO", modifier = Modifier.size(74.dp).clip(RoundedCornerShape(18.dp)).border(1.5.dp, VoltLemonBorder, RoundedCornerShape(18.dp)))
                    }
                    Text("SAYIN STUDIO", color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Siyah • Beyaz • Elektrolit Volt Limon Ekosistemi — Reklamsız, gizlilik ve yerel veri öncelikli yazılımlar.", color = StudioSilver, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopSecondaryButton("GitHub", onClick = { runCatching { Desktop.getDesktop().browse(URI("https://github.com/m4nyax")) } })
                        DesktopPrimaryButton("Güncelleme Kontrolü", height = 42.dp, onClick = onCheckUpdate)
                    }
                    if (statusMessage.isNotBlank()) Text(statusMessage, color = VoltLemon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            DesktopSectionLabel("EKOSİSTEM UYGULAMALARI", trailing = "${apps.size} ÜRÜN")

            apps.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { app ->
                        val isActiveApp = app.key == "odak_cpt" || app.key == "kyktagram"
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioSurface)
                                .border(1.dp, if (app.key == "odak_cpt") VoltLemonBorder else StudioBorder, RoundedCornerShape(16.dp))
                                .clickable { runCatching { Desktop.getDesktop().browse(URI(app.url)) } }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DesktopStudioAppBadgeIcon(appKey = app.key, sizeDp = 48.dp, accent = isActiveApp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(app.name, color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                    DesktopStatusBadge(app.status, accent = app.key == "odak_cpt")
                                }
                                Text(app.category, color = VoltLemon.copy(alpha = 0.8f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                Text(app.summary, color = StudioSilver, fontSize = 11.5.sp, lineHeight = 16.sp)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            DesktopCard(padding = 18.dp, spacing = 6.dp) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("İLETİŞİM VE GERİ BİLDİRİM", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text(email, color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { runCatching { Desktop.getDesktop().mail(URI("mailto:$email")) } }) { Text("E-posta Gönder", color = VoltLemon, fontWeight = FontWeight.Bold) }
                        TextButton(onClick = { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(email), null) }) { Text("Kopyala", color = StudioSilver) }
                    }
                }
            }

            Text(
                text = buildAnnotatedString {
                    append("Muhammed Enes ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = VoltLemon)) { append("SAYIN") }
                    append("  •  SAYIN STUDIO")
                },
                color = StudioSilver,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
        }
    }
}
