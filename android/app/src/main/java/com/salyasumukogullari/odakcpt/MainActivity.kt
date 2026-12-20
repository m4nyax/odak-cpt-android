package com.salyasumukogullari.odakcpt

import android.Manifest
import android.app.DatePickerDialog
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.salyasumukogullari.odakcpt.analytics.CptScoringEngine
import com.salyasumukogullari.odakcpt.data.ParticipantProfile
import com.salyasumukogullari.odakcpt.data.ProfileStorage
import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.salyasumukogullari.odakcpt.ui.screens.OtherAppsScreen
import com.salyasumukogullari.odakcpt.ui.screens.TrendsScreen
import com.salyasumukogullari.odakcpt.data.BackupManager
import com.salyasumukogullari.odakcpt.util.AppLog
import com.salyasumukogullari.odakcpt.util.TurkishTtsHelper
import com.salyasumukogullari.odakcpt.data.GameStatsStorage
import com.salyasumukogullari.odakcpt.data.SessionStorage
import com.salyasumukogullari.odakcpt.ui.games.GamesHubScreen
import com.salyasumukogullari.odakcpt.engine.*
import com.salyasumukogullari.odakcpt.model.*
import com.salyasumukogullari.odakcpt.report.CsvExporter
import com.salyasumukogullari.odakcpt.report.PdfReportGenerator
import com.salyasumukogullari.odakcpt.sensors.CameraGazeEngine
import com.salyasumukogullari.odakcpt.sensors.SensorTelemetryEngine
import com.salyasumukogullari.odakcpt.ui.components.StimulusCardView
import com.salyasumukogullari.odakcpt.ui.components.VisualDistractorLayer
import com.salyasumukogullari.odakcpt.ui.theme.*
import com.salyasumukogullari.odakcpt.ui.components.StudioBottomNavBarV1
import com.salyasumukogullari.odakcpt.ui.screens.SplashScreen
import com.salyasumukogullari.odakcpt.util.GitHubUpdateChecker
import com.salyasumukogullari.odakcpt.util.UpdateCheckResult
import com.salyasumukogullari.odakcpt.util.UpdateReleaseInfo
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.engine.AmbientSoundMixer
import com.salyasumukogullari.odakcpt.ui.screens.AdhdTodayScreen
import com.salyasumukogullari.odakcpt.ui.screens.FocusZoneScreen
import java.io.File
import java.util.Locale

