package com.salyasumukogullari.odakcpt

import android.Manifest
import android.app.DatePickerDialog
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.salyasumukogullari.odakcpt.analytics.CptScoringEngine
import com.salyasumukogullari.odakcpt.data.AdhdSuiteStorage
import com.salyasumukogullari.odakcpt.data.BackupManager
import com.salyasumukogullari.odakcpt.data.GameStatsStorage
import com.salyasumukogullari.odakcpt.data.ParticipantProfile
import com.salyasumukogullari.odakcpt.data.ProfileStorage
import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import com.salyasumukogullari.odakcpt.data.SessionStorage
import com.salyasumukogullari.odakcpt.engine.*
import com.salyasumukogullari.odakcpt.model.*
import com.salyasumukogullari.odakcpt.report.CsvExporter
import com.salyasumukogullari.odakcpt.report.PdfReportGenerator
import com.salyasumukogullari.odakcpt.sensors.CameraGazeEngine
import com.salyasumukogullari.odakcpt.sensors.SensorTelemetryEngine
import com.salyasumukogullari.odakcpt.ui.components.*
import com.salyasumukogullari.odakcpt.ui.games.GamesHubScreen
import com.salyasumukogullari.odakcpt.ui.screens.AdhdTodayScreen
import com.salyasumukogullari.odakcpt.ui.screens.FocusZoneScreen
import com.salyasumukogullari.odakcpt.ui.screens.OtherAppsScreen
import com.salyasumukogullari.odakcpt.ui.screens.SplashScreen
import com.salyasumukogullari.odakcpt.ui.screens.TrendsScreen
import com.salyasumukogullari.odakcpt.ui.theme.*
import com.salyasumukogullari.odakcpt.util.AppLog
import com.salyasumukogullari.odakcpt.util.GitHubUpdateChecker
import com.salyasumukogullari.odakcpt.util.TurkishTtsHelper
import com.salyasumukogullari.odakcpt.util.UpdateCheckResult
import com.salyasumukogullari.odakcpt.util.UpdateReleaseInfo
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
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
    private var backupImportCallback: ((Boolean) -> Unit)? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionCallback?.invoke(granted)
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        val ok = runCatching {
            val txt = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: return@runCatching false
            BackupManager.importBackupJson(this, txt)
        }.getOrDefault(false)
        backupImportCallback?.invoke(ok)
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
                var participantAgeText by remember { mutableStateOf("18") }
                var participantGender by remember { mutableStateOf(ParticipantGender.UNSPECIFIED) }
                var participantBirthDate by remember { mutableStateOf("") }
                var currentTargetSymbol by remember {
                    mutableStateOf(CptProtocolGenerator.pickNextTargetSymbol(storage.getLastTargetSymbolName()))
                }
                var selectedForm by remember { mutableStateOf(AgeForm.ADULT_13_PLUS) }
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
                var targetLocked by remember { mutableStateOf(storage.isTargetLocked()) }
                var gameDistractorsEnabled by remember { mutableStateOf(false) }
                val liveState by sessionEngine.uiState.collectAsState()

                BackHandler(enabled = screen != AppScreen.TODAY && screen != AppScreen.SPLASH) {
                    when (screen) {
                        AppScreen.TEST, AppScreen.PRACTICE -> {
                            if (screen == AppScreen.TEST && focusLockEnabled) {
                                Toast.makeText(this@MainActivity, "Odak Kilidi aktif! Çıkmak için ekrandaki × düğmesini kullanın.", Toast.LENGTH_SHORT).show()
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
                        else -> screen = AppScreen.TODAY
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
                                    adhdStorage = adhdStorage,
                                    onPlayChime = { audioEngine.playCompletionChime() }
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
                                        val age = participantAgeText.toIntOrNull() ?: 18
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
                                    onOpenPrivacy = { screen = AppScreen.PRIVACY }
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
                                    targetLocked = targetLocked,
                                    onToggleTargetLock = { locked ->
                                        targetLocked = locked
                                        storage.setTargetLocked(locked)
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
                                        val age = participantAgeText.toIntOrNull() ?: 18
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
                                                previousSessions = prev,
                                                wrongKeyPresses = sessionEngine.getWrongKeyCount(),
                                                focusLossEvents = sessionEngine.getFocusLossCount()
                                            )
                                            storage.saveSummary(report)
                                            adhdStorage.markFocusDayCompleted()
                                            historyItems = storage.listSummaries()
                                            currentReport = report
                                            if (!targetLocked) {
                                                currentTargetSymbol = CptProtocolGenerator.pickNextTargetSymbol(testTargetSymbol.name)
                                            }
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
                                            val savedPath = PdfReportGenerator.savePdfToDownloads(this@MainActivity, rep, colorblindSafeMode)
                                            Toast.makeText(this@MainActivity, "PDF Kaydedildi: $savedPath", Toast.LENGTH_LONG).show()
                                        },
                                        onSharePdf = {
                                            val pdf = PdfReportGenerator.generatePdf(this@MainActivity, rep, colorblindSafeMode)
                                            shareFile(pdf, "application/pdf", "Odak v${BuildConfig.VERSION_NAME} PDF Raporu")
                                        },
                                        onShareCsv = {
                                            val csv = CsvExporter.exportTrialsCsv(this@MainActivity, rep)
                                            shareFile(csv, "text/csv", "Odak Ham Veri CSV")
                                        },
                                        onCopySummary = {
                                            val cb = getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                            cb?.setPrimaryClip(android.content.ClipData.newPlainText("Odak Özet", CptScoringEngine.buildShortSummaryText(rep)))
                                            Toast.makeText(this@MainActivity, "5 satırlık özet panoya kopyalandı.", Toast.LENGTH_SHORT).show()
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
                                        shareFile(pdf, "application/pdf", "Odak v${BuildConfig.VERSION_NAME} Arşiv Raporu")
                                    },
                                    onBack = { screen = AppScreen.TODAY }
                                )

                                AppScreen.TRENDS -> TrendsScreen(
                                    items = historyItems,
                                    checkIns = adhdStorage.getAllCheckIns(),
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
                                    onOpenPrivacy = { screen = AppScreen.PRIVACY },
                                    onBack = { screen = AppScreen.TODAY }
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
                                        shareFile(bak, "application/json", "Odak Evrensel JSON Yedek (Android/PC)")
                                    },
                                    onImportBackup = {
                                        backupImportCallback = { ok ->
                                            if (ok) {
                                                historyItems = storage.listSummaries()
                                                savedProfiles = profileStorage.listProfiles()
                                                Toast.makeText(this@MainActivity, "Android/PC yedeği başarıyla geri yüklendi!", Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(this@MainActivity, "Geçerli bir Odak yedeği seçilemedi.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        importBackupLauncher.launch(arrayOf("application/json", "*/*"))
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

                        val showBottomNav = screen in setOf(
                            AppScreen.TODAY,
                            AppScreen.FOCUS,
                            AppScreen.HOME,
                            AppScreen.GAMES_GATE,
                            AppScreen.DISTRACTOR_LAB,
                            AppScreen.HISTORY,
                            AppScreen.TRENDS,
                            AppScreen.OTHER_APPS
                        )

                        val upd = pendingUpdate
                        if (upd != null) {
                            AlertDialog(
                                onDismissRequest = { if (updateProgress < 0) pendingUpdate = null },
                                containerColor = StudioSurface,
                                title = { Text("Yeni Sürüm: ${upd.versionTag}", color = VoltLemon, fontWeight = FontWeight.Black) },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(upd.notes.take(450), color = StudioSilver, fontSize = 12.sp)
                                        if (updateProgress in 0..100) {
                                            LinearProgressIndicator(
                                                progress = { updateProgress / 100f },
                                                modifier = Modifier.fillMaxWidth(),
                                                color = VoltLemon,
                                                trackColor = StudioSurfaceAlt
                                            )
                                            Text("İndiriliyor: %$updateProgress", color = StudioMuted, fontSize = 11.sp)
                                        }
                                    }
                                },
                                confirmButton = {
                                    OdakPrimaryButton(
                                        text = if (upd.apkDownloadUrl.isNullOrBlank()) "GitHub'da Aç" else "İndir ve Kur",
                                        enabled = updateProgress < 0,
                                        height = 40.dp,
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
                                    )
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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && activeScreenForKey == AppScreen.TEST) {
            sessionEngine.registerFocusLoss()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SPACE && (activeScreenForKey == AppScreen.TEST || activeScreenForKey == AppScreen.PRACTICE)) {
            usedKeyboardInSession = true
            val ts = event?.eventTime ?: SystemClock.uptimeMillis()
            sessionEngine.registerResponse(ts, fromKeyboard = true, isPractice = activeScreenForKey == AppScreen.PRACTICE)
            return true
        }
        if (activeScreenForKey == AppScreen.TEST &&
            keyCode != KeyEvent.KEYCODE_BACK &&
            keyCode != KeyEvent.KEYCODE_VOLUME_UP &&
            keyCode != KeyEvent.KEYCODE_VOLUME_DOWN &&
            keyCode != KeyEvent.KEYCODE_VOLUME_MUTE
        ) {
            sessionEngine.registerWrongKey()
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
fun StudioHeader(subtitle: String, onOpenPrivacy: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.studio_logo),
                contentDescription = "SAYIN STUDIO Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(1.2.dp, VoltLemonBorder, RoundedCornerShape(13.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("SAYIN STUDIO", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
                Text("d-CPT TEST", color = StudioWhite, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                Text(subtitle, color = StudioMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (onOpenPrivacy != null) {
            OdakSecondaryButton("KVKK", height = 34.dp, onClick = onOpenPrivacy)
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
    savedProfiles: List<ParticipantProfile> = emptyList(),
    onSelectProfile: (ParticipantProfile) -> Unit = {},
    onSaveCurrentProfile: () -> Unit = {},
    onDeleteProfile: (String) -> Unit = {},
    colorblindSafeMode: Boolean = false,
    onToggleColorblind: (Boolean) -> Unit = {},
    onOpenPrivacy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StudioHeader("8 Aşamalı Asenkron Dikkat Testi", onOpenPrivacy = onOpenPrivacy)

        // Quick Tools Strip (Games + Distractor Lab — zero duplicate nav buttons!)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OdakSecondaryButton("Odak Oyunları (6)", accent = true, onClick = onOpenGames, modifier = Modifier.weight(1f), height = 44.dp)
            OdakSecondaryButton("Çeldirici Lab", onClick = onOpenLab, modifier = Modifier.weight(1f), height = 44.dp)
        }

        // Participant Card
        OdakCard(padding = 16.dp, spacing = 10.dp) {
            val ctx = LocalContext.current
            val dobFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
            OdakSectionLabel("KATILIMCI PROFİLİ")
            OutlinedTextField(
                value = participantName,
                onValueChange = onNameChange,
                label = { Text("Ad Soyad veya Kod") },
                singleLine = true,
                colors = odakTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
                    placeholder = { Text("15.05.2004") },
                    visualTransformation = DateVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OdakSecondaryButton(
                    text = "Takvim",
                    height = 50.dp,
                    onClick = {
                        val today = LocalDate.now()
                        val initial = try {
                            if (participantBirthDate.length == 10) LocalDate.parse(participantBirthDate, dobFormatter)
                            else today.minusYears((participantAgeText.toIntOrNull() ?: 18).toLong())
                        } catch (_: Exception) { today.minusYears(18) }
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
                    }
                )
            }

            OutlinedTextField(
                value = participantAgeText,
                onValueChange = { if (it.all { ch -> ch.isDigit() } && it.length <= 3) onAgeChange(it) },
                label = { Text("Yaş") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = odakTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Text("CİNSİYET", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ParticipantGender.FEMALE, ParticipantGender.MALE).forEach { g ->
                    val sel = participantGender == g
                    OdakPillChip(
                        label = g.label,
                        selected = sel,
                        onClick = { onGenderChange(if (sel) ParticipantGender.UNSPECIFIED else g) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Saved Profiles
        OdakCard(padding = 14.dp, spacing = 8.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OdakSectionLabel("KAYITLI PROFİLLER (${savedProfiles.size})")
                TextButton(onClick = onSaveCurrentProfile, enabled = participantName.isNotBlank()) {
                    Text("+ Kaydet", color = if (participantName.isNotBlank()) VoltLemon else StudioMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                }
            }
            if (savedProfiles.isEmpty()) {
                Text("Birden fazla kişi için profil kaydedip tek dokunuşla seçebilirsin.", color = StudioMuted, fontSize = 11.sp)
            } else {
                savedProfiles.take(4).forEach { p ->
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
                            Text(p.name, color = StudioWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text("${p.age} yaş • ${p.gender.label}" + (if (p.birthDate.isNotBlank()) " • ${p.birthDate}" else ""), color = StudioMuted, fontSize = 10.sp)
                        }
                        Text("Sil", color = StudioMuted, fontSize = 11.sp, modifier = Modifier.clickable { onDeleteProfile(p.id) }.padding(6.dp))
                    }
                }
            }
        }

        // Protocol Selection
        OdakCard(padding = 16.dp, spacing = 8.dp) {
            OdakSectionLabel("PROTOKOL SEÇİMİ", trailing = "8 AŞAMA")
            AgeForm.entries.forEach { form ->
                val sel = form == selectedForm
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (sel) VoltLemon else StudioObsidian)
                        .border(1.dp, if (sel) VoltLemon else StudioBorderStrong, RoundedCornerShape(13.dp))
                        .clickable { onFormSelect(form) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(form.label, color = if (sel) StudioBlack else StudioWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text(form.subtitle, color = if (sel) StudioBlack.copy(alpha = 0.72f) else StudioMuted, fontSize = 11.sp)
                    }
                    Text(if (sel) "SEÇİLİ" else "→", color = if (sel) StudioBlack else StudioMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        // Accessibility Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(14.dp))
                .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Yüksek Kontrast / Renk Körlüğü Modu", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("Şekil ve etiket destekli erişilebilir görünüm", color = StudioMuted, fontSize = 10.sp)
            }
            Switch(checked = colorblindSafeMode, onCheckedChange = onToggleColorblind, colors = odakSwitchColors())
        }

        // Consent
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StudioSurface)
                .border(1.dp, if (consentAccepted) VoltLemonBorder else StudioBorder, RoundedCornerShape(14.dp))
                .clickable { onConsentChange(!consentAccepted) }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = consentAccepted, onCheckedChange = onConsentChange, colors = odakCheckboxColors())
            Spacer(Modifier.width(6.dp))
            Text(
                "Verilerin yalnızca bu cihazda (KVKK uyumlu, sıfır bulut) saklandığını ve Odak'ın tek başına tıbbi DEHB tanısı koymadığını onaylıyorum.",
                color = StudioSilver,
                fontSize = 11.sp
            )
        }

        OdakPrimaryButton(
            text = "KALİBRASYON & HAZIRLIĞA GEÇ →",
            onClick = onGoCalibration,
            enabled = consentAccepted,
            modifier = Modifier.fillMaxWidth(),
            height = 54.dp
        )
        Spacer(Modifier.height(6.dp))
    }
}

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
    targetLocked: Boolean = false,
    onToggleTargetLock: (Boolean) -> Unit = {},
    onTestSound: () -> Unit,
    onStartPractice: () -> Unit,
    onStartRealTest: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("HAZIRLIK", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("KALİBRASYON", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            OdakSecondaryButton("Geri", height = 36.dp, onClick = onBack)
        }

        StimulusCardView(symbol = targetSymbol, cardSize = 156.dp, highlightBorder = true)
        Text(
            "HEDEF SİMGE: ${targetSymbol.displayName.uppercase()}",
            color = VoltLemon,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "Yalnızca bu simge göründüğünde BİR KEZ dokunun.",
            color = StudioSilver,
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center
        )
        OdakSecondaryButton("Farklı Hedef Simge Seç", accent = true, height = 38.dp, onClick = onChangeTargetSymbol)

        if (bluetoothDetected) {
            Box(
                modifier = Modifier.fillMaxWidth().background(VoltLemonSurface, RoundedCornerShape(12.dp)).border(1.dp, VoltLemonBorder, RoundedCornerShape(12.dp)).padding(12.dp)
            ) {
                Text("Uyarı: Bluetooth ses cihazı bağlı. Ses gecikmesini azaltmak için kablolu kulaklık veya hoparlör önerilir.", color = VoltLemon, fontSize = 11.5.sp)
            }
        }

        OdakCard(padding = 14.dp, spacing = 10.dp) {
            OdakSectionLabel("TEST ÖNCESİ BAĞLAM", trailing = "${refreshRateHz.toInt()} Hz")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                SleepQuality.entries.forEach { sq ->
                    OdakPillChip("Uyku: ${sq.label}", preContext.sleepQuality == sq, { onContextChange(preContext.copy(sleepQuality = sq)) }, modifier = Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                MountMode.entries.forEach { mm ->
                    OdakPillChip(mm.label, preContext.mountMode == mm, { onContextChange(preContext.copy(mountMode = mm)) }, modifier = Modifier.weight(1f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("İvmeölçer Motor Huzursuzluk (50 Hz)", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Dokunma darbesi maskeli cihaz içi ölçüm", color = StudioMuted, fontSize = 10.5.sp)
                }
                Switch(checked = preContext.imuTrackingEnabled, onCheckedChange = { onContextChange(preContext.copy(imuTrackingEnabled = it)) }, colors = odakSwitchColors())
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ön Kamera Baş-Dönüşü İzleme", color = StudioWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Sıfır video kaydı • ML Kit cihaz içi takip", color = StudioMuted, fontSize = 10.5.sp)
                }
                Switch(checked = preContext.cameraTrackingEnabled, onCheckedChange = onRequestCamera, colors = odakSwitchColors())
            }
        }

        OdakCard(padding = 14.dp, spacing = 8.dp) {
            OdakSectionLabel("SES & ODAK AYARLARI", trailing = "%${(distractorVolume * 100).toInt()}")
            Slider(value = distractorVolume, onValueChange = onVolumeChange, valueRange = 0f..1f, colors = odakSliderColors())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Titreşim Uyarısı", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = vibrationEnabled, onCheckedChange = onToggleVibration, colors = odakSwitchColors())
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Türkçe Sesli Yönerge (TTS)", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = ttsEnabled, onCheckedChange = onToggleTts, colors = odakSwitchColors())
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Odak Kilidi (Yanlış Çıkışı Önle)", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = focusLockEnabled, onCheckedChange = onToggleFocusLock, colors = odakSwitchColors())
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Hedefi Sabitle (Karşılaştırma Modu)", color = StudioSilver, fontSize = 12.sp)
                Switch(checked = targetLocked, onCheckedChange = onToggleTargetLock, colors = odakSwitchColors())
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OdakSecondaryButton("Ses Testi", onClick = onTestSound, modifier = Modifier.weight(1f), height = 42.dp)
            OdakSecondaryButton("Odak/DND", onClick = onOpenDndSettings, modifier = Modifier.weight(1f), height = 42.dp)
            OdakSecondaryButton("Alıştırma", accent = true, onClick = onStartPractice, modifier = Modifier.weight(1f), height = 42.dp)
        }

        OdakPrimaryButton(
            text = "TESTİ BAŞLAT (${selectedForm.label})",
            onClick = onStartRealTest,
            modifier = Modifier.fillMaxWidth(),
            height = 54.dp
        )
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
                    onRawTouch(motionEvent.eventTime)
                    true
                } else false
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { state.progressFraction },
                    modifier = Modifier.weight(1f).height(2.5.dp),
                    color = VoltLemon,
                    trackColor = StudioSurfaceAlt
                )
                TextButton(onClick = { confirmExit = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("×", color = StudioMuted, fontSize = 20.sp, fontWeight = FontWeight.Light)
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
                        .border(1.5.dp, VoltLemonBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 28.dp, vertical = 26.dp)
                ) {
                    Text(
                        if (isPractice) "ALIŞTIRMA BAŞLIYOR" else "TEST BAŞLIYOR",
                        color = VoltLemon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        state.countdownLabel.ifBlank { "${state.countdownNumber}" },
                        color = StudioWhite,
                        fontSize = if (state.countdownLabel.length > 2) 48.sp else 78.sp,
                        fontWeight = FontWeight.Black
                    )
                    StimulusCardView(symbol = state.targetSymbol, cardSize = 128.dp, highlightBorder = true)
                    Text(
                        "YALNIZCA ${state.targetSymbol.displayName.uppercase()} GÖRDÜĞÜNÜZDE DOKUNUN",
                        color = StudioWhite,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text("Diğer tüm şekillerde ekrana dokunmadan bekleyin.", color = StudioSilver, fontSize = 11.sp, textAlign = TextAlign.Center)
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
                    msg, color = VoltLemon, fontWeight = FontWeight.Black, fontSize = 12.5.sp,
                    modifier = Modifier.background(VoltLemonSurface, RoundedCornerShape(10.dp)).border(1.dp, VoltLemonBorder, RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 7.dp)
                )
                Spacer(Modifier.height(8.dp))
            }
            Text("SAYIN STUDIO • ODAK v${BuildConfig.VERSION_NAME}", color = StudioBorderStrong, fontSize = 9.5.sp, letterSpacing = 1.6.sp)
        }

        if (confirmExit) {
            AlertDialog(
                onDismissRequest = { confirmExit = false },
                containerColor = StudioSurface,
                title = { Text("Testi sonlandırmak istiyor musunuz?", color = StudioWhite, fontWeight = FontWeight.Black) },
                text = { Text("Tamamlanmamış oturum kaydedilmez.", color = StudioSilver) },
                confirmButton = {
                    OdakPrimaryButton("Evet, Çık", height = 38.dp, onClick = { confirmExit = false; onAbort() })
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

    LaunchedEffect(previewVisual?.id) {
        if (previewVisual != null) {
            kotlinx.coroutines.delay(1650L)
            previewVisual = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(StudioBlack)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("LABORATUVAR", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                    Text("ÇELDİRİCİ STÜDYOSU", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                OdakSecondaryButton("Geri", height = 36.dp, onClick = onBack)
            }
            Text("20 stüdyo WAV sesi (tıkla: dinle & özel havuza ekle) ve 16 ses-eşleşmeli 60 FPS görsel çeldirici.", color = StudioMuted, fontSize = 11.5.sp)

            OdakPrimaryButton(
                text = if (selectedPool.isEmpty()) "ÖZEL ANTRENMAN TESTİ BAŞLAT" else "SEÇİLİ (${selectedPool.size}) İLE ÖZEL ANTRENMAN",
                onClick = { onStartCustomPractice(selectedPool.toList()) },
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )

            OdakSectionLabel("İŞİTSEL ÇELDİRİCİLER (20 KLİP)", trailing = "${selectedPool.size} SEÇİLİ")
            AudioDistractorType.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { sound ->
                        val inPool = sound in selectedPool
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (inPool) VoltLemonSurface else StudioSurface)
                                .border(1.dp, if (inPool) VoltLemon else StudioBorderStrong, RoundedCornerShape(10.dp))
                                .clickable {
                                    onPlaySound(sound)
                                    if (inPool) selectedPool.remove(sound) else selectedPool.add(sound)
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                sound.label,
                                color = if (inPool) VoltLemon else StudioWhite,
                                fontSize = 11.sp,
                                fontWeight = if (inPool) FontWeight.Black else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(if (inPool) "✓" else "♪", color = if (inPool) VoltLemon else StudioMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            OdakSectionLabel("GÖRSEL ÇELDİRİCİLER (16 ANİMASYON)")
            VisualDistractorType.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { vis ->
                        val active = previewVisual?.type == vis
                        OdakPillChip(
                            label = vis.label,
                            selected = active,
                            onClick = {
                                onPlaySound(vis.pairedAudio())
                                previewVisual = ActiveVisualDistractor(
                                    id = System.currentTimeMillis().toInt(),
                                    type = vis,
                                    zone = 0,
                                    startEpochMs = System.currentTimeMillis(),
                                    durationMs = 1500L,
                                    messageText = "Yeni Mesaj: Şimdi bak!",
                                    scaleFactor = (0.80f + (System.currentTimeMillis() % 6) * 0.10f)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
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
    onCopySummary: () -> Unit = {},
    onBackHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SAYIN STUDIO • RAPOR #${report.sessionId}", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            OdakStatusBadge(report.validity.statusLabel, accent = report.validity.isValid, danger = !report.validity.isValid)
        }
        Text(report.participantName, color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
        val dobInfo = if (report.participantBirthDate.isNotBlank()) " • Doğum: ${report.participantBirthDate}" else ""
        Text(
            "${report.participantAge} yaş • ${report.participantGender.label}$dobInfo • Hedef: ${report.targetSymbol.displayName}",
            color = StudioMuted,
            fontSize = 11.5.sp
        )
        Text("d' = ${String.format(Locale.US, "%.2f", report.sdt.dPrime)} • Ort RT: ${report.meanReactionTimeMs.toInt()} ms • ${report.sdt.responseStyleLabel}", color = VoltLemon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

        listOf(report.attention, report.timeliness, report.impulsivity, report.hyperactivity).forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (idx == 0) VoltLemonSurface else StudioSurface, RoundedCornerShape(14.dp))
                    .border(1.dp, if (idx == 0) VoltLemonBorder else StudioBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name.uppercase(Locale("tr", "TR")), color = if (idx == 0) VoltLemon else StudioWhite, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                    Text("${item.level.badgeCode} • Şiddet: ${item.severity.code}", color = StudioMuted, fontSize = 11.sp)
                }
                Text("%${String.format(Locale.US, "%.1f", item.scorePercent)}", color = if (idx == 0) VoltLemon else StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
        }

        OdakCard(padding = 14.dp, spacing = 10.dp) {
            OdakSectionLabel("1–8. AŞAMA DİKKAT EĞRİSİ")
            Canvas(modifier = Modifier.fillMaxWidth().height(115.dp)) {
                val pts = report.stageMetrics.map { it.attentionPercent.toFloat().coerceIn(0f, 100f) }
                if (pts.size > 1) {
                    val path = Path()
                    pts.forEachIndexed { i, v ->
                        val x = (i.toFloat() / (pts.size - 1)) * size.width
                        val y = size.height - (v / 100f) * size.height
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(VoltLemon, 5.5f, Offset(x, y))
                    }
                    drawPath(path, VoltLemon, style = Stroke(width = 3.8f, cap = StrokeCap.Round))
                }
            }
        }

        OdakCard(padding = 14.dp, spacing = 5.dp) {
            OdakSectionLabel("GÖZLEM & SENSÖR ÖZETİ")
            report.clinicalNotes.forEach { note -> Text("— $note", color = StudioSilver, fontSize = 11.5.sp) }
        }

        OdakPrimaryButton("PDF'Yİ TELEFONA İNDİR", onClick = onDownloadPdf, modifier = Modifier.fillMaxWidth(), height = 50.dp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OdakSecondaryButton("PDF Paylaş", onClick = onSharePdf, modifier = Modifier.weight(1f), height = 46.dp)
            OdakSecondaryButton("CSV Ham Veri", accent = true, onClick = onShareCsv, modifier = Modifier.weight(1f), height = 46.dp)
        }
        OdakSecondaryButton("5 Satırlık Özeti Kopyala", onClick = onCopySummary, modifier = Modifier.fillMaxWidth(), height = 44.dp)
        TextButton(onClick = onBackHome, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Test Merkezine Dön", color = StudioMuted) }
    }
}

@Composable
fun HistoryScreen(
    items: List<SavedSessionItem>,
    parentPin: String?,
    onVerifyPin: (String) -> Boolean = { true },
    onOpenTrends: () -> Unit = {},
    onExportComparisonPdf: () -> Unit = {},
    onDownloadItemPdf: (SavedSessionItem) -> Unit = {},
    onShareItemPdf: (SavedSessionItem) -> Unit = {},
    onBack: () -> Unit
) {
    var unlocked by remember { mutableStateOf(parentPin.isNullOrBlank()) }
    var pinInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("SAYIN STUDIO • ARŞİV", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("RAPOR ARŞİVİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
            if (unlocked && items.isNotEmpty()) {
                OdakPrimaryButton("Trendler", height = 38.dp, onClick = onOpenTrends)
            }
        }
        if (!unlocked) {
            OdakCard(padding = 18.dp, spacing = 10.dp) {
                OdakSectionLabel("EBEVEYN / UZMAN PIN KİLİDİ")
                Text("Arşivi görüntülemek için 4 haneli PIN kodunu girin:", color = StudioSilver, fontSize = 12.sp)
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4 Haneli PIN") },
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OdakPrimaryButton("Kilidi Aç", onClick = { if (onVerifyPin(pinInput)) unlocked = true }, modifier = Modifier.fillMaxWidth())
            }
        } else if (items.isEmpty()) {
            OdakCard(padding = 28.dp) {
                Text("Henüz kaydedilmiş test oturumu bulunmuyor.", color = StudioMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        } else {
            if (items.size >= 2) {
                OdakSecondaryButton("Son 2 Testi Karşılaştırmalı PDF İndir", accent = true, onClick = onExportComparisonPdf, modifier = Modifier.fillMaxWidth(), height = 44.dp)
            }
            items.forEach { item ->
                OdakCard(padding = 14.dp, spacing = 6.dp) {
                    Text("${item.participantName} • #${item.sessionId}", color = StudioWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(
                        "${item.participantAge} yaş • ${item.participantGenderLabel}" +
                            (if (item.participantBirthDate.isNotBlank()) " • Doğum: ${item.participantBirthDate}" else "") +
                            " • Hedef: ${item.targetSymbolLabel}",
                        color = StudioMuted,
                        fontSize = 10.5.sp
                    )
                    Text(
                        "Dikkat %${String.format(Locale.US, "%.1f", item.attention)} • d'=${String.format(Locale.US, "%.2f", item.dPrime)} • RT ${item.meanRtMs.toInt()} ms",
                        color = VoltLemon,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OdakSecondaryButton("PDF İndir", accent = true, height = 36.dp, onClick = { onDownloadItemPdf(item) })
                        OdakSecondaryButton("Paylaş", height = 36.dp, onClick = { onShareItemPdf(item) })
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
    onImportBackup: () -> Unit = {},
    onSavePin: (String?) -> Unit,
    onWipeAll: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pinText by remember { mutableStateOf(currentPin ?: "") }
    var wipedMsg by remember { mutableStateOf(false) }
    val tabs = listOf("KVKK", "Lisans", "Sorumluluk", "Haklar")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.studio_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, VoltLemonBorder, RoundedCornerShape(8.dp))
                )
                Column {
                    Text("GİZLİLİK & KVKK", color = StudioWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("© 2026 SAYIN STUDIO", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            OdakSecondaryButton("Geri", height = 36.dp, onClick = onBack)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tabs.forEachIndexed { idx, title ->
                OdakPillChip(title, selectedTab == idx, { selectedTab = idx }, modifier = Modifier.weight(1f))
            }
        }

        when (selectedTab) {
            0 -> {
                OdakCard(padding = 14.dp, spacing = 8.dp) {
                    OdakSectionLabel("KVKK 6698 & GDPR AYDINLATMA ÖZETİ")
                    Text("• %100 cihaz içi (çevrimdışı) depolama: Hiçbir veri uzak sunuculara gönderilmez.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Ön kamera (isteğe bağlı) yalnızca anlık baş-dönüşü takibi yapar; görüntü kaydedilmez.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Reklam, takipçi veya üçüncü taraf veri satışı yoktur.", color = StudioSilver, fontSize = 11.5.sp)
                    Text("• Ebeveyn PIN kodu tuzlu SHA-256 özeti olarak korunur.", color = StudioSilver, fontSize = 11.5.sp)
                }
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinText = it },
                    label = { Text("Ebeveyn / Uzman Arşiv PIN'i (Boş = Kapalı)") },
                    singleLine = true,
                    colors = odakTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OdakPrimaryButton("PIN Ayarını Kaydet", onClick = { onSavePin(pinText.ifBlank { null }) }, modifier = Modifier.fillMaxWidth(), height = 46.dp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Büyük Yazı / Erişilebilirlik Modu", color = StudioSilver, fontSize = 12.sp)
                    Switch(checked = largeTextMode, onCheckedChange = onToggleLargeText, colors = odakSwitchColors())
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OdakSecondaryButton("Evrensel Yedek Al", accent = true, onClick = onExportBackup, modifier = Modifier.weight(1f), height = 46.dp)
                    OdakSecondaryButton("PC/Android İçe Aktar", onClick = onImportBackup, modifier = Modifier.weight(1f), height = 46.dp)
                }
                OutlinedButton(
                    onClick = { onWipeAll(); wipedMsg = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioDanger),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = StudioDangerSurface, contentColor = StudioDanger)
                ) {
                    Text("TÜM VERİLERİ KALICI SİL", fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                }
                if (wipedMsg) {
                    Text("Tüm yerel oturum kayıtları, profiller ve raporlar kalıcı olarak silindi.", color = VoltLemon, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            1 -> OdakCard(padding = 14.dp, spacing = 8.dp) {
                OdakSectionLabel("TESCİLLİ LİSANS & EULA")
                Text("• Odak yazılımı, kaynak kodu, logosu, ses sentezleri ve arayüzleri SAYIN STUDIO'nun münhasır fikri mülkiyetindedir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Yalnızca kişisel, ticari olmayan eğitim ve kendini takip amaçlı kullanım izni verilir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Yazılı izin olmaksızın yeniden dağıtım, ticari satış veya tersine mühendislik yasaktır.", color = StudioSilver, fontSize = 11.5.sp)
            }
            2 -> OdakCard(padding = 14.dp, spacing = 8.dp) {
                OdakSectionLabel("TIBBİ TANI & SORUMLULUK REDDİ")
                Text("• Odak TIBBİ BİR CİHAZ DEĞİLDİR ve DEHB dahil hiçbir tıbbi/psikolojik tanı koymaz veya tedavi etmez.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Skorlar, Z-değeri tahminleri ve yaş/cinsiyet referans notları yalnızca gözlem amaçlıdır.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Işığa duyarlılık, baş dönmesi veya göz yorgunluğu hissederseniz testi derhal sonlandırın.", color = StudioMuted, fontSize = 11.sp)
            }
            else -> OdakCard(padding = 14.dp, spacing = 8.dp) {
                OdakSectionLabel("MARKA BAĞIMSIZLIĞI & AÇIK KAYNAK")
                Text("• Odak; MOXO®, Conners CPT® veya başka bir ticari klinik test markasıyla ilişkili değildir.", color = StudioSilver, fontSize = 11.5.sp)
                Text("• AndroidX / Jetpack Compose / Kotlin / Coroutines: Apache License 2.0", color = StudioSilver, fontSize = 11.5.sp)
                Text("• Sürüm: v${BuildConfig.VERSION_NAME} • Geliştirici: SAYIN STUDIO (github.com/m4nyax)", color = StudioMuted, fontSize = 11.sp)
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
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("AYRI MODÜL", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
                Text("ODAK OYUNLARI", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            OdakSecondaryButton("Geri", height = 36.dp, onClick = onBack)
        }

        OdakCard(highlighted = true, padding = 18.dp, spacing = 10.dp) {
            Text("ÖNEMLİ UYARI: TEST ÖNCESİ OYUN", color = VoltLemon, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
            Text(
                "Bu oyunlar dikkat testi (d-CPT) öncesinde oynandığında pratik etkisi ve zihinsel yorgunluk oluşturarak test sonuçlarını etkileyebilir.",
                color = StudioWhite,
                fontSize = 12.5.sp
            )
            Text(
                if (hasCompletedTest) "Kayıtlı bir test oturumunuz bulundu. İsterseniz şimdi odak oyunlarına geçebilirsiniz."
                else "Önce dikkat testini (d-CPT) tamamlamanız önerilir.",
                color = StudioSilver,
                fontSize = 11.5.sp
            )
        }

        OdakPrimaryButton("ÖNCE DİKKAT TESTİNE GİT", onClick = onGoToTest, modifier = Modifier.fillMaxWidth(), height = 50.dp)
        OdakSecondaryButton(
            text = if (hasCompletedTest) "OYUNLARA DEVAM ET" else "ANLADIM — YİNE DE OYUNLARI AÇ",
            accent = hasCompletedTest,
            onClick = onProceedToGames,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
    }
}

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
