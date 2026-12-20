package com.salyasumukogullari.odakcpt.model

enum class AgeForm(
    val label: String,
    val subtitle: String,
    val trialsPerStage: Int,
    val targetsPerStage: Int,
    val estimatedMinutes: Int,
    val isChildPack: Boolean
) {
    CHILD_6_12(
        label = "Çocuk Formu (6–12 Yaş)",
        subtitle = "8 Aşama • 424 Deneme (%62,3 Hedef) • ~15,2 dk",
        trialsPerStage = 53,
        targetsPerStage = 33,
        estimatedMinutes = 15,
        isChildPack = true
    ),
    ADULT_13_PLUS(
        label = "Ergen & Yetişkin (13+ Yaş)",
        subtitle = "8 Aşama • 472 Deneme (%57,6 Hedef) • ~18,2 dk",
        trialsPerStage = 59,
        targetsPerStage = 34,
        estimatedMinutes = 18,
        isChildPack = false
    ),
    QUICK_SCREENING(
        label = "Hızlı d-CPT Tarama",
        subtitle = "8 Aşama • 80 Deneme (%60 Hedef) • ~3 dk",
        trialsPerStage = 10,
        targetsPerStage = 6,
        estimatedMinutes = 3,
        isChildPack = false
    )
}

enum class DistractorMode(
    val stageTitle: String,
    val category: DistractorCategory,
    val loadLevel: Int
) {
    NONE_START("Aşama 1 • Çeldiricisiz Baz", DistractorCategory.NONE, 0),
    VISUAL_LOW("Aşama 2 • Görsel Çeldirici (Tekli)", DistractorCategory.VISUAL, 1),
    VISUAL_HIGH("Aşama 3 • Görsel Çeldirici (Çiftli)", DistractorCategory.VISUAL, 2),
    AUDITORY_LOW("Aşama 4 • İşitsel Çeldirici (Tekli)", DistractorCategory.AUDITORY, 1),
    AUDITORY_HIGH("Aşama 5 • İşitsel Çeldirici (Çiftli)", DistractorCategory.AUDITORY, 2),
    COMBINED_LOW("Aşama 6 • Birleşik Çeldirici (Tekli)", DistractorCategory.COMBINED, 1),
    COMBINED_HIGH("Aşama 7 • Birleşik Çeldirici (Çiftli)", DistractorCategory.COMBINED, 2),
    NONE_END("Aşama 8 • Çeldiricisiz Kapanış", DistractorCategory.NONE, 0)
}

enum class DistractorCategory(val label: String) {
    NONE("Çeldiricisiz"),
    VISUAL("Görsel"),
    AUDITORY("İşitsel"),
    COMBINED("Birleşik")
}

enum class ParticipantGender(val label: String) {
    UNSPECIFIED("Belirtilmedi"),
    FEMALE("Kadın / Kız"),
    MALE("Erkek")
}

