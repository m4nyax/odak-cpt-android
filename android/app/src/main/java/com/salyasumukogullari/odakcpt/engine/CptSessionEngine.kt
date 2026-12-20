package com.salyasumukogullari.odakcpt.engine

import android.os.SystemClock
import com.salyasumukogullari.odakcpt.model.*
import com.salyasumukogullari.odakcpt.sensors.SensorTelemetryEngine
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class ActiveVisualDistractor(
    val id: Int,
    val type: VisualDistractorType,
    val zone: Int, // 0: üst, 1: sol, 2: sağ, 3: alt
    val startEpochMs: Long,
    val durationMs: Long,
    val messageText: String = "",
    val scaleFactor: Float = 1.0f
)

data class LiveTestUiState(
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val countdownNumber: Int = 0,
    val countdownLabel: String = "",
    val targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR,
    val currentStage: Int = 1,
    val totalStages: Int = 8,
    val stageLabel: String = "",
    val progressFraction: Float = 0f,
    val showingStimulus: Boolean = false,
    val currentSymbol: StimulusSymbol? = null,
    val activeDistractors: List<ActiveVisualDistractor> = emptyList(),
    val feedbackFlash: String? = null
)

/**
 * Gerçek MOXO d-CPT Asenkron Çeldirici Motoru + Tek Saat Tabanı (SystemClock.uptimeMillis).
 * Çeldiriciler uyaran kartlarından tamamen bağımsız bir coroutine döngüsünde 500 ms aralıkla çalışır.
 */
