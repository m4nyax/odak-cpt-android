package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.net.URI

fun main() = application {
    val windowState = rememberWindowState(
        size = DpSize(1280.dp, 820.dp),
        position = WindowPosition.Aligned(Alignment.Center)
    )
    val trayState = rememberTrayState()
    val audioEngine = remember { DesktopAudioEngine() }
    val ambientMixer = remember { DesktopAmbientMixer() }
    var settings by remember { mutableStateOf(DesktopStorage.loadSettings()) }
    audioEngine.volume = settings.distractorVolume

    var windowVisible by remember { mutableStateOf(true) }
    var screen by remember { mutableStateOf(DesktopScreen.SPLASH) }
    var records by remember { mutableStateOf(DesktopStorage.listRecords()) }
    var savedProfiles by remember { mutableStateOf(DesktopStorage.listProfiles()) }
    var hasPin by remember { mutableStateOf(DesktopStorage.hasParentPin()) }
    var lastReport by remember { mutableStateOf<DesktopSessionReport?>(null) }

    var participantName by remember { mutableStateOf("") }
    var participantAge by remember { mutableStateOf("22") }
    var participantGender by remember { mutableStateOf(DesktopGender.UNSPECIFIED) }
    var participantBirthDate by remember { mutableStateOf("") }
    var selectedForm by remember { mutableStateOf(DesktopAgeForm.ADULT_13_PLUS) }
    var consentAccepted by remember { mutableStateOf(false) }
    var preContext by remember { mutableStateOf(DesktopPreContext()) }
    var selectedTarget by remember {
        mutableStateOf(
            if (settings.lockTargetSymbol && settings.lastTargetSymbolName.isNotBlank()) {
                DesktopStimulus.entries.firstOrNull { it.name == settings.lastTargetSymbolName }
                    ?: DesktopProtocolGenerator.pickNextTargetSymbol()
            } else {
                DesktopProtocolGenerator.pickNextTargetSymbol(settings.lastTargetSymbolName)
            }
        )
    }
    var customPracticeAudio by remember { mutableStateOf<List<DesktopAudio>>(emptyList()) }
    var practiceReturnScreen by remember { mutableStateOf(DesktopScreen.CALIBRATION) }
    var gameDistractorsEnabled by remember { mutableStateOf(false) }
    var ambientActive by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var pendingUpdate by remember { mutableStateOf<DesktopReleaseInfo?>(null) }
    var showQuickDump by remember { mutableStateOf(false) }

    // Hardware key & focus-loss callbacks for millisecond-precision d-CPT measurement
    var onTestKeyPress by remember { mutableStateOf<((Long) -> Unit)?>(null) }
    var onWrongKeyPress by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onFocusLost by remember { mutableStateOf<(() -> Unit)?>(null) }
    val scope = rememberCoroutineScope()

    val iconPainter = remember {
        runCatching {
            val s = DesktopAudioEngine::class.java.getResourceAsStream("/images/odak_app_icon.png")
                ?: DesktopAudioEngine::class.java.getResourceAsStream("/images/studio_logo.png")
            if (s != null) BitmapPainter(loadImageBitmap(s)) else null
        }.getOrNull()
    }

    // Native Windows System Tray (keeps ambient audio running quietly in background!)
    if (iconPainter != null) {
        Tray(
            state = trayState,
            icon = iconPainter,
            tooltip = "Odak v$APP_VERSION — SAYIN STUDIO",
            onAction = { windowVisible = true },
            menu = {
                Item("Odak Penceresini Göster") { windowVisible = true }
                Item("Hızlı Akıl Boşaltma (Ctrl+B)") {
                    windowVisible = true
                    if (screen != DesktopScreen.TEST && screen != DesktopScreen.PRACTICE) {
                        showQuickDump = true
                    }
                }
                Item("Ortam Seslerini Sustur") {
                    ambientMixer.stopAll()
                    ambientActive = false
                }
                Separator()
                Item("Çıkış") {
                    ambientMixer.release()
                    exitApplication()
                }
            }
        )
    }

    Window(
        visible = windowVisible,
        onCloseRequest = {
            if (settings.minimizeToTray && iconPainter != null && screen != DesktopScreen.TEST) {
                windowVisible = false
            } else {
                ambientMixer.release()
                exitApplication()
            }
        },
        title = "Odak v$APP_VERSION — SAYIN STUDIO",
        state = windowState,
        icon = iconPainter,
        onPreviewKeyEvent = { ev ->
            if (ev.type == KeyEventType.KeyDown) {
                when {
                    ev.isCtrlPressed && ev.key == Key.B -> {
                        if (screen != DesktopScreen.TEST && screen != DesktopScreen.PRACTICE) {
                            showQuickDump = true
                            true
                        } else false
                    }
                    ev.key == Key.F11 -> {
                        windowState.placement = if (windowState.placement == WindowPlacement.Fullscreen) {
                            WindowPlacement.Floating
                        } else {
                            WindowPlacement.Fullscreen
                        }
                        true
                    }
                    ev.key == Key.Spacebar || ev.key == Key.Enter -> {
                        val cb = onTestKeyPress
                        if ((screen == DesktopScreen.TEST || screen == DesktopScreen.PRACTICE) && cb != null) {
                            cb(System.nanoTime())
                            true
                        } else false
                    }
                    screen == DesktopScreen.TEST && ev.key != Key.Escape -> {
                        // MOXO standard: wrong-key presses outside Space/Enter count toward motor hyperactivity
                        onWrongKeyPress?.invoke()
                        false
                    }
                    else -> false
                }
            } else false
        }
    ) {
        LaunchedEffect(Unit) {
            window.minimumSize = Dimension(1024, 680)
            val res = DesktopUpdateChecker.check(skippedTag = settings.skippedVersionTag)
            res.onSuccess { if (it != null) pendingUpdate = it }
        }

        // Alt+Tab / Window Focus-Loss EVI Validity Tracker during active d-CPT Test
        DisposableEffect(window) {
            val listener = object : WindowAdapter() {
                override fun windowLostFocus(e: WindowEvent?) {
                    if (screen == DesktopScreen.TEST) {
                        onFocusLost?.invoke()
                    }
                }
            }
            window.addWindowFocusListener(listener)
            onDispose { window.removeWindowFocusListener(listener) }
        }

        MaterialTheme(colorScheme = DesktopVoltColorScheme) {
            Surface(modifier = Modifier.fillMaxSize().background(StudioBlack), color = StudioBlack) {
                val showSidebar = screen !in setOf(DesktopScreen.SPLASH, DesktopScreen.TEST, DesktopScreen.PRACTICE)

                Row(modifier = Modifier.fillMaxSize()) {
                    if (showSidebar) {
                        DesktopSideNavRail(
                            current = screen,
                            ambientActive = ambientActive,
                            onSelect = { target ->
                                statusMessage = ""
                                if (target == DesktopScreen.HISTORY) {
                                    records = DesktopStorage.listRecords()
                                    hasPin = DesktopStorage.hasParentPin()
                                }
                                screen = target
                            },
                            onOpenQuickDump = { showQuickDump = true }
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (screen) {
                            DesktopScreen.SPLASH -> DesktopSplashScreen { screen = DesktopScreen.TODAY }

                            DesktopScreen.TODAY -> DesktopTodayScreen(
                                onOpenFocus = { screen = DesktopScreen.FOCUS },
                                onOpenTest = { screen = DesktopScreen.HOME },
                                onOpenTrends = { records = DesktopStorage.listRecords(); screen = DesktopScreen.TRENDS }
                            )

                            DesktopScreen.FOCUS -> DesktopFocusZoneScreen(
                                mixer = ambientMixer,
                                onPlayChime = { audioEngine.playCompletionChime() },
                                onAmbientStateChanged = { ambientActive = it }
                            )

                            DesktopScreen.HOME -> DesktopHomeScreen(
                                name = participantName,
                                onName = { participantName = it },
                                age = participantAge,
                                onAge = { participantAge = it },
                                gender = participantGender,
                                onGender = { participantGender = it },
                                birthDate = participantBirthDate,
                                onBirthDate = { dob, computedAge ->
                                    participantBirthDate = dob
                                    if (computedAge != null && computedAge in 1..120) {
                                        participantAge = computedAge.toString()
                                        if (selectedForm != DesktopAgeForm.QUICK_SCREENING) {
                                            selectedForm = if (computedAge <= 12) DesktopAgeForm.CHILD_6_12 else DesktopAgeForm.ADULT_13_PLUS
                                        }
                                    }
                                },
                                selectedForm = selectedForm,
                                onFormSelect = { selectedForm = it },
                                consentAccepted = consentAccepted,
                                onConsentChange = { consentAccepted = it },
                                savedProfiles = savedProfiles,
                                onSelectProfile = { p ->
                                    participantName = p.name
                                    participantGender = p.gender
                                    participantBirthDate = p.birthDate
                                    participantAge = p.age.toString()
                                    if (selectedForm != DesktopAgeForm.QUICK_SCREENING) {
                                        selectedForm = if (p.age <= 12) DesktopAgeForm.CHILD_6_12 else DesktopAgeForm.ADULT_13_PLUS
                                    }
                                },
                                onSaveCurrentProfile = {
                                    DesktopStorage.saveProfile(
                                        DesktopParticipantProfile(
                                            name = participantName,
                                            gender = participantGender,
                                            birthDate = participantBirthDate,
                                            age = participantAge.toIntOrNull() ?: 22
                                        )
                                    )
                                    savedProfiles = DesktopStorage.listProfiles()
                                },
                                onDeleteProfile = { id ->
                                    DesktopStorage.deleteProfile(id)
                                    savedProfiles = DesktopStorage.listProfiles()
                                },
                                colorblindSafeMode = settings.colorblindSafeMode,
                                onToggleColorblind = { en ->
                                    settings = settings.copy(colorblindSafeMode = en)
                                    DesktopStorage.saveSettings(settings)
                                },
                                targetPreview = selectedTarget,
                                onGoCalibration = { screen = DesktopScreen.CALIBRATION }
                            )

                            DesktopScreen.CALIBRATION -> DesktopCalibrationScreen(
                                selectedForm = selectedForm,
                                targetSymbol = selectedTarget,
                                onSelectTargetSymbol = { selectedTarget = it },
                                onCycleTargetSymbol = { selectedTarget = DesktopProtocolGenerator.cycleNextTargetSymbol(selectedTarget) },
                                preContext = preContext,
                                onContextChange = { preContext = it },
                                distractorVolume = settings.distractorVolume,
                                onVolumeChange = { v ->
                                    settings = settings.copy(distractorVolume = v)
                                    audioEngine.volume = v
                                    DesktopStorage.saveSettings(settings)
                                },
                                focusLockEnabled = settings.focusLock,
                                onToggleFocusLock = { en ->
                                    settings = settings.copy(focusLock = en)
                                    DesktopStorage.saveSettings(settings)
                                },
                                lockTargetSymbol = settings.lockTargetSymbol,
                                onToggleLockTarget = { locked ->
                                    settings = settings.copy(lockTargetSymbol = locked)
                                    DesktopStorage.saveSettings(settings)
                                },
                                onTestSound = { audioEngine.playAgeMatchedRandom(selectedForm.isChildPack) },
                                onStartPractice = {
                                    customPracticeAudio = emptyList()
                                    practiceReturnScreen = DesktopScreen.CALIBRATION
                                    screen = DesktopScreen.PRACTICE
                                },
                                onStartRealTest = {
                                    settings = settings.copy(lastTargetSymbolName = selectedTarget.name)
                                    DesktopStorage.saveSettings(settings)
                                    customPracticeAudio = emptyList()
                                    windowState.placement = WindowPlacement.Fullscreen
                                    screen = DesktopScreen.TEST
                                },
                                onBack = { screen = DesktopScreen.HOME }
                            )

                            DesktopScreen.PRACTICE -> DesktopTestScreen(
                                participantName = participantName.ifBlank { "Katılımcı" },
                                participantAge = participantAge.toIntOrNull() ?: 22,
                                participantGender = participantGender,
                                participantBirthDate = participantBirthDate,
                                ageForm = selectedForm,
                                target = selectedTarget,
                                preContext = preContext,
                                isPractice = true,
                                customAudioPool = customPracticeAudio,
                                previousRecords = records,
                                audioEngine = audioEngine,
                                registerKeyHandler = { onTestKeyPress = it },
                                onCancel = {
                                    onTestKeyPress = null
                                    screen = practiceReturnScreen
                                },
                                onFinishPractice = {
                                    onTestKeyPress = null
                                    screen = practiceReturnScreen
                                },
                                onFinishReal = {}
                            )

                            DesktopScreen.TEST -> DesktopTestScreen(
                                participantName = participantName.ifBlank { "Katılımcı" },
                                participantAge = participantAge.toIntOrNull() ?: 22,
                                participantGender = participantGender,
                                participantBirthDate = participantBirthDate,
                                ageForm = selectedForm,
                                target = selectedTarget,
                                preContext = preContext,
                                isPractice = false,
                                previousRecords = records,
                                audioEngine = audioEngine,
                                registerKeyHandler = { onTestKeyPress = it },
                                registerWrongKeyHandler = { onWrongKeyPress = it },
                                registerFocusLossHandler = { onFocusLost = it },
                                onCancel = {
                                    onTestKeyPress = null; onWrongKeyPress = null; onFocusLost = null
                                    windowState.placement = WindowPlacement.Floating
                                    screen = DesktopScreen.CALIBRATION
                                },
                                onFinishPractice = {},
                                onFinishReal = { report ->
                                    onTestKeyPress = null; onWrongKeyPress = null; onFocusLost = null
                                    windowState.placement = WindowPlacement.Floating
                                    val archiveRec = DesktopCptScoringEngine.toArchiveRecord(report)
                                    DesktopStorage.saveRecord(archiveRec)
                                    records = DesktopStorage.listRecords()
                                    lastReport = report
                                    if (!settings.lockTargetSymbol) {
                                        selectedTarget = DesktopProtocolGenerator.pickNextTargetSymbol(report.targetSymbol.name)
                                    }
                                    screen = DesktopScreen.REPORT
                                }
                            )

                            DesktopScreen.REPORT -> {
                                val rep = lastReport
                                if (rep != null) {
                                    DesktopReportScreen(
                                        report = rep,
                                        statusMessage = statusMessage,
                                        onSavePdf = {
                                            val f = DesktopPdfExporter.saveFullReportDialog(rep)
                                            statusMessage = if (f != null) "PDF kaydedildi: ${f.name}" else "PDF kaydetme iptal edildi."
                                        },
                                        onSaveCsv = {
                                            val f = DesktopCsvExporter.saveTrialsCsvDialog(rep)
                                            statusMessage = if (f != null) "CSV kaydedildi: ${f.name}" else "CSV kaydetme iptal edildi."
                                        },
                                        onCopySummary = {
                                            val txt = DesktopCptScoringEngine.buildShortSummaryText(rep)
                                            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(txt), null)
                                            statusMessage = "5 satırlık özet panoya kopyalandı."
                                        },
                                        onBack = { statusMessage = ""; screen = DesktopScreen.HOME }
                                    )
                                } else screen = DesktopScreen.HOME
                            }

                            DesktopScreen.HISTORY -> DesktopHistoryScreen(
                                records = records,
                                hasPin = hasPin,
                                onVerifyPin = { DesktopStorage.verifyParentPin(it) },
                                statusMessage = statusMessage,
                                onOpenTrends = { records = DesktopStorage.listRecords(); screen = DesktopScreen.TRENDS },
                                onSaveSinglePdf = { r ->
                                    val f = DesktopPdfExporter.saveSingleSessionDialog(r)
                                    statusMessage = if (f != null) "Arşiv PDF kaydedildi: ${f.name}" else ""
                                },
                                onSaveComparisonPdf = {
                                    if (records.size >= 2) {
                                        val f = DesktopPdfExporter.saveComparisonDialog(records[0], records[1])
                                        statusMessage = if (f != null) "Karşılaştırmalı PDF kaydedildi: ${f.name}" else ""
                                    }
                                },
                                onDeleteRecord = { id ->
                                    DesktopStorage.deleteRecord(id)
                                    records = DesktopStorage.listRecords()
                                    statusMessage = "Oturum silindi."
                                }
                            )

                            DesktopScreen.TRENDS -> DesktopTrendsScreen(
                                records = records,
                                onBack = { screen = DesktopScreen.HISTORY }
                            )

                            DesktopScreen.DISTRACTOR_LAB -> DesktopDistractorLabScreen(
                                audioEngine = audioEngine,
                                onStartCustomPractice = { pool ->
                                    customPracticeAudio = pool
                                    practiceReturnScreen = DesktopScreen.DISTRACTOR_LAB
                                    screen = DesktopScreen.PRACTICE
                                },
                                onBack = { screen = DesktopScreen.HOME }
                            )

                            DesktopScreen.GAMES_GATE -> DesktopGamesGateScreen(
                                hasCompletedTest = records.isNotEmpty(),
                                onGoToTest = { screen = DesktopScreen.HOME },
                                onEnter = { screen = DesktopScreen.GAMES },
                                onBack = { screen = DesktopScreen.TODAY }
                            )

                            DesktopScreen.GAMES -> DesktopGamesHubScreen(
                                audioEngine = audioEngine,
                                distractorsEnabled = gameDistractorsEnabled,
                                onToggleDistractors = { gameDistractorsEnabled = it },
                                onBack = { screen = DesktopScreen.TODAY }
                            )

                            DesktopScreen.PRIVACY -> DesktopPrivacyScreen(
                                hasPin = hasPin,
                                largeTextMode = settings.largeTextMode,
                                minimizeToTray = settings.minimizeToTray,
                                statusMessage = statusMessage,
                                onToggleLargeText = { en ->
                                    settings = settings.copy(largeTextMode = en)
                                    DesktopStorage.saveSettings(settings)
                                },
                                onToggleMinimizeToTray = { en ->
                                    settings = settings.copy(minimizeToTray = en)
                                    DesktopStorage.saveSettings(settings)
                                },
                                onSavePin = { pin ->
                                    DesktopStorage.setParentPin(pin)
                                    hasPin = DesktopStorage.hasParentPin()
                                    statusMessage = if (hasPin) "4 haneli arşiv PIN'i kaydedildi." else "Arşiv PIN kilidi kaldırıldı."
                                },
                                onExportBackup = {
                                    val f = DesktopStorage.exportBackupDialog()
                                    statusMessage = if (f != null) "Evrensel JSON yedek kaydedildi: ${f.name}" else "Yedekleme iptal edildi."
                                },
                                onImportBackup = {
                                    val ok = DesktopStorage.importBackupDialog()
                                    if (ok) {
                                        records = DesktopStorage.listRecords()
                                        savedProfiles = DesktopStorage.listProfiles()
                                        settings = DesktopStorage.loadSettings()
                                        hasPin = DesktopStorage.hasParentPin()
                                        statusMessage = "Android/PC yedeği başarıyla geri yüklendi."
                                    } else {
                                        statusMessage = "Geçerli yedek dosyası seçilmedi."
                                    }
                                },
                                onWipeAll = {
                                    DesktopStorage.wipeAllUserData()
                                    records = emptyList()
                                    savedProfiles = emptyList()
                                    lastReport = null
                                    hasPin = false
                                    settings = DesktopSettings()
                                    statusMessage = "Tüm yerel veriler kalıcı olarak silindi."
                                }
                            )

                            DesktopScreen.STUDIO -> DesktopStudioScreen(
                                statusMessage = statusMessage,
                                onCheckUpdate = {
                                    scope.launch {
                                        statusMessage = "Güncellemeler kontrol ediliyor..."
                                        val res = DesktopUpdateChecker.check(ignoreSkipped = true)
                                        res.onSuccess { info ->
                                            if (info != null) { pendingUpdate = info; statusMessage = "" }
                                            else statusMessage = "En güncel sürümü kullanıyorsunuz (v$APP_VERSION)."
                                        }.onFailure {
                                            statusMessage = "GitHub erişimi yok."
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                if (showQuickDump) {
                    DesktopQuickBrainDumpDialog(
                        onDismiss = { showQuickDump = false },
                        onSaved = { statusMessage = "Not akıl boşaltmaya kaydedildi." }
                    )
                }

                val upd = pendingUpdate
                if (upd != null) {
                    AlertDialog(
                        onDismissRequest = { pendingUpdate = null },
                        containerColor = StudioSurface,
                        title = { Text("Yeni Sürüm: ${upd.versionTag}", color = VoltLemon, fontWeight = FontWeight.Black) },
                        text = { Text(upd.notes.take(400), color = StudioSilver, fontSize = 12.sp) },
                        confirmButton = {
                            DesktopPrimaryButton(
                                text = if (upd.exeDownloadUrl.isNullOrBlank()) "GitHub'da Aç" else "İndir ve Kur",
                                height = 38.dp,
                                onClick = {
                                    if (upd.exeDownloadUrl.isNullOrBlank()) {
                                        runCatching { Desktop.getDesktop().browse(URI(upd.releasePageUrl)) }
                                        pendingUpdate = null
                                    } else {
                                        scope.launch {
                                            DesktopUpdateChecker.downloadAndRunInstaller(upd)
                                            pendingUpdate = null
                                        }
                                    }
                                }
                            )
                        },
                        dismissButton = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    settings = settings.copy(skippedVersionTag = upd.versionTag)
                                    DesktopStorage.saveSettings(settings)
                                    pendingUpdate = null
                                }) { Text("Atla", color = StudioMuted) }
                                TextButton(onClick = { pendingUpdate = null }) { Text("Sonra", color = StudioSilver) }
                            }
                        }
                    )
                }
            }
        }
    }
}