enum class StimulusSymbol(val label: String, val isTarget: Boolean, val displayName: String) {
    TARGET_FILLED_STAR("Hedef: Dolu Yıldız", true, "Dolu Yıldız"),
    TARGET_FILLED_HEART("Hedef: Dolu Kalp", true, "Dolu Kalp"),
    TARGET_FILLED_MOON("Hedef: Hilal Ay", true, "Hilal Ay"),
    TARGET_FILLED_HEXAGON("Hedef: Dolu Altıgen", true, "Dolu Altıgen"),
    TARGET_FILLED_DIAMOND("Hedef: Dolu Elmas", true, "Dolu Elmas"),
    TARGET_FILLED_BOLT("Hedef: Dolu Şimşek", true, "Dolu Şimşek"),
    TARGET_FILLED_CROWN("Hedef: Dolu Taç", true, "Dolu Taç"),
    TARGET_FILLED_LEAF("Hedef: Dolu Yaprak", true, "Dolu Yaprak"),
    TARGET_FILLED_SHIELD("Hedef: Dolu Kalkan", true, "Dolu Kalkan"),
    TARGET_FILLED_BULLSEYE("Hedef: Dolu Hedef", true, "Dolu Hedef"),
    NON_TARGET_HOLLOW_STAR("Hedef Dışı: Boş Yıldız", false, "Boş Yıldız"),
    NON_TARGET_DIAMOND_GRID("Hedef Dışı: Çift Elmas", false, "Çift Elmas"),
    NON_TARGET_CROSS_SHIELD("Hedef Dışı: Çarpı Kalkan", false, "Çarpı Kalkan"),
    NON_TARGET_TRIANGLE_INV("Hedef Dışı: Ters Üçgen", false, "Ters Üçgen"),
    NON_TARGET_RING_DOT("Hedef Dışı: Halka Nokta", false, "Halka Nokta"),
    NON_TARGET_SQUARE_FRAME("Hedef Dışı: Çizgili Kare", false, "Çizgili Kare"),
    NON_TARGET_DASHED_CIRCLE("Hedef Dışı: Kesik Çember", false, "Kesik Çember"),
    NON_TARGET_ARROWS_X("Hedef Dışı: Çapraz X", false, "Çapraz X"),
    NON_TARGET_HOURGLASS("Hedef Dışı: Kum Saati", false, "Kum Saati"),
    NON_TARGET_PLUS_FRAME("Hedef Dışı: Artı İşareti", false, "Artı İşareti")
}

enum class VisualDistractorType(val label: String, val childFocused: Boolean) {
    FLYING_PLANE("Uçan Uçak", true),
    THREE_BIRDS("3 Kuş Sürüsü", true),
    BOWLING_BALL("Bovling Topu", true),
    BOUNCING_BALL("Zıplayan Top", true),
    RINGING_GONG("Titreyen Gong", true),
    METEOR_SHOWER("Kayan Yıldızlar", true),
    FAKE_NOTIFICATION("Sahte Mesaj Bildirimi", false),
    POLICE_FLASHER("Polis Çakar Işığı", false),
    SPINNING_RADAR("Dönen Radar / Saat", false),
    RUNNING_FIGURE("Koşan Silüet", false),
    RINGING_PHONE("Titreyen Arama", false),
    CAMERA_FLASH("Flaş & Şok Dalgası", false),
    COLOR_BALLOON("Renkli Uçan Balon", true),
    FIREWORK_BURST("Havai Fişek", true),
    PAPER_CONFETTI("Konfeti Yağmuru", false),
    SIREN_CAR("Polis Arabası", false)
}

enum class AudioDistractorType(val label: String, val childFocused: Boolean) {
    GONG_STRIKE("Gong Vuruşu", true),
    BOWLING_CRASH("Bovling Çarpışı", true),
    BIRD_FLOCK("3 Kuş Cıvıltısı", true),
    AIRPLANE_FLYBY("Uçak Geçişi", true),
    CARTOON_BOING("Yay / Boing", true),
    SCHOOL_BELL("Okul Zili", true),
    METEOR_WHOOSH("Kayan Yıldız Islığı", true),
    BALLOON_POP("Balon Patlaması", true),
    FIREWORK_BOOM("Havai Fişek Patlaması", true),
    DOG_BARK("Köpek Havlaması", false),
    BABY_CRY("Ağlayan Bebek Tonu", false),
    CAR_BRAKE_HORN("Fren & Klakson", false),
    POLICE_SIREN("Polis Sireni", false),
    DOOR_KNOCK("Kapı Tıklatma", false),
    PHONE_NOTIFY("Bildirim + Titreşim", false),
    PHONE_RING("Telefon Zil Sesi", false),
    RADAR_PING("Radar Sonar Ping", false),
    FOOTSTEPS_RUN("Koşan Ayak Sesleri", false),
    CAMERA_SHUTTER("Kamera Deklanşörü", false),
    CONFETTI_POP("Konfeti Patlaması", false)
}