enum class AppScreen { SPLASH, TODAY, FOCUS, HOME, CALIBRATION, PRACTICE, TEST, REPORT, HISTORY, TRENDS, DISTRACTOR_LAB, PRIVACY, OTHER_APPS, GAMES_GATE, GAMES }

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: DistractorAudioEngine
    private lateinit var imuEngine: SensorTelemetryEngine
    private lateinit var cameraGazeEngine: CameraGazeEngine
    private lateinit var sessionEngine: CptSessionEngine
    private lateinit var storage: SessionStorage
    private lateinit var profileStorage: ProfileStorage
    private lateinit var gameStats: GameStatsStorage
    private lateinit var ttsHelper: TurkishTtsHelper
    private lateinit var adhdStorage: AdhdSuiteStorage
    private lateinit var ambientMixer: AmbientSoundMixer

    private var activeScreenForKey: AppScreen = AppScreen.HOME
    private var usedKeyboardInSession = false
    private var usedTouchInSession = false
    private var cameraPermissionCallback: ((Boolean) -> Unit)? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionCallback?.invoke(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioEngine = DistractorAudioEngine(this, lifecycleScope)
        imuEngine = SensorTelemetryEngine(this)
        cameraGazeEngine = CameraGazeEngine(this)
        sessionEngine = CptSessionEngine(lifecycleScope, audioEngine, imuEngine)
        storage = SessionStorage(this)
        profileStorage = ProfileStorage(this)
        gameStats = GameStatsStorage(this)
        ttsHelper = TurkishTtsHelper(this)
        adhdStorage = AdhdSuiteStorage(this)
        ambientMixer = AmbientSoundMixer(this)
        audioEngine.distractorVolume = storage.getDistractorVolume()
        audioEngine.vibrationEnabled = storage.isVibrationEnabled()

        setContent {
            OdakCptTheme {
                var screen by remember { mutableStateOf(AppScreen.SPLASH) }
                val uiScope = rememberCoroutineScope()
                var pendingUpdate by remember { mutableStateOf<UpdateReleaseInfo?>(null) }
                var updateProgress by remember { mutableIntStateOf(-1) }
                LaunchedEffect(Unit) {
                    val res = GitHubUpdateChecker.checkForUpdate(this@MainActivity, ignoreSkipped = false)
                    if (res is UpdateCheckResult.Available) pendingUpdate = res.info
                }
                var participantName by remember { mutableStateOf("") }
                var participantAgeText by remember { mutableStateOf("12") }
                var participantGender by remember { mutableStateOf(ParticipantGender.UNSPECIFIED) }
                var participantBirthDate by remember { mutableStateOf("") }
                var currentTargetSymbol by remember {
                    mutableStateOf(CptProtocolGenerator.pickNextTargetSymbol(storage.getLastTargetSymbolName()))
                }
                var selectedForm by remember { mutableStateOf(AgeForm.CHILD_6_12) }
                var consentAccepted by remember { mutableStateOf(false) }
                var preContext by remember { mutableStateOf(PreSessionContext()) }
                var currentReport by remember { mutableStateOf<SessionReport?>(null) }
                var historyItems by remember { mutableStateOf(storage.listSummaries()) }
                var savedProfiles by remember { mutableStateOf(profileStorage.listProfiles()) }
                var colorblindSafeMode by remember { mutableStateOf(storage.isColorblindSafeMode()) }
                var distractorVolume by remember { mutableFloatStateOf(storage.getDistractorVolume()) }
                var vibrationEnabled by remember { mutableStateOf(storage.isVibrationEnabled()) }
                var ttsEnabled by remember { mutableStateOf(storage.isTtsEnabled()) }
                var largeTextMode by remember { mutableStateOf(storage.isLargeTextMode()) }
                var focusLockEnabled by remember { mutableStateOf(storage.isFocusLockEnabled()) }
                var gameDistractorsEnabled by remember { mutableStateOf(false) }
                val liveState by sessionEngine.uiState.collectAsState()

                BackHandler(enabled = screen != AppScreen.TODAY && screen != AppScreen.SPLASH) {
                    when (screen) {
                        AppScreen.TEST, AppScreen.PRACTICE -> {
                            if (screen == AppScreen.TEST && focusLockEnabled) {
                                Toast.makeText(this@MainActivity, "Odak Kilidi aktif! Çıkmak için ekrandaki Çıkış düğmesini kullanın.", Toast.LENGTH_SHORT).show()
                                return@BackHandler
                            }
                            sessionEngine.stopSession()
                            imuEngine.stop()
                            cameraGazeEngine.stop()
                            applySafeMediaDndIfPermitted(false)
                            screen = if (screen == AppScreen.PRACTICE) AppScreen.CALIBRATION else AppScreen.HOME
                        }
                        AppScreen.REPORT -> screen = AppScreen.HOME
                        AppScreen.TRENDS -> screen = AppScreen.HISTORY
                        else -> screen = AppScreen.HOME
                    }
                }

                LaunchedEffect(screen) {
                    activeScreenForKey = screen
                    val isImmersive = screen == AppScreen.TEST || screen == AppScreen.PRACTICE
                    setImmersiveMode(isImmersive)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StudioBlack)
                        .safeDrawingPadding(),
                    color = StudioBlack
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (screen) {
                        AppScreen.SPLASH -> SplashScreen(onFinished = { screen = AppScreen.TODAY })

                        AppScreen.TODAY -> AdhdTodayScreen(
                            storage = adhdStorage,
                            onOpenFocusZone = { screen = AppScreen.FOCUS },
                            onOpenTest = { screen = AppScreen.HOME }
                        )

                        AppScreen.FOCUS -> FocusZoneScreen(
                            mixer = ambientMixer,
                            adhdStorage = adhdStorage
                        )

                        AppScreen.HOME -> HomeScreen(
                            participantName = participantName,
                            onNameChange = { participantName = it },
                            participantAgeText = participantAgeText,
                            onAgeChange = { participantAgeText = it },
                            participantGender = participantGender,
                            onGenderChange = { participantGender = it },
                            participantBirthDate = participantBirthDate,
                            onBirthDateChange = { newDob, computedAge ->
                                participantBirthDate = newDob
                                if (computedAge != null && computedAge in 1..120) {
                                    participantAgeText = computedAge.toString()
                                    if (selectedForm != AgeForm.QUICK_SCREENING) {
                                        selectedForm = if (computedAge <= 12) AgeForm.CHILD_6_12 else AgeForm.ADULT_13_PLUS
                                    }
                                }
                            },
                            selectedForm = selectedForm,
                            onFormSelect = { selectedForm = it },
                            consentAccepted = consentAccepted,
                            onConsentChange = { consentAccepted = it },
                            onGoCalibration = { screen = AppScreen.CALIBRATION },
                            onOpenGames = { screen = AppScreen.GAMES_GATE },
                            onOpenLab = { screen = AppScreen.DISTRACTOR_LAB },
                            onOpenHistory = {
                                historyItems = storage.listSummaries()
                                screen = AppScreen.HISTORY
                            },
                            savedProfiles = savedProfiles,
                            onSelectProfile = { p ->
                                participantName = p.name
                                participantGender = p.gender
                                participantBirthDate = p.birthDate
                                participantAgeText = p.age.toString()
                                if (selectedForm != AgeForm.QUICK_SCREENING) {
                                    selectedForm = if (p.age <= 12) AgeForm.CHILD_6_12 else AgeForm.ADULT_13_PLUS
                                }
                            },
                            onSaveCurrentProfile = {
                                val age = participantAgeText.toIntOrNull() ?: 12
                                profileStorage.saveProfile(
                                    ParticipantProfile(
                                        name = participantName,
                                        gender = participantGender,
                                        birthDate = participantBirthDate,
                                        age = age
                                    )
                                )
                                savedProfiles = profileStorage.listProfiles()
                            },
                            onDeleteProfile = { id ->
                                profileStorage.deleteProfile(id)
                                savedProfiles = profileStorage.listProfiles()
                            },
                            colorblindSafeMode = colorblindSafeMode,
                            onToggleColorblind = { enabled ->
                                colorblindSafeMode = enabled
                                storage.setColorblindSafeMode(enabled)
                            },
                            onOpenPrivacy = { screen = AppScreen.PRIVACY },
                            onOpenOtherApps = { screen = AppScreen.OTHER_APPS }
                        )

                        AppScreen.CALIBRATION -> CalibrationScreen(
                            selectedForm = selectedForm,
                            targetSymbol = currentTargetSymbol,
                            onChangeTargetSymbol = {
                                currentTargetSymbol = CptProtocolGenerator.cycleNextTargetSymbol(currentTargetSymbol)
                            },
                            preContext = preContext,
                            bluetoothDetected = isBluetoothAudioConnected(),
                            refreshRateHz = getCurrentRefreshRate(),
                            onContextChange = { preContext = it },
                            onRequestCamera = { enable ->
                                if (!enable) {
                                    preContext = preContext.copy(cameraTrackingEnabled = false)
                                } else if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    preContext = preContext.copy(cameraTrackingEnabled = true)
                                } else {
                                    cameraPermissionCallback = { granted ->
                                        preContext = preContext.copy(cameraTrackingEnabled = granted)
                                    }
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            onOpenDndSettings = { openDndPolicySettings() },
                            distractorVolume = distractorVolume,
                            onVolumeChange = { v ->
                                distractorVolume = v
                                audioEngine.distractorVolume = v
                                storage.setDistractorVolume(v)
                            },
                            vibrationEnabled = vibrationEnabled,
                            onToggleVibration = { en ->
                                vibrationEnabled = en
                                audioEngine.vibrationEnabled = en
                                storage.setVibrationEnabled(en)
                            },
                            ttsEnabled = ttsEnabled,
                            onToggleTts = { en ->
                                ttsEnabled = en
                                storage.setTtsEnabled(en)
                            },
                            focusLockEnabled = focusLockEnabled,
                            onToggleFocusLock = { en ->
                                focusLockEnabled = en
                                storage.setFocusLockEnabled(en)
                            },
                            onTestSound = { audioEngine.playAgeMatchedRandom(selectedForm.isChildPack) },
                            onStartPractice = {
                                if (ttsEnabled) {
                                    ttsHelper.speak("Alıştırma başlıyor. Yalnızca ${currentTargetSymbol.displayName} gördüğünüzde dokunun.")
                                }
                                screen = AppScreen.PRACTICE
                                sessionEngine.startSession(
                                    trials = CptProtocolGenerator.generatePracticeProtocol(currentTargetSymbol),
                                    isChildPack = selectedForm.isChildPack,
                                    isPractice = true,
                                    targetSymbol = currentTargetSymbol
                                ) { _, _ -> screen = AppScreen.CALIBRATION }
                            },
                            onStartRealTest = {
                                val age = participantAgeText.toIntOrNull() ?: 12
                                val testTargetSymbol = currentTargetSymbol
                                storage.setLastTargetSymbolName(testTargetSymbol.name)
                                val trials = CptProtocolGenerator.generateProtocol(
                                    ageForm = selectedForm,
                                    targetSymbol = testTargetSymbol
                                )
                                usedKeyboardInSession = false
                                usedTouchInSession = false
                                applySafeMediaDndIfPermitted(true)
                                if (preContext.imuTrackingEnabled) imuEngine.start(preContext.mountMode)
                                if (preContext.cameraTrackingEnabled) cameraGazeEngine.start(this@MainActivity)

                                if (ttsEnabled) {
                                    ttsHelper.speak("Test başlıyor. Yalnızca ${testTargetSymbol.displayName} gördüğünüzde dokunun.")
                                }
                                screen = AppScreen.TEST
                                sessionEngine.startSession(
                                    trials = trials,
                                    isChildPack = selectedForm.isChildPack,
                                    isPractice = false,
                                    targetSymbol = testTargetSymbol
                                ) { records, durSec ->
                                    imuEngine.stop()
                                    cameraGazeEngine.stop()
                                    applySafeMediaDndIfPermitted(false)

                                    val (camTotal, camOff, camTurns) = cameraGazeEngine.getSummary()
                                    val (restless, skew, revMin) = imuEngine.buildMetrics()
                                    val sensorSum = SensorSummary(
                                        cameraEnabled = preContext.cameraTrackingEnabled,
                                        totalCameraFrames = camTotal,
                                        offScreenFrames = camOff,
                                        offScreenPercent = if (camTotal > 0) camOff * 100.0 / camTotal else 0.0,
                                        headTurnEvents = camTurns,
                                        imuEnabled = preContext.imuTrackingEnabled,
                                        mountMode = preContext.mountMode,
                                        motorRestlessnessIndex = restless,
                                        axisSkewnessScore = skew,
                                        directionReversalsPerMin = revMin
                                    )
                                    val modality = when {
                                        usedKeyboardInSession && usedTouchInSession -> InputModality.MIXED
                                        usedKeyboardInSession -> InputModality.EXTERNAL_KEYBOARD
                                        else -> InputModality.TOUCHSCREEN
                                    }
                                    val meta = DeviceTelemetryMeta(
                                        deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
                                        refreshRateHz = getCurrentRefreshRate(),
                                        inputModality = modality,
                                        bluetoothAudioDetected = isBluetoothAudioConnected()
                                    )
                                    val prev = storage.listSummaries()
                                    val report = CptScoringEngine.evaluateSession(
                                        participantName = participantName,
                                        participantAge = age,
                                        ageForm = selectedForm,
                                        participantGender = participantGender,
                                        participantBirthDate = participantBirthDate,
                                        targetSymbol = testTargetSymbol,
                                        trials = records,
                                        totalDurationSec = durSec,
                                        preContext = preContext,
                                        deviceMeta = meta,
                                        sensorSummary = sensorSum,
                                        previousSessions = prev
                                    )
                                    storage.saveSummary(report)
                                    historyItems = storage.listSummaries()
                                    currentReport = report
                                    // Bir sonraki test için otomatik farklı hedef simge hazırla
                                    currentTargetSymbol = CptProtocolGenerator.pickNextTargetSymbol(testTargetSymbol.name)
                                    screen = AppScreen.REPORT
                                }
                            },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.PRACTICE -> LiveTestScreen(
                            state = liveState,
                            isPractice = true,
                            onRawTouch = { uptimeMs ->
                                sessionEngine.registerResponse(uptimeMs, fromKeyboard = false, isPractice = true)
                            },
                            onAbort = {
                                sessionEngine.stopSession()
                                screen = AppScreen.CALIBRATION
                            }
                        )

                        AppScreen.TEST -> LiveTestScreen(
                            state = liveState,
                            isPractice = false,
                            onRawTouch = { uptimeMs ->
                                usedTouchInSession = true
                                sessionEngine.registerResponse(uptimeMs, fromKeyboard = false, isPractice = false)
                            },
                            onAbort = {
                                sessionEngine.stopSession()
                                imuEngine.stop()
                                cameraGazeEngine.stop()
                                applySafeMediaDndIfPermitted(false)
                                screen = AppScreen.HOME
                            }
                        )

                        AppScreen.REPORT -> currentReport?.let { rep ->
                            ReportScreen(
                                report = rep,
                                onDownloadPdf = {
                                    val savedPath = PdfReportGenerator.savePdfToDownloads(this@MainActivity, rep)
                                    Toast.makeText(this@MainActivity, "PDF Kaydedildi: $savedPath", Toast.LENGTH_LONG).show()
                                },
                                onSharePdf = {
                                    val pdf = PdfReportGenerator.generatePdf(this@MainActivity, rep)
                                    shareFile(pdf, "application/pdf", "Odak v2.0.0 Renkli PDF Raporu")
                                },
                                onShareCsv = {
                                    val csv = CsvExporter.exportTrialsCsv(this@MainActivity, rep)
                                    shareFile(csv, "text/csv", "Odak Ham Veri CSV")
                                },
                                onBackHome = { screen = AppScreen.HOME }
                            )
                        }

                        AppScreen.HISTORY -> HistoryScreen(
                            items = historyItems,
                            parentPin = storage.getParentPin(),
                            onVerifyPin = { storage.verifyParentPin(it) },
                            onOpenTrends = { screen = AppScreen.TRENDS },
                            onExportComparisonPdf = {
                                if (historyItems.size >= 2) {
                                    val saved = PdfReportGenerator.saveComparisonPdfToDownloads(
                                        this@MainActivity, historyItems[0], historyItems[1]
                                    )
                                    Toast.makeText(this@MainActivity, "Karşılaştırmalı PDF: $saved", Toast.LENGTH_LONG).show()
                                }
                            },
                            onDownloadItemPdf = { item ->
                                val saved = PdfReportGenerator.saveSummaryPdfToDownloads(this@MainActivity, item)
                                Toast.makeText(this@MainActivity, "Arşiv PDF Kaydedildi: $saved", Toast.LENGTH_LONG).show()
                            },
                            onShareItemPdf = { item ->
                                val pdf = PdfReportGenerator.generateSummaryPdf(this@MainActivity, item)
                                shareFile(pdf, "application/pdf", "Odak v2.0.0 Arşiv Raporu")
                            },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.TRENDS -> TrendsScreen(
                            items = historyItems,
                            onBack = { screen = AppScreen.HISTORY }
                        )

                        AppScreen.DISTRACTOR_LAB -> DistractorLabScreen(
                            onPlaySound = { audioEngine.playSpecific(it) },
                            onStartCustomPractice = { selectedSounds ->
                                if (selectedSounds.isNotEmpty()) {
                                    audioEngine.playFromCustomPool(selectedSounds)
                                }
                                screen = AppScreen.PRACTICE
                                sessionEngine.startSession(
                                    trials = CptProtocolGenerator.generatePracticeProtocol(currentTargetSymbol),
                                    isChildPack = selectedForm.isChildPack,
                                    isPractice = true,
                                    targetSymbol = currentTargetSymbol
                                ) { _, _ -> screen = AppScreen.DISTRACTOR_LAB }
                            },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.GAMES_GATE -> GamesWarningGateScreen(
                            hasCompletedTest = historyItems.isNotEmpty(),
                            onGoToTest = { screen = AppScreen.CALIBRATION },
                            onProceedToGames = { screen = AppScreen.GAMES },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.GAMES -> GamesHubScreen(
                            stats = gameStats,
                            distractorsEnabled = gameDistractorsEnabled,
                            onToggleDistractors = { gameDistractorsEnabled = it },
                            onPlayDistractor = { audioEngine.playAgeMatchedRandom(selectedForm.isChildPack) },
                            onPlayFeedback = { ok -> audioEngine.playFeedbackTone(ok) },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.OTHER_APPS -> OtherAppsScreen(
                            onCheckUpdate = {
                                uiScope.launch {
                                    when (val res = GitHubUpdateChecker.checkForUpdate(this@MainActivity, ignoreSkipped = true)) {
                                        is UpdateCheckResult.Available -> pendingUpdate = res.info
                                        is UpdateCheckResult.UpToDate -> Toast.makeText(this@MainActivity, "Güncelsiniz (v${res.currentVersion})", Toast.LENGTH_SHORT).show()
                                        is UpdateCheckResult.Error -> Toast.makeText(this@MainActivity, res.message, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onBack = { screen = AppScreen.HOME }
                        )

                        AppScreen.PRIVACY -> PrivacyScreen(
                            currentPin = storage.getParentPin(),
                            largeTextMode = largeTextMode,
                            onToggleLargeText = { en ->
                                largeTextMode = en
                                storage.setLargeTextMode(en)
                            },
                            onExportBackup = {
                                val bak = BackupManager.exportBackupJson(this@MainActivity)
                                shareFile(bak, "application/json", "Odak JSON Yedek")
                            },
                            onSavePin = { storage.setParentPin(it) },
                            onWipeAll = {
                                storage.wipeAllUserDataPermanently()
                                profileStorage.wipeAll()
                                savedProfiles = emptyList()
                                gameStats.wipeAll()
                                historyItems = emptyList()
                                currentReport = null
                            },
                            onBack = { screen = AppScreen.HOME }
                        )
                    }
                    }
                    val showBottomNav = screen == AppScreen.TODAY || screen == AppScreen.FOCUS || screen == AppScreen.HOME || screen == AppScreen.GAMES_GATE || screen == AppScreen.HISTORY || screen == AppScreen.OTHER_APPS
                    
                    val upd = pendingUpdate
                    if (upd != null) {
                        AlertDialog(
                            onDismissRequest = { if (updateProgress < 0) pendingUpdate = null },
                            containerColor = StudioSurface,
                            title = { Text("Yeni Sürüm: ${upd.versionTag}", color = StudioWhite, fontWeight = FontWeight.Black) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(upd.notes.take(450), color = StudioSilver, fontSize = 12.sp)
                                    if (updateProgress in 0..100) {
                                        LinearProgressIndicator(
                                            progress = { updateProgress / 100f },
                                            modifier = Modifier.fillMaxWidth(),
                                            color = StudioWhite,
                                            trackColor = StudioSurfaceAlt
                                        )
                                        Text("İndiriliyor: %$updateProgress", color = StudioMuted, fontSize = 11.sp)
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    enabled = updateProgress < 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack),
                                    onClick = {
                                        if (upd.apkDownloadUrl.isNullOrBlank()) {
                                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(upd.releasePageUrl))
                                            startActivity(intent)
                                            pendingUpdate = null
                                        } else {
                                            updateProgress = 0
                                            uiScope.launch {
                                                val res = GitHubUpdateChecker.downloadAndVerifyApk(
                                                    this@MainActivity, upd
                                                ) { pct -> updateProgress = pct }
                                                updateProgress = -1
                                                res.onSuccess { apk ->
                                                    val ok = GitHubUpdateChecker.launchApkInstaller(this@MainActivity, apk)
                                                    if (!ok) Toast.makeText(this@MainActivity, "Kurulum başlatılamadı.", Toast.LENGTH_LONG).show()
                                                    pendingUpdate = null
                                                }.onFailure { err ->
                                                    Toast.makeText(this@MainActivity, "İndirme hatası: ${err.message}", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    }
                                ) { Text(if (upd.apkDownloadUrl.isNullOrBlank()) "GitHub'da Aç" else "İndir ve Kur") }
                            },
                            dismissButton = {
                                Row {
                                    TextButton(enabled = updateProgress < 0, onClick = {
                                        GitHubUpdateChecker.skipTag(this@MainActivity, upd.versionTag)
                                        pendingUpdate = null
                                    }) { Text("Atla", color = StudioMuted) }
                                    TextButton(enabled = updateProgress < 0, onClick = { pendingUpdate = null }) {
                                        Text("Sonra", color = StudioSilver)
                                    }
                                }
                            }
                        )
                    }

                    if (showBottomNav) {
                        StudioBottomNavBarV1(
                            currentScreen = screen,
                            onSelect = { target ->
                                if (target == AppScreen.HISTORY) historyItems = storage.listSummaries()
                                screen = target
                            }
                        )
                    }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sessionEngine.stopSession()
        imuEngine.stop()
        cameraGazeEngine.stop()
        audioEngine.release()
        ttsHelper.release()
        ambientMixer.release()
    }

    private fun setImmersiveMode(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun getCurrentRefreshRate(): Float {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display?.refreshRate ?: 60f else 60f
        } catch (_: Exception) { 60f }
    }

    private fun isBluetoothAudioConnected(): Boolean {
        return try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
            }
        } catch (_: Exception) { false }
    }

    private fun openDndPolicySettings() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        } catch (e: Exception) { AppLog.w("MainActivity", "İşlem uyarısı", e) }
    }

    private fun applySafeMediaDndIfPermitted(enable: Boolean) {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!nm.isNotificationPolicyAccessGranted) return
            if (enable) {
                // Medya sesini (çeldiricileri) açık tutup bildirimleri susturan güvenli DND politikası
                val priorityCats = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    NotificationManager.Policy.PRIORITY_CATEGORY_MEDIA
                } else 0
                nm.notificationPolicy = NotificationManager.Policy(priorityCats, 0, 0)
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            } else {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
            }
        } catch (e: Exception) { AppLog.w("MainActivity", "İşlem uyarısı", e) }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SPACE && (activeScreenForKey == AppScreen.TEST || activeScreenForKey == AppScreen.PRACTICE)) {
            usedKeyboardInSession = true
            val ts = event?.eventTime ?: SystemClock.uptimeMillis()
            sessionEngine.registerResponse(ts, fromKeyboard = true, isPractice = activeScreenForKey == AppScreen.PRACTICE)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun shareFile(file: File, mime: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, chooserTitle))
    }
}

@Composable
fun StudioHeader(subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(
            painter = painterResource(id = R.drawable.studio_logo),
            contentDescription = "Salyasümükoğulları Studio Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, StudioBorderStrong, RoundedCornerShape(14.dp))
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("SALYASÜMÜKOĞULLARI STUDIO", color = StudioSilver, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text("ODAK v2.0.0", color = StudioWhite, fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp)
            Text(subtitle, color = StudioMuted, fontSize = 11.5.sp)
        }
    }
}

@Composable
fun HomeScreen(
    participantName: String,
    onNameChange: (String) -> Unit,
    participantAgeText: String,
    onAgeChange: (String) -> Unit,
    participantGender: ParticipantGender,
    onGenderChange: (ParticipantGender) -> Unit,
    participantBirthDate: String,
    onBirthDateChange: (String, Int?) -> Unit,
    selectedForm: AgeForm,
    onFormSelect: (AgeForm) -> Unit,
    consentAccepted: Boolean,
    onConsentChange: (Boolean) -> Unit,
    onGoCalibration: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenLab: () -> Unit,
    onOpenHistory: () -> Unit,
    savedProfiles: List<ParticipantProfile> = emptyList(),
    onSelectProfile: (ParticipantProfile) -> Unit = {},
    onSaveCurrentProfile: () -> Unit = {},
    onDeleteProfile: (String) -> Unit = {},
    colorblindSafeMode: Boolean = false,
    onToggleColorblind: (Boolean) -> Unit = {},
    onOpenPrivacy: () -> Unit,
    onOpenOtherApps: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StudioHeader("Asenkron d-CPT Dikkat Performans & Öz-Takip Stüdyosu")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val ctx = LocalContext.current
            val dobFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
            Text("KATILIMCI PROFİLİ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            OutlinedTextField(value = participantName, onValueChange = onNameChange, label = { Text("Ad Soyad veya Kod") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            // Doğum Tarihi (Elle giriş veya Takvim Seçici + Otomatik Yaş Hesabı)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rawDobDigits = participantBirthDate.filter { it.isDigit() }.take(8)
                OutlinedTextField(
                    value = rawDobDigits,
                    onValueChange = { raw ->
                        val digits = raw.filter { ch -> ch.isDigit() }.take(8)
                        val formatted = buildString {
                            for (i in digits.indices) {
                                if (i == 2 || i == 4) append('.')
                                append(digits[i])
                            }
                        }
                        val computedAge = try {
                            if (digits.length == 8) {
                                val parsed = LocalDate.parse(formatted, dobFormatter)
                                if (!parsed.isAfter(LocalDate.now())) Period.between(parsed, LocalDate.now()).years else null
                            } else null
                        } catch (_: Exception) { null }
                        onBirthDateChange(formatted, computedAge)
                    },
                    label = { Text("Doğum Tarihi") },
                    placeholder = { Text("15.05.2014") },
                    visualTransformation = DateVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val today = LocalDate.now()
                        val initial = try {
                            if (participantBirthDate.length == 10) LocalDate.parse(participantBirthDate, dobFormatter)
                            else today.minusYears((participantAgeText.toIntOrNull() ?: 12).toLong())
                        } catch (_: Exception) { today.minusYears(12) }
                        DatePickerDialog(
                            ctx,
                            { _, y, m, d ->
                                val picked = LocalDate.of(y, m + 1, d)
                                val ageYears = Period.between(picked, LocalDate.now()).years.coerceAtLeast(0)
                                onBirthDateChange(picked.format(dobFormatter), ageYears)
                            },
                            initial.year,
                            initial.monthValue - 1,
                            initial.dayOfMonth
                        ).apply {
                            datePicker.maxDate = System.currentTimeMillis()
                        }.show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Text("Tarih Seç", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            OutlinedTextField(
                value = participantAgeText,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) onAgeChange(it) },
                label = { Text("Yaş (Doğum tarihinden otomatik hesaplanır)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Cinsiyet Seçimi
            Text("CİNSİYET", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    ParticipantGender.FEMALE,
                    ParticipantGender.MALE
                ).forEach { g ->
                    val sel = participantGender == g
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (sel) StudioWhite else StudioObsidian, RoundedCornerShape(10.dp))
                            .border(1.dp, if (sel) StudioWhite else StudioBorderStrong, RoundedCornerShape(10.dp))
                            .clickable { onGenderChange(if (sel) ParticipantGender.UNSPECIFIED else g) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            g.label,
                            color = if (sel) StudioBlack else StudioSilver,
                            fontSize = 11.5.sp,
                            fontWeight = if (sel) FontWeight.Black else FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Çoklu Yerel Katılımcı Profilleri (Faz 2 - v4.9)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioObsidian, RoundedCornerShape(14.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("KAYITLI PROFİLLER (${savedProfiles.size})", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                TextButton(
                    onClick = onSaveCurrentProfile,
                    enabled = participantName.isNotBlank()
                ) { Text("+ Profili Kaydet", color = if (participantName.isNotBlank()) StudioWhite else StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            if (savedProfiles.isEmpty()) {
                Text("Aynı cihazda birden fazla kişi için ad/cinsiyet/doğum tarihini kaydedip tek tıkla değiştirebilirsiniz.", color = StudioMuted, fontSize = 10.5.sp)
            } else {
                savedProfiles.take(4).forEach { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                            .clickable { onSelectProfile(p) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text("${p.age} yaş • ${p.gender.label}" + (if (p.birthDate.isNotBlank()) " • ${p.birthDate}" else ""), color = StudioMuted, fontSize = 10.sp)
                        }
                        Text("Sil", color = StudioSilver, fontSize = 10.5.sp, modifier = Modifier.clickable { onDeleteProfile(p.id) }.padding(6.dp))
                    }
                }
            }
        }

        // Erişilebilirlik: Yüksek Kontrast / Renk Körlüğü Dostu Görünüm (Faz 3 - v5.0)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioObsidian, RoundedCornerShape(12.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Yüksek Kontrast / Renk Körlüğü Modu", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Şekil ve etiket destekli erişilebilir görünüm", color = StudioMuted, fontSize = 10.sp)
            }
            Switch(checked = colorblindSafeMode, onCheckedChange = onToggleColorblind)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PROTOKOL SEÇİMİ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            AgeForm.entries.forEach { form ->
                val sel = form == selectedForm
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (sel) StudioWhite else StudioSurface, RoundedCornerShape(14.dp))
                        .border(1.dp, if (sel) StudioWhite else StudioBorder, RoundedCornerShape(14.dp))
                        .clickable { onFormSelect(form) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(form.label, color = if (sel) StudioBlack else StudioWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(form.subtitle, color = if (sel) Color(0xFF3F3F46) else StudioMuted, fontSize = 11.sp)
                    }
                    Text(if (sel) "SEÇİLİ" else "→", color = if (sel) StudioBlack else StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioObsidian, RoundedCornerShape(12.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .clickable { onConsentChange(!consentAccepted) }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = consentAccepted, onCheckedChange = onConsentChange)
            Spacer(Modifier.width(6.dp))
            Text(
                "Verilerin yalnızca bu cihazda (KVKK uyumlu, sıfır bulut) saklandığını ve Odak'ın tek başına tıbbi DEHB tanısı koymadığını onaylıyorum.",
                color = StudioSilver,
                fontSize = 11.sp
            )
        }

        OutlinedButton(
            onClick = onOpenGames,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("ODAK ANTRENMANI (6 OYUN)", color = StudioWhite, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
        }

        Button(
            onClick = onGoCalibration,
            enabled = consentAccepted,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
        ) {
            Text("KALİBRASYON & HAZIRLIĞA GEÇ", fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onOpenLab, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Çeldiriciler", color = StudioWhite, fontSize = 11.5.sp)
            }
            OutlinedButton(onClick = onOpenHistory, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Arşiv", color = StudioWhite, fontSize = 11.5.sp)
            }
            OutlinedButton(onClick = onOpenPrivacy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Yasal / KVKK", color = StudioWhite, fontSize = 11.sp)
            }
        }
        OutlinedButton(
            onClick = onOpenOtherApps,
            modifier = Modifier.fillMaxWidth().height(44.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("DİĞER UYGULAMALARIM • SALYASÜMÜKOĞULLARI STUDIO", color = StudioWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrationScreen(
    selectedForm: AgeForm,
    targetSymbol: StimulusSymbol,
    onChangeTargetSymbol: () -> Unit,
    preContext: PreSessionContext,
    bluetoothDetected: Boolean,
    refreshRateHz: Float,
    onContextChange: (PreSessionContext) -> Unit,
    onRequestCamera: (Boolean) -> Unit,
    onOpenDndSettings: () -> Unit,
    distractorVolume: Float = 0.92f,
    onVolumeChange: (Float) -> Unit = {},
    vibrationEnabled: Boolean = true,
    onToggleVibration: (Boolean) -> Unit = {},
    ttsEnabled: Boolean = true,
    onToggleTts: (Boolean) -> Unit = {},
    focusLockEnabled: Boolean = false,
    onToggleFocusLock: (Boolean) -> Unit = {},
    onTestSound: () -> Unit,
    onStartPractice: () -> Unit,
    onStartRealTest: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KALİBRASYON & DURUM GÜNLÜĞÜ", color = StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            TextButton(onClick = onBack) { Text("Geri", color = StudioWhite) }
        }

        StimulusCardView(symbol = targetSymbol, cardSize = 156.dp)
        Text(
            "Bu testin hedef simgesi: ${targetSymbol.displayName.uppercase()}",
            color = StudioWhite,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "Yalnızca bu simge göründüğünde BİR KEZ dokunun. Her testte farklı simge seçilir.",
            color = StudioSilver,
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center
        )
        OutlinedButton(
            onClick = onChangeTargetSymbol,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text("Farklı Hedef Simge Seç", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        }

        if (bluetoothDetected) {
            Box(
                modifier = Modifier.fillMaxWidth().background(StudioSurfaceAlt, RoundedCornerShape(10.dp)).border(1.dp, StudioWhite, RoundedCornerShape(10.dp)).padding(10.dp)
            ) {
                Text("Uyarı: Bluetooth ses cihazı bağlı. Ses gecikmesini azaltmak için kablolu kulaklık veya hoparlör önerilir.", color = StudioWhite, fontSize = 11.5.sp)
            }
        }

        // Test Öncesi Durum Günlüğü
        Column(
            modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("TEST ÖNCESİ DURUM • Ekran: ${refreshRateHz.toInt()} Hz", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SleepQuality.entries.forEach { sq ->
                    val sel = preContext.sleepQuality == sq
                    FilterChip(
                        selected = sel,
                        onClick = { onContextChange(preContext.copy(sleepQuality = sq)) },
                        label = { Text("Uyku: ${sq.label}", fontSize = 10.5.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                MountMode.entries.forEach { mm ->
                    val sel = preContext.mountMode == mm
                    FilterChip(
                        selected = sel,
                        onClick = { onContextChange(preContext.copy(mountMode = mm)) },
                        label = { Text(mm.label, fontSize = 10.5.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("İvmeölçer Motor Huzursuzluk (50 Hz)", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Dokunma darbesi maskeli cihaz içi ölçüm", color = StudioMuted, fontSize = 10.5.sp)
                }
                Switch(checked = preContext.imuTrackingEnabled, onCheckedChange = { onContextChange(preContext.copy(imuTrackingEnabled = it)) })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ön Kamera Baş-Dönüşü İzleme (İsteğe Bağlı)", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Sıfır video kaydı • ML Kit cihaz içi açı takibi", color = StudioMuted, fontSize = 10.5.sp)
                }
                Switch(checked = preContext.cameraTrackingEnabled, onCheckedChange = onRequestCamera)
            }
        }

        // v5.6 Ses Seviyesi, Titreşim, Sesli Yönerge & Odak Kilidi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(14.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("SES ŞİDDETİ: %${(distractorVolume * 100).toInt()}", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Slider(value = distractorVolume, onValueChange = onVolumeChange, valueRange = 0f..1f)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Titreşim Uyarısı", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = vibrationEnabled, onCheckedChange = onToggleVibration)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Türkçe Sesli Yönerge (TTS)", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = ttsEnabled, onCheckedChange = onToggleTts)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Odak Kilidi (Yanlış Çıkışı Önle)", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = focusLockEnabled, onCheckedChange = onToggleFocusLock)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTestSound, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Ses Testi", color = StudioWhite, fontSize = 11.5.sp)
            }
            OutlinedButton(onClick = onOpenDndSettings, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Odak/DND", color = StudioWhite, fontSize = 11.5.sp)
            }
            OutlinedButton(onClick = onStartPractice, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Alıştırma", color = StudioWhite, fontSize = 11.5.sp)
            }
        }

        Button(
            onClick = onStartRealTest,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
        ) {
            Text("TESTİ BAŞLAT (${selectedForm.label})", fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LiveTestScreen(
    state: LiveTestUiState,
    isPractice: Boolean,
    onRawTouch: (Long) -> Unit,
    onAbort: () -> Unit
) {
    var confirmExit by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .pointerInteropFilter { motionEvent ->
                if (motionEvent.action == MotionEvent.ACTION_DOWN && state.countdownNumber == 0 && !confirmExit) {
                    // Doğrudan donanım uptimeMillis zaman damgası (sıfır gesture-slop gecikmesi)
                    onRawTouch(motionEvent.eventTime)
                    true
                } else false
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { state.progressFraction },
                    modifier = Modifier.weight(1f).height(2.dp),
                    color = StudioWhite.copy(alpha = 0.85f),
                    trackColor = StudioSurfaceAlt
                )
                TextButton(onClick = { confirmExit = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("×", color = StudioMuted, fontSize = 18.sp, fontWeight = FontWeight.Light)
                }
            }
        }

        VisualDistractorLayer(distractors = state.activeDistractors)

        Box(modifier = Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
            if (state.countdownNumber > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .background(StudioSurface, RoundedCornerShape(24.dp))
                        .border(1.5.dp, StudioBorderStrong, RoundedCornerShape(24.dp))
                        .padding(horizontal = 28.dp, vertical = 26.dp)
                ) {
                    Text(
                        if (isPractice) "ALIŞTIRMA BAŞLIYOR" else "TEST BAŞLIYOR",
                        color = StudioMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        state.countdownLabel.ifBlank { "${state.countdownNumber}" },
                        color = StudioWhite,
                        fontSize = if (state.countdownLabel.length > 2) 48.sp else 78.sp,
                        fontWeight = FontWeight.Black
                    )
                    StimulusCardView(symbol = state.targetSymbol, cardSize = 128.dp)
                    Text(
                        "YALNIZCA ${state.targetSymbol.displayName.uppercase()} GÖRDÜĞÜNÜZDE DOKUNUN",
                        color = StudioWhite,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Diğer tüm şekillerde ekrana dokunmadan bekleyin.",
                        color = StudioSilver,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (state.showingStimulus && state.currentSymbol != null) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val dynamicSize = (minOf(maxWidth, maxHeight) * 0.62f).coerceIn(168.dp, 280.dp)
                    StimulusCardView(symbol = state.currentSymbol, cardSize = dynamicSize)
                }
            } else {
                Box(
                    modifier = Modifier.size(204.dp).border(1.dp, StudioBorder, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(6.dp).background(StudioBorderStrong, RoundedCornerShape(50)))
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state.feedbackFlash?.let { msg ->
                Text(
                    msg, color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp,
                    modifier = Modifier.background(StudioSurfaceAlt, RoundedCornerShape(8.dp)).border(1.dp, StudioBorderStrong, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            Text("SALYASÜMÜKOĞULLARI STUDIO • ODAK v2.0.0", color = StudioBorderStrong, fontSize = 9.5.sp, letterSpacing = 1.6.sp)
        }

        if (confirmExit) {
            AlertDialog(
                onDismissRequest = { confirmExit = false },
                containerColor = StudioSurface,
                title = { Text("Testi sonlandırmak istiyor musunuz?", color = StudioWhite) },
                text = { Text("Tamamlanmamış oturum kaydedilmez.", color = StudioSilver) },
                confirmButton = {
                    Button(onClick = { confirmExit = false; onAbort() }, colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)) { Text("Evet, Çık") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmExit = false }) { Text("Devam Et", color = StudioSilver) }
                }
            )
        }
    }
}

@Composable
fun DistractorLabScreen(
    onPlaySound: (AudioDistractorType) -> Unit,
    onStartCustomPractice: (List<AudioDistractorType>) -> Unit = {},
    onBack: () -> Unit
) {
    val selectedPool = remember { mutableStateListOf<AudioDistractorType>() }
    var previewVisual by remember { mutableStateOf<ActiveVisualDistractor?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ÇELDİRİCİ STÜDYOSU", color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                TextButton(onClick = onBack) { Text("Geri", color = StudioWhite) }
            }
            Text("20 stüdyo kalitesinde 44.1 kHz ses ve birebir ses-eşleşmeli 16 renkli 60 FPS görsel çeldirici (Çocuk & Yetişkin paketleri).", color = StudioMuted, fontSize = 11.5.sp)

            Button(
                onClick = { onStartCustomPractice(selectedPool.toList()) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) {
                Text(
                    if (selectedPool.isEmpty()) "ÖZEL ANTRENMAN TESTİ BAŞLAT" else "SEÇİLİ (${selectedPool.size}) İLE ÖZEL ANTRENMAN",
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }
            Text("İŞİTSEL ÇELDİRİCİLER (12 KLİP — Önizle / Listeye Ekle)", color = StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            AudioDistractorType.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { sound ->
                        OutlinedButton(onClick = { onPlaySound(sound) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text(sound.label, color = StudioWhite, fontSize = 10.5.sp, maxLines = 1)
                        }
                    }
                }
            }

            Text("GÖRSEL ÇELDİRİCİLER (16 RENKLİ ANİMASYON)", color = StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            VisualDistractorType.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { vis ->
                        OutlinedButton(
                            onClick = {
                                onPlaySound(vis.pairedAudio())
                                previewVisual = ActiveVisualDistractor(
                                    id = System.currentTimeMillis().toInt(),
                                    type = vis,
                                    zone = 0,
                                    startEpochMs = System.currentTimeMillis(),
                                    durationMs = 1500L,
                                    messageText = "Yeni Mesaj: Şimdi bak!",
                                    scaleFactor = (0.75f + (System.currentTimeMillis() % 7) * 0.12f)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(vis.label, color = StudioWhite, fontSize = 10.5.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
        previewVisual?.let { VisualDistractorLayer(distractors = listOf(it)) }
    }
}

@Composable
fun ReportScreen(
    report: SessionReport,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit,
    onBackHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("SALYASÜMÜKOĞULLARI STUDIO • RAPOR #${report.sessionId}", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Text(report.participantName, color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
        val dobInfo = if (report.participantBirthDate.isNotBlank()) " • Doğum: ${report.participantBirthDate}" else ""
        Text(
            "${report.participantAge} yaş • ${report.participantGender.label}$dobInfo • Hedef: ${report.targetSymbol.displayName}",
            color = StudioMuted,
            fontSize = 11.5.sp
        )
        Text("${report.validity.statusLabel} • d'=${String.format(Locale.US, "%.2f", report.sdt.dPrime)} • Ort RT: ${report.meanReactionTimeMs.toInt()} ms", color = StudioSilver, fontSize = 12.sp)

        listOf(report.attention, report.timeliness, report.impulsivity, report.hyperactivity).forEach { idx ->
            Row(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(idx.name.uppercase(Locale("tr", "TR")), color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Text("${idx.level.badgeCode} • Şiddet: ${idx.severity.code}", color = StudioMuted, fontSize = 11.sp)
                }
                Text("%${String.format(Locale.US, "%.1f", idx.scorePercent)}", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp)
        ) {
            Text("1–8. AŞAMA DİKKAT EĞRİSİ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                val pts = report.stageMetrics.map { it.attentionPercent.toFloat().coerceIn(0f, 100f) }
                if (pts.size > 1) {
                    val path = Path()
                    pts.forEachIndexed { i, v ->
                        val x = (i.toFloat() / (pts.size - 1)) * size.width
                        val y = size.height - (v / 100f) * size.height
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(StudioWhite, 5f, Offset(x, y))
                    }
                    drawPath(path, StudioWhite, style = Stroke(width = 3.5f))
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("KLİNİK GÖZLEM & SENSÖR ÖZETİ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            report.clinicalNotes.forEach { note -> Text("— $note", color = StudioSilver, fontSize = 11.5.sp) }
        }

        Button(
            onClick = onDownloadPdf,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
        ) {
            Text("PDF'Yİ TELEFONA İNDİR (İNDİRİLENLER)", fontWeight = FontWeight.Black)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onSharePdf, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                Text("PDF Paylaş", color = StudioWhite, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onShareCsv, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                Text("CSV Ham Veri", color = StudioWhite, fontWeight = FontWeight.Bold)
            }
        }
        TextButton(onClick = onBackHome, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Ana Ekrana Dön", color = StudioMuted) }
    }
}

@Composable
fun HistoryScreen(items: List<SavedSessionItem>, parentPin: String?, onVerifyPin: (String) -> Boolean = { true }, onOpenTrends: () -> Unit = {}, onExportComparisonPdf: () -> Unit = {}, onDownloadItemPdf: (SavedSessionItem) -> Unit = {}, onShareItemPdf: (SavedSessionItem) -> Unit = {}, onBack: () -> Unit) {
    var unlocked by remember { mutableStateOf(parentPin.isNullOrBlank()) }
    var pinInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("RAPOR ARŞİVİ", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (unlocked && items.isNotEmpty()) {
                    TextButton(onClick = onOpenTrends) { Text("Gelişim Grafiği", color = StudioWhite, fontWeight = FontWeight.Bold) }
                }
                TextButton(onClick = onBack) { Text("Geri", color = StudioSilver) }
            }
        }
        if (!unlocked) {
            Text("Ebeveyn / Uzman PIN kilidi aktif. Arşivi görmek için 4 haneli PIN girin:", color = StudioSilver, fontSize = 12.sp)
            OutlinedTextField(value = pinInput, onValueChange = { if (it.length <= 4) pinInput = it }, label = { Text("4 Haneli PIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { if (onVerifyPin(pinInput)) unlocked = true },
                colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
            ) { Text("Kilidi Aç") }
        } else if (items.isEmpty()) {
            Text("Henüz kaydedilmiş oturum yok.", color = StudioMuted)
        } else {
            if (items.size >= 2) {
            OutlinedButton(
                onClick = onExportComparisonPdf,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Son 2 Testi Karşılaştırmalı PDF İndir", color = StudioWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        items.forEach { item ->
                Column(modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp)).padding(14.dp)) {
                    Text("${item.participantName} • #${item.sessionId}", color = StudioWhite, fontWeight = FontWeight.Bold)
                    Text(
                        "${item.participantAge} yaş • ${item.participantGenderLabel}" +
                            (if (item.participantBirthDate.isNotBlank()) " • Doğum: ${item.participantBirthDate}" else "") +
                            " • Hedef: ${item.targetSymbolLabel}",
                        color = StudioMuted,
                        fontSize = 10.5.sp
                    )
                    Text(
                        "Dikkat %${String.format(Locale.US, "%.1f", item.attention)} • d'=${String.format(Locale.US, "%.2f", item.dPrime)} • RT ${item.meanRtMs.toInt()} ms",
                        color = StudioMuted, fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onDownloadItemPdf(item) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) { Text("PDF İndir", color = StudioWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        TextButton(
                            onClick = { onShareItemPdf(item) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) { Text("Paylaş", color = StudioSilver, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyScreen(
    currentPin: String?,
    largeTextMode: Boolean = false,
    onToggleLargeText: (Boolean) -> Unit = {},
    onExportBackup: () -> Unit = {},
    onSavePin: (String?) -> Unit,
    onWipeAll: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pinText by remember { mutableStateOf(currentPin ?: "") }
    var wipedMsg by remember { mutableStateOf(false) }
    val tabs = listOf("KVKK", "Lisans/EULA", "Sorumluluk", "Haklar")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.studio_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp))
                )
                Column {
                    Text("YASAL, LİSANS & KVKK", color = StudioWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("© 2026 Salyasümükoğulları Studio", color = StudioMuted, fontSize = 10.sp)
                }
            }
            TextButton(onClick = onBack) { Text("Geri", color = StudioWhite) }
        }

        // Sekme çubuğu
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tabs.forEachIndexed { idx, title ->
                val active = selectedTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) StudioWhite else StudioSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, if (active) StudioWhite else StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { selectedTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(title, color = if (active) StudioBlack else StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        when (selectedTab) {
            0 -> {
                Column(
                    modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("KVKK 6698 & GDPR AYDINLATMA ÖZETİ", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    Text("• %100 cihaz içi (çevrimdışı) depolama: Hiçbir test sonucu, ad, doğum tarihi, kamera görüntüsü veya ses kaydı uzak sunuculara gönderilmez.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Ön kamera (isteğe bağlı) yalnızca anlık baş-dönüşü takibi yapar; görüntü kaydedilmez.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Reklam, analiz takipçisi veya üçüncü taraf veri satışı yoktur.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Ebeveyn PIN kodu tuzlu SHA-256 özeti olarak korunur.", color = StudioSilver, fontSize = 11.5.sp)
                }
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinText = it },
                    label = { Text("Ebeveyn / Uzman Arşiv PIN'i (Boş = Kapalı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSavePin(pinText.ifBlank { null }) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
                ) { Text("PIN Ayarını Kaydet", fontWeight = FontWeight.Bold) }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Büyük Yazı / Erişilebilirlik Modu", color = StudioSilver, fontSize = 12.sp)
                    Switch(checked = largeTextMode, onCheckedChange = onToggleLargeText)
                }
                OutlinedButton(
                    onClick = onExportBackup,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("YEDEK DIŞA AKTAR (.JSON)", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
                OutlinedButton(
                    onClick = { onWipeAll(); wipedMsg = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("TÜM VERİLERİ VE RAPORLARI KALICI SİL", color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                }
                if (wipedMsg) {
                    Text("Tüm yerel oturum kayıtları, profiller ve PDF/CSV raporları kalıcı olarak silindi.", color = StudioSilver, fontSize = 11.5.sp)
                }
            }
            1 -> Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("TESCİLLİ LİSANS & EULA (TÜM HAKLARI SAKLIDIR)", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text("• Odak yazılımı, kaynak kodu, logosu, ses sentezleri ve arayüzleri Salyasümükoğulları Studio'nun münhasır fikri mülkiyetindedir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Yalnızca kişisel, ticari olmayan eğitim ve kendini takip amaçlı kullanım izni verilir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Yazılı izin olmaksızın kopyalama, yeniden dağıtım, ticari satış, alt lisanslama veya tersine mühendislik (reverse engineering) yasaktır.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Uygulanacak hukuk: Türkiye Cumhuriyeti Hukuku. Tam metin depo içindeki LICENSE ve TERMS_OF_USE.md dosyalarındadır.", color = StudioMuted, fontSize = 11.sp)
            }
            2 -> Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("TIBBİ TANI & SORUMLULUK REDDİ", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text("• Odak TIBBİ BİR CİHAZ DEĞİLDİR ve DEHB dahil hiçbir tıbbi/psikolojik tanı koymaz veya tedavi etmez.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Skorlar, Z-değeri tahminleri ve yaş/cinsiyet referans notları yalnızca bilgilendirme ve gözlem amaçlıdır.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Yazılım 'OLDUĞU GİBİ' (AS IS) sunulur. Doğrudan veya dolaylı zararlardan geliştirici sorumlu tutulamaz.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Işığa duyarlılık, baş dönmesi veya göz yorgunluğu hissederseniz testi derhal sonlandırın. 18 yaş altı kullanımında ebeveyn gözetimi önerilir.", color = StudioMuted, fontSize = 11.sp)
            }
            else -> Column(
                modifier = Modifier.fillMaxWidth().background(StudioSurface, RoundedCornerShape(14.dp)).border(1.dp, StudioBorder, RoundedCornerShape(14.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("MARKA BAĞIMSIZLIĞI & AÇIK KAYNAK BİLDİRİMLERİ", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text("• Odak; MOXO®, Conners CPT® veya başka bir ticari klinik test markasıyla ilişkili değildir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• AndroidX / Jetpack Compose / Kotlin / Coroutines: Apache License 2.0", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Google ML Kit Face Detection: Google APIs / ML Kit Terms", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Sürüm: v2.0.0 • Geliştirici: Salyasümükoğulları Studio (github.com/m4nyax)", color = StudioMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun GamesWarningGateScreen(
    hasCompletedTest: Boolean,
    onGoToTest: () -> Unit,
    onProceedToGames: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("ODAK EGZERSİZ ALANI", color = StudioWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("Ayrı Modül • Testten Bağımsız Bölüm", color = StudioMuted, fontSize = 11.sp)
            }
            TextButton(onClick = onBack) { Text("Geri", color = StudioWhite) }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(18.dp))
                .border(1.5.dp, StudioWhite, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "ÖNEMLİ UYARI: TEST ÖNCESİ OYUN",
                color = StudioWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
            Text(
                "Bu oyunlar dikkat testi (d-CPT / MOXO benzeri) öncesinde oynandığında pratik etkisi ve zihinsel yorgunluk oluşturarak test sonuçlarını etkileyebilir.",
                color = StudioSilver,
                fontSize = 12.5.sp
            )
            Text(
                if (hasCompletedTest)
                    "Kayıtlı bir test oturumunuz bulundu. İsterseniz şimdi odak egzersiz oyunlarına geçebilirsiniz."
                else
                    "Önce dikkat testini (d-CPT) tamamlamanız önerilir. Oyunlar testten tamamen ayrı bu sayfada tutulmaktadır.",
                color = StudioMuted,
                fontSize = 11.5.sp
            )
        }

        Button(
            onClick = onGoToTest,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioWhite, contentColor = StudioBlack)
        ) {
            Text("ÖNCE DİKKAT TESTİNE GİT", fontWeight = FontWeight.Black, fontSize = 13.sp)
        }

        OutlinedButton(
            onClick = onProceedToGames,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                if (hasCompletedTest) "OYUNLARA DEVAM ET" else "TESTİ ETKİLEYEBİLİR — YİNE DE OYUNLARI AÇ",
                color = StudioWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Ham 8 rakamı (15052014) imleç sıçraması olmadan 15.05.2014 olarak gösterir.
 */
object DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(8)
        val out = buildString {
            for (i in trimmed.indices) {
                if (i == 2 || i == 4) append('.')
                append(trimmed[i])
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 4) return offset + 1
                if (offset <= 8) return offset + 2
                return out.length
            }
            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return (offset - 1).coerceAtLeast(0)
                if (offset <= 10) return (offset - 2).coerceAtLeast(0)
                return trimmed.length
            }
        }
        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

@Composable
fun StudioBottomNavBarLegacy(
    currentScreen: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val items = listOf(
        Triple(AppScreen.HOME, "Test", "◉"),
        Triple(AppScreen.GAMES_GATE, "Oyunlar", "◆"),
        Triple(AppScreen.HISTORY, "Arşiv", "▤"),
        Triple(AppScreen.OTHER_APPS, "Stüdyo", "❖")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(width = 1.dp, color = StudioBorder)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (target, label, glyph) ->
            val selected = currentScreen == target
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(if (selected) StudioWhite else Color.Transparent, RoundedCornerShape(10.dp))
                    .clickable { onSelect(target) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(glyph, color = if (selected) StudioBlack else StudioMuted, fontSize = 13.sp, fontWeight = FontWeight.Black)
                Text(label, color = if (selected) StudioBlack else StudioSilver, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold)
            }
        }
    }
}