class CptSessionEngine(
    private val scope: CoroutineScope,
    private val audioEngine: DistractorAudioEngine,
    private val imuEngine: SensorTelemetryEngine
) {
    private val _uiState = MutableStateFlow(LiveTestUiState())
    val uiState: StateFlow<LiveTestUiState> = _uiState.asStateFlow()

    private val adultMessages = listOf(
        "Yeni Mesaj: Şimdi bak!",
        "1 Cevapsız Arama",
        "Acil Hatırlatma • 1 dk",
        "Sistem Bildirimi: Pil %15",
        "Yeni E-posta Geldi"
    )
    private val childMessages = listOf(
        "Hey! Buraya Bak!",
        "Sürpriz Balon!",
        "Dikkatini Dağıtma!"
    )

    private var testJob: Job? = null
    private var distractorJob: Job? = null
    private var activeTargetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR
    private var currentTrialSpec: TrialSpec? = null
    private var currentPresentationUptimeMs: Long = 0L
    private var currentInStimulusWindow: Boolean = false
    private val currentTrialResponses = mutableListOf<ResponseEvent>()
    private val recordedTrials = mutableListOf<TrialRecord>()
    private var sessionStartUptimeMs: Long = 0L
    private var distractorCounter = 0
    @Volatile private var wrongKeyCounter = 0
    @Volatile private var focusLossCounter = 0

    fun registerWrongKey() { if (_uiState.value.isRunning && _uiState.value.countdownNumber == 0) wrongKeyCounter++ }
    fun registerFocusLoss() { if (_uiState.value.isRunning && _uiState.value.countdownNumber == 0) focusLossCounter++ }
    fun getWrongKeyCount(): Int = wrongKeyCounter
    fun getFocusLossCount(): Int = focusLossCounter

    @Volatile
    private var activeStageMode: DistractorMode = DistractorMode.NONE_START

    fun startSession(
        trials: List<TrialSpec>,
        isChildPack: Boolean,
        isPractice: Boolean = false,
        targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR,
        onCompleted: (List<TrialRecord>, Int) -> Unit
    ) {
        stopSession()
        recordedTrials.clear()
        wrongKeyCounter = 0
        focusLossCounter = 0
        activeTargetSymbol = targetSymbol

        testJob = scope.launch(Dispatchers.Default) {
            val steps = listOf(3 to "3", 2 to "2", 1 to "1", 1 to "BAŞLA!")
            for ((idx, pair) in steps.withIndex()) {
                if (!isActive) return@launch
                val (num, label) = pair
                _uiState.value = LiveTestUiState(
                    isRunning = true,
                    countdownNumber = num,
                    countdownLabel = label,
                    targetSymbol = targetSymbol,
                    totalStages = if (isPractice) 1 else 8,
                    stageLabel = if (isPractice) "Alıştırma Başlıyor" else "Odaklanın — Test Başlıyor"
                )
                delay(if (idx == steps.lastIndex) 550L else 850L)
            }

            sessionStartUptimeMs = SystemClock.uptimeMillis()
            _uiState.value = _uiState.value.copy(countdownNumber = 0, countdownLabel = "", targetSymbol = targetSymbol)

            // BAĞIMSIZ ASENKRON ÇELDİRİCİ DÖNGÜSÜ (500 ms sabit ara — uyaran kartıyla senkron değil!)
            distractorJob = launch(Dispatchers.Default) {
                delay(400L)
                while (isActive) {
                    val mode = activeStageMode
                    val hasVis = mode.category == DistractorCategory.VISUAL || mode.category == DistractorCategory.COMBINED
                    val hasAud = mode.category == DistractorCategory.AUDITORY || mode.category == DistractorCategory.COMBINED

                    if (!hasVis && !hasAud) {
                        _uiState.value = _uiState.value.copy(activeDistractors = emptyList())
                        delay(250L)
                        continue
                    }

                    val clipDurationMs = Random.nextLong(1150L, 1850L)

                    if (hasVis) {
                        val visPool = VisualDistractorType.entries.filter { it.childFocused == isChildPack }.shuffled()
                        val count = if (mode.loadLevel >= 2) 2 else 1
                        val zones = listOf(0, 1, 2, 3).shuffled()
                        val msgs = if (isChildPack) childMessages else adultMessages
                        val items = (0 until count).map { i ->
                            ActiveVisualDistractor(
                                id = ++distractorCounter,
                                type = visPool[i % visPool.size],
                                zone = zones[i % zones.size],
                                startEpochMs = System.currentTimeMillis(),
                                durationMs = clipDurationMs,
                                messageText = msgs[Random.nextInt(msgs.size)],
                                scaleFactor = Random.nextDouble(0.75, 1.50).toFloat()
                            )
                        }
                        _uiState.value = _uiState.value.copy(activeDistractors = items)
                        // Görsel ve işitsel aynı anda açıksa (COMBINED) her görselle BİREBİR UYUMLU ses çal!
                        if (hasAud) {
                            audioEngine.playSpecific(items.first().type.pairedAudio())
                            if (items.size > 1) {
                                launch {
                                    delay(Random.nextLong(220L, 420L))
                                    if (isActive) audioEngine.playSpecific(items[1].type.pairedAudio())
                                }
                            }
                        }
                    } else {
                        _uiState.value = _uiState.value.copy(activeDistractors = emptyList())
                        if (hasAud) {
                            audioEngine.playAgeMatchedRandom(isChildPack)
                            if (mode.loadLevel >= 2) {
                                launch {
                                    delay(Random.nextLong(220L, 420L))
                                    if (isActive) audioEngine.playAgeMatchedRandom(isChildPack)
                                }
                            }
                        }
                    }

                    delay(clipDurationMs)
                    _uiState.value = _uiState.value.copy(activeDistractors = emptyList())
                    delay(500L) // Sabit 0.5 sn çeldiriciler arası boşluk (Cassuto et al., 2013)
                }
            }

            trials.forEachIndexed { index, spec ->
                if (!isActive) return@launch
                activeStageMode = spec.distractorMode

                synchronized(currentTrialResponses) {
                    currentTrialResponses.clear()
                    currentTrialSpec = spec
                    currentPresentationUptimeMs = SystemClock.uptimeMillis()
                    currentInStimulusWindow = true
                }

                _uiState.value = _uiState.value.copy(
                    currentStage = spec.stageIndex,
                    stageLabel = spec.distractorMode.stageTitle,
                    progressFraction = index.toFloat() / trials.size.toFloat(),
                    showingStimulus = true,
                    currentSymbol = spec.symbol,
                    feedbackFlash = null
                )

                // Uyaran tam süresi boyunca ekranda kalır (basılınca kaybolmaz)
                delay(spec.stimulusDurationMs)

                synchronized(currentTrialResponses) {
                    currentInStimulusWindow = false
                }
                _uiState.value = _uiState.value.copy(
                    showingStimulus = false,
                    currentSymbol = null
                )

                delay(spec.voidDurationMs)

                val snapshot = synchronized(currentTrialResponses) {
                    TrialRecord(
                        spec = spec,
                        presentationUptimeMs = currentPresentationUptimeMs,
                        responses = currentTrialResponses.toList()
                    )
                }
                recordedTrials.add(snapshot)
            }

            distractorJob?.cancel()
            val elapsedSec = ((SystemClock.uptimeMillis() - sessionStartUptimeMs) / 1000L).toInt().coerceAtLeast(1)
            _uiState.value = _uiState.value.copy(
                isRunning = false,
                isFinished = true,
                progressFraction = 1f,
                showingStimulus = false,
                currentSymbol = null,
                activeDistractors = emptyList()
            )
            withContext(Dispatchers.Main) {
                onCompleted(recordedTrials.toList(), elapsedSec)
            }
        }
    }

    /**
     * Ham MotionEvent.eventTime (uptimeMillis) veya klavye zaman damgası ile kayıt.
     */
    fun registerResponse(eventUptimeMs: Long, fromKeyboard: Boolean, isPractice: Boolean = false) {
        imuEngine.markTapImpulse(eventUptimeMs)
        var feedback: String? = null

        synchronized(currentTrialResponses) {
            val spec = currentTrialSpec ?: return
            val rtMs = (eventUptimeMs - currentPresentationUptimeMs).toDouble().coerceAtLeast(0.0)
            val phase = if (currentInStimulusWindow) ResponsePhase.STIMULUS_WINDOW else ResponsePhase.VOID_WINDOW
            val isRepeat = currentTrialResponses.isNotEmpty()
            val isAnticipatory = !isRepeat && rtMs < 100.0

            currentTrialResponses.add(
                ResponseEvent(
                    uptimeMs = eventUptimeMs,
                    reactionTimeMs = rtMs,
                    phase = phase,
                    isRepeatPress = isRepeat,
                    isAnticipatory = isAnticipatory,
                    fromKeyboard = fromKeyboard
                )
            )

            if (isPractice) {
                feedback = when {
                    isAnticipatory -> "ÇOK ERKEN (<100 ms) • Kartı görüp dokunun"
                    spec.symbol.isTarget && !isRepeat -> "DOĞRU HEDEF • ${rtMs.toInt()} ms"
                    spec.symbol.isTarget && isRepeat -> "TEKRARLI BASIM • Tek kez dokunun"
                    else -> "HEDEF DIŞI • Yalnızca ${activeTargetSymbol.displayName} gördüğünüzde dokunun"
                }
            }
        }

        if (feedback != null) {
            _uiState.value = _uiState.value.copy(feedbackFlash = feedback)
        }
    }

    fun stopSession() {
        distractorJob?.cancel()
        distractorJob = null
        testJob?.cancel()
        testJob = null
        currentTrialSpec = null
        activeStageMode = DistractorMode.NONE_START
        _uiState.value = LiveTestUiState()
    }
}