fun VisualDistractorType.pairedAudio(): AudioDistractorType = when (this) {
    VisualDistractorType.FLYING_PLANE -> AudioDistractorType.AIRPLANE_FLYBY
    VisualDistractorType.THREE_BIRDS -> AudioDistractorType.BIRD_FLOCK
    VisualDistractorType.BOWLING_BALL -> AudioDistractorType.BOWLING_CRASH
    VisualDistractorType.BOUNCING_BALL -> AudioDistractorType.CARTOON_BOING
    VisualDistractorType.RINGING_GONG -> AudioDistractorType.GONG_STRIKE
    VisualDistractorType.METEOR_SHOWER -> AudioDistractorType.METEOR_WHOOSH
    VisualDistractorType.FAKE_NOTIFICATION -> AudioDistractorType.PHONE_NOTIFY
    VisualDistractorType.POLICE_FLASHER -> AudioDistractorType.POLICE_SIREN
    VisualDistractorType.SPINNING_RADAR -> AudioDistractorType.RADAR_PING
    VisualDistractorType.RUNNING_FIGURE -> AudioDistractorType.FOOTSTEPS_RUN
    VisualDistractorType.RINGING_PHONE -> AudioDistractorType.PHONE_RING
    VisualDistractorType.CAMERA_FLASH -> AudioDistractorType.CAMERA_SHUTTER
    VisualDistractorType.COLOR_BALLOON -> AudioDistractorType.BALLOON_POP
    VisualDistractorType.FIREWORK_BURST -> AudioDistractorType.FIREWORK_BOOM
    VisualDistractorType.PAPER_CONFETTI -> AudioDistractorType.CONFETTI_POP
    VisualDistractorType.SIREN_CAR -> AudioDistractorType.CAR_BRAKE_HORN
}

enum class SleepQuality(val label: String) { GOOD("İyi"), MODERATE("Orta"), POOR("Yetersiz") }
enum class HungerState(val label: String) { FED("Tok / Dengeli"), HUNGRY("Aç") }
enum class AmbientNoise(val label: String) { QUIET("Sessiz"), MODERATE("Orta"), NOISY("Gürültülü") }
enum class MountMode(val label: String) { DESK_STAND("Masa / Stand"), HANDHELD("Elde Tutuş") }
enum class InputModality(val label: String) { TOUCHSCREEN("Dokunmatik Ekran"), EXTERNAL_KEYBOARD("Harici Klavye"), MIXED("Karma") }

data class PreSessionContext(
    val sleepQuality: SleepQuality = SleepQuality.GOOD,
    val hungerState: HungerState = HungerState.FED,
    val ambientNoise: AmbientNoise = AmbientNoise.QUIET,
    val mountMode: MountMode = MountMode.DESK_STAND,
    val cameraTrackingEnabled: Boolean = false,
    val imuTrackingEnabled: Boolean = true,
    val note: String = ""
)

data class DeviceTelemetryMeta(
    val deviceModel: String,
    val refreshRateHz: Float,
    val inputModality: InputModality,
    val bluetoothAudioDetected: Boolean
)

data class SensorSummary(
    val cameraEnabled: Boolean = false,
    val totalCameraFrames: Int = 0,
    val offScreenFrames: Int = 0,
    val offScreenPercent: Double = 0.0,
    val headTurnEvents: Int = 0,
    val imuEnabled: Boolean = false,
    val mountMode: MountMode = MountMode.DESK_STAND,
    val motorRestlessnessIndex: Double = 0.0,
    val axisSkewnessScore: Double = 0.0,
    val directionReversalsPerMin: Double = 0.0
)

enum class ResponsePhase { STIMULUS_WINDOW, VOID_WINDOW }

data class ResponseEvent(
    val uptimeMs: Long,
    val reactionTimeMs: Double,
    val phase: ResponsePhase,
    val isRepeatPress: Boolean,
    val isAnticipatory: Boolean, // <100 ms perseverasyon
    val fromKeyboard: Boolean
)

data class TrialSpec(
    val globalIndex: Int,
    val stageIndex: Int,
    val trialInStage: Int,
    val distractorMode: DistractorMode,
    val symbol: StimulusSymbol,
    val stimulusDurationMs: Long,
    val voidDurationMs: Long
)

