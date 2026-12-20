package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.awt.Dimension
import java.net.URI

fun main() = application {
    val windowState = rememberWindowState(
        size = DpSize(1220.dp, 780.dp),
        position = WindowPosition.Aligned(androidx.compose.ui.Alignment.Center)
    )
    val audioEngine = remember { DesktopAudioEngine() }
    val ambientMixer = remember { DesktopAmbientMixer() }
    var settings by remember { mutableStateOf(DesktopStorage.loadSettings()) }
    audioEngine.volume = settings.distractorVolume

    var screen by remember { mutableStateOf(DesktopScreen.SPLASH) }
    var records by remember { mutableStateOf(DesktopStorage.listRecords()) }
    var lastReport by remember { mutableStateOf<DesktopSessionRecord?>(null) }

    var participantName by remember { mutableStateOf("Katılımcı") }
    var participantAge by remember { mutableStateOf("22") }
    var participantGender by remember { mutableStateOf("Belirtilmedi") }
    var participantBirthDate by remember { mutableStateOf("") }
    var selectedTarget by remember { mutableStateOf(DesktopStimulus.SOLID_STAR) }
    var totalTrials by remember { mutableStateOf(40) }
    var statusMessage by remember { mutableStateOf("") }
    var pendingUpdate by remember { mutableStateOf<DesktopReleaseInfo?>(null) }
    var showQuickDump by remember { mutableStateOf(false) }

    // Hardware key trigger callback for millisecond-precision Space / Enter test input
    var onTestKeyPress by remember { mutableStateOf<((Long) -> Unit)?>(null) }
    val scope = rememberCoroutineScope()

    val iconPainter = remember {
        runCatching {
            val s = DesktopAudioEngine::class.java.getResourceAsStream("/images/studio_logo.png")
            if (s != null) BitmapPainter(loadImageBitmap(s)) else null
        }.getOrNull()
    }

    Window(
        onCloseRequest = {
            ambientMixer.release()
            exitApplication()
        },
        title = "Odak v$APP_VERSION — Salyasümükoğulları Studio",
        state = windowState,
        icon = iconPainter,
        onPreviewKeyEvent = { ev ->
            if (ev.type == KeyEventType.KeyDown) {
                when {
                    ev.isCtrlPressed && ev.key == Key.B -> {
                        if (screen != DesktopScreen.TEST) {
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
                        if (screen == DesktopScreen.TEST && cb != null) {
                            cb(System.nanoTime())
                            true
                        } else false
                    }
                    else -> false
                }
            } else false
        }
    ) {
        LaunchedEffect(Unit) {
            window.minimumSize = Dimension(960, 640)
            val res = DesktopUpdateChecker.check(skippedTag = settings.skippedVersionTag)
            res.onSuccess { if (it != null) pendingUpdate = it }
        }

        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = StudioWhite,
                onPrimary = StudioBlack,
                background = StudioBlack,
                surface = StudioSurface,
                onSurface = StudioWhite
            )
        ) {
            Surface(modifier = Modifier.fillMaxSize().background(StudioBlack), color = StudioBlack) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (screen) {
                            DesktopScreen.SPLASH -> DesktopSplashScreen { screen = DesktopScreen.TODAY }

                            DesktopScreen.TODAY -> DesktopTodayScreen(
                                onOpenFocus = { screen = DesktopScreen.FOCUS },
                                onOpenTest = { screen = DesktopScreen.HOME },
                                onOpenTrends = { records = DesktopStorage.listRecords(); screen = DesktopScreen.TRENDS },
                                onOpenDistractorLab = { screen = DesktopScreen.DISTRACTOR_LAB }
                            )

                            DesktopScreen.FOCUS -> DesktopFocusZoneScreen(mixer = ambientMixer)

                            DesktopScreen.HOME -> DesktopHomeScreen(
                                name = participantName,
                                onName = { participantName = it },
                                age = participantAge,
                                onAge = { if (it.all(Char::isDigit) && it.length <= 3) participantAge = it },
                                gender = participantGender,
                                onGender = { participantGender = it },
                                birthDate = participantBirthDate,
                                onBirthDate = { participantBirthDate = it },
                                target = selectedTarget,
                                onTarget = { selectedTarget = it },
                                trialCount = totalTrials,
                                onTrialCount = { totalTrials = it },
                                volume = settings.distractorVolume,
                                onVolume = { v ->
                                    settings = settings.copy(distractorVolume = v)
                                    audioEngine.volume = v
                                    DesktopStorage.saveSettings(settings)
                                },
                                onTestSound = { audioEngine.playRandom() },
                                onOpenGames = { screen = DesktopScreen.GAMES_GATE },
                                onOpenDistractorLab = { screen = DesktopScreen.DISTRACTOR_LAB },
                                onStartTest = {
                                    windowState.placement = WindowPlacement.Fullscreen
                                    screen = DesktopScreen.TEST
                                }
                            )

                            DesktopScreen.TEST -> DesktopTestScreen(
                                participantName = participantName.ifBlank { "Katılımcı" },
                                participantAge = participantAge.toIntOrNull() ?: 22,
                                participantGender = participantGender,
                                participantBirthDate = participantBirthDate,
                                target = selectedTarget,
                                totalTrials = totalTrials,
                                audioEngine = audioEngine,
                                registerKeyHandler = { handler -> onTestKeyPress = handler },
                                onCancel = {
                                    onTestKeyPress = null
                                    windowState.placement = WindowPlacement.Floating
                                    screen = DesktopScreen.HOME
                                },
                                onFinish = { record ->
                                    onTestKeyPress = null
                                    windowState.placement = WindowPlacement.Floating
                                    DesktopStorage.saveRecord(record)
                                    records = DesktopStorage.listRecords()
                                    lastReport = record
                                    screen = DesktopScreen.REPORT
                                }
                            )

                            DesktopScreen.REPORT -> {
                                val rep = lastReport
                                if (rep != null) {
                                    DesktopReportScreen(
                                        record = rep,
                                        statusMessage = statusMessage,
                                        onSavePdf = {
                                            val f = DesktopPdfExporter.saveSingleSessionDialog(rep)
                                            statusMessage = if (f != null) "PDF kaydedildi: ${f.name}" else "Kaydetme iptal edildi."
                                        },
                                        onBack = { statusMessage = ""; screen = DesktopScreen.HOME }
                                    )
                                } else screen = DesktopScreen.HOME
                            }

                            DesktopScreen.HISTORY -> DesktopHistoryScreen(
                                records = records,
                                statusMessage = statusMessage,
                                onOpenTrends = { records = DesktopStorage.listRecords(); screen = DesktopScreen.TRENDS },
                                onSaveSinglePdf = { r ->
                                    val f = DesktopPdfExporter.saveSingleSessionDialog(r)
                                    statusMessage = if (f != null) "PDF kaydedildi: ${f.name}" else ""
                                },
                                onSaveComparisonPdf = {
                                    if (records.size >= 2) {
                                        val f = DesktopPdfExporter.saveComparisonDialog(records[0], records[1])
                                        statusMessage = if (f != null) "Karşılaştırmalı PDF: ${f.name}" else ""
                                    }
                                }
                            )

                            DesktopScreen.TRENDS -> DesktopTrendsScreen(
                                records = records,
                                onBack = { screen = DesktopScreen.HISTORY }
                            )

                            DesktopScreen.DISTRACTOR_LAB -> DesktopDistractorLabScreen(
                                audioEngine = audioEngine,
                                onBack = { screen = DesktopScreen.HOME }
                            )

                            DesktopScreen.GAMES_GATE -> DesktopGamesGateScreen(
                                onEnter = { screen = DesktopScreen.GAMES },
                                onBack = { screen = DesktopScreen.HOME }
                            )

                            DesktopScreen.GAMES -> DesktopGamesHubScreen(
                                onBack = { screen = DesktopScreen.HOME }
                            )

                            DesktopScreen.STUDIO -> DesktopStudioScreen(
                                statusMessage = statusMessage,
                                onCheckUpdate = {
                                    scope.launch {
                                        statusMessage = "Kontrol ediliyor..."
                                        val res = DesktopUpdateChecker.check(ignoreSkipped = true)
                                        res.onSuccess { info ->
                                            if (info != null) { pendingUpdate = info; statusMessage = "" }
                                            else statusMessage = "Güncelsiniz (v$APP_VERSION)."
                                        }.onFailure {
                                            statusMessage = "GitHub erişimi yok."
                                        }
                                    }
                                }
                            )
                        }
                    }

                    val showNav = screen in setOf(
                        DesktopScreen.TODAY,
                        DesktopScreen.FOCUS,
                        DesktopScreen.HOME,
                        DesktopScreen.HISTORY,
                        DesktopScreen.TRENDS,
                        DesktopScreen.DISTRACTOR_LAB,
                        DesktopScreen.GAMES_GATE,
                        DesktopScreen.STUDIO
                    )
                    if (showNav) {
                        DesktopBottomNavBar(current = screen) { target ->
                            statusMessage = ""
                            if (target == DesktopScreen.HISTORY) records = DesktopStorage.listRecords()
                            screen = target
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
                        title = { Text("Yeni Sürüm: ${upd.versionTag}", color = StudioWhite, fontWeight = FontWeight.Black) },
                        text = { Text(upd.notes.take(400), color = StudioSilver, fontSize = 12.sp) },
                        confirmButton = {
                            Button(
                                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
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
                            ) { Text(if (upd.exeDownloadUrl.isNullOrBlank()) "GitHub'da Aç" else "İndir ve Kur") }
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