data class TrialRecord(
    val spec: TrialSpec,
    val presentationUptimeMs: Long,
    val responses: List<ResponseEvent>
)

enum class PerformanceLevel(val label: String, val badgeCode: String) {
    LEVEL_1_GOOD("İyi Performans", "SEVİYE 1 • İYİ"),
    LEVEL_2_STANDARD("Standart Aralık", "SEVİYE 2 • STANDART"),
    LEVEL_3_WEAK("Zayıf Performans", "SEVİYE 3 • ZAYIF"),
    LEVEL_4_DIFFICULTY("Belirgin Zorlanma", "SEVİYE 4 • ZORLANMA")
}

enum class SeverityBand(val code: String) {
    NONE("—"),
    S1_LOW("S1 (Hafif)"),
    S2_MODERATE("S2 (Orta)"),
    S3_HIGH("S3 (Yüksek)"),
    S4_EXTREME("S4 (Çok Yüksek)")
}

data class IndexSummary(
    val name: String,
    val scorePercent: Double,
    val zScoreEstimate: Double,
    val level: PerformanceLevel,
    val severity: SeverityBand,
    val description: String
)

data class ValidityAssessment(
    val isValid: Boolean,
    val statusLabel: String,
    val anticipatoryPercent: Double,
    val flags: List<String>
)

data class SdtMetrics(
    val dPrime: Double,
    val criterionC: Double,
    val responseStyleLabel: String,
    val perseverationCount: Int,
    val hrtBlockSlopeMs: Double,
    val hrtShortIsiMs: Double,
    val hrtMediumIsiMs: Double,
    val hrtLongIsiMs: Double,
    val hrtIsiChangeMs: Double
)

data class StageMetrics(
    val stageIndex: Int,
    val distractorMode: DistractorMode,
    val targetCount: Int,
    val nonTargetCount: Int,
    val attentionPercent: Double,
    val timelinessPercent: Double,
    val impulsivityPercent: Double,
    val hyperactivityPercent: Double,
    val meanRtMs: Double
)

data class DistractorSensitivity(
    val baselineAttention: Double,
    val visualDelta: Double,
    val auditoryDelta: Double,
    val combinedDelta: Double,
    val visualRtDeltaMs: Double,
    val auditoryRtDeltaMs: Double,
    val combinedRtDeltaMs: Double,
    val mostSensitiveChannel: String
)

data class LongitudinalDelta(
    val previousSessionId: String,
    val sameDeviceMatch: Boolean,
    val attentionDelta: Double,
    val rtDeltaMs: Double,
    val rciScore: Double,
    val interpretation: String
)

data class SessionReport(
    val sessionId: String,
    val participantName: String,
    val participantAge: Int,
    val participantGender: ParticipantGender = ParticipantGender.UNSPECIFIED,
    val participantBirthDate: String = "",
    val targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR,
    val ageForm: AgeForm,
    val timestampEpochMs: Long,
    val totalDurationSec: Int,
    val preContext: PreSessionContext,
    val deviceMeta: DeviceTelemetryMeta,
    val validity: ValidityAssessment,
    val attention: IndexSummary,
    val timeliness: IndexSummary,
    val impulsivity: IndexSummary,
    val hyperactivity: IndexSummary,
    val sdt: SdtMetrics,
    val omissionErrors: Int,
    val commissionErrors: Int,
    val repeatHyperErrors: Int,
    val wrongKeyErrors: Int = 0,
    val focusLossEvents: Int = 0,
    val meanReactionTimeMs: Double,
    val medianReactionTimeMs: Double,
    val sdReactionTimeMs: Double,
    val cvReactionTimePercent: Double,
    val fatigueDropPercent: Double,
    val stageMetrics: List<StageMetrics>,
    val distractorSensitivity: DistractorSensitivity,
    val sensorSummary: SensorSummary,
    val longitudinalDelta: LongitudinalDelta?,
    val clinicalNotes: List<String>,
    val rawTrials: List<TrialRecord> = emptyList()
)
