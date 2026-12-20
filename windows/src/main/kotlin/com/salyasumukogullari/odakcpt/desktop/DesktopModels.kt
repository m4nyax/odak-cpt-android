package com.salyasumukogullari.odakcpt.desktop

import java.util.UUID

const val APP_VERSION = "2.3.0"

enum class DesktopScreen {
    SPLASH,
    TODAY,
    FOCUS,
    HOME,
    CALIBRATION,
    PRACTICE,
    TEST,
    REPORT,
    HISTORY,
    TRENDS,
    DISTRACTOR_LAB,
    GAMES_GATE,
    GAMES,
    PRIVACY,
    STUDIO
}

enum class DesktopAgeForm(
    val label: String,
    val subtitle: String,
    val trialsPerStage: Int,
    val targetsPerStage: Int,
    val estimatedMinutes: Int,
    val isChildPack: Boolean
) {
    CHILD_6_12(
        label = "Çocuk Formu (6–12 Yaş)",
        subtitle = "8 Aşama • 424 Deneme (%62,3 Hedef) • ~15 dk",
        trialsPerStage = 53,
        targetsPerStage = 33,
        estimatedMinutes = 15,
        isChildPack = true
    ),
    ADULT_13_PLUS(
        label = "Ergen & Yetişkin (13+ Yaş)",
        subtitle = "8 Aşama • 472 Deneme (%57,6 Hedef) • ~18 dk",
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

enum class DesktopDistractorCategory(val label: String) {
    NONE("Çeldiricisiz"),
    VISUAL("Görsel"),
    AUDITORY("İşitsel"),
    COMBINED("Birleşik")
}

enum class DesktopDistractorMode(
    val stageTitle: String,
    val category: DesktopDistractorCategory,
    val loadLevel: Int
) {
    NONE_START("Aşama 1 • Çeldiricisiz Baz", DesktopDistractorCategory.NONE, 0),
    VISUAL_LOW("Aşama 2 • Görsel Çeldirici (Tekli)", DesktopDistractorCategory.VISUAL, 1),
    VISUAL_HIGH("Aşama 3 • Görsel Çeldirici (Çiftli)", DesktopDistractorCategory.VISUAL, 2),
    AUDITORY_LOW("Aşama 4 • İşitsel Çeldirici (Tekli)", DesktopDistractorCategory.AUDITORY, 1),
    AUDITORY_HIGH("Aşama 5 • İşitsel Çeldirici (Çiftli)", DesktopDistractorCategory.AUDITORY, 2),
    COMBINED_LOW("Aşama 6 • Birleşik Çeldirici (Tekli)", DesktopDistractorCategory.COMBINED, 1),
    COMBINED_HIGH("Aşama 7 • Birleşik Çeldirici (Çiftli)", DesktopDistractorCategory.COMBINED, 2),
    NONE_END("Aşama 8 • Çeldiricisiz Kapanış", DesktopDistractorCategory.NONE, 0)
}

enum class DesktopGender(val label: String) {
    UNSPECIFIED("Belirtilmedi"),
    FEMALE("Kadın / Kız"),
    MALE("Erkek")
}

enum class DesktopStimulus(val displayName: String, val isTarget: Boolean) {
    // 10 Dolu Hedef Şekil (Android ile birebir aynı set)
    TARGET_FILLED_STAR("Dolu Yıldız", true),
    TARGET_FILLED_HEART("Dolu Kalp", true),
    TARGET_FILLED_MOON("Hilal Ay", true),
    TARGET_FILLED_HEXAGON("Dolu Altıgen", true),
    TARGET_FILLED_DIAMOND("Dolu Elmas", true),
    TARGET_FILLED_BOLT("Dolu Şimşek", true),
    TARGET_FILLED_CROWN("Dolu Taç", true),
    TARGET_FILLED_LEAF("Dolu Yaprak", true),
    TARGET_FILLED_SHIELD("Dolu Kalkan", true),
    TARGET_FILLED_BULLSEYE("Dolu Hedef", true),

    // 10 Hedef-Dışı Şekil
    NON_TARGET_HOLLOW_STAR("Boş Yıldız", false),
    NON_TARGET_DIAMOND_GRID("Çift Elmas", false),
    NON_TARGET_CROSS_SHIELD("Çarpı Kalkan", false),
    NON_TARGET_TRIANGLE_INV("Ters Üçgen", false),
    NON_TARGET_RING_DOT("Halka Nokta", false),
    NON_TARGET_SQUARE_FRAME("Çizgili Kare", false),
    NON_TARGET_DASHED_CIRCLE("Kesik Çember", false),
    NON_TARGET_ARROWS_X("Çapraz X", false),
    NON_TARGET_HOURGLASS("Kum Saati", false),
    NON_TARGET_PLUS_FRAME("Artı İşareti", false)
}

enum class DesktopAudio(val fileName: String, val label: String, val childFocused: Boolean) {
    GONG_STRIKE("distractor_gong_strike.wav", "Gong Vuruşu", true),
    BOWLING_CRASH("distractor_bowling_crash.wav", "Bovling Çarpışı", true),
    BIRD_FLOCK("distractor_bird_flock.wav", "3 Kuş Cıvıltısı", true),
    AIRPLANE_FLYBY("distractor_airplane_flyby.wav", "Uçak Geçişi", true),
    CARTOON_BOING("distractor_cartoon_boing.wav", "Yay / Boing", true),
    SCHOOL_BELL("distractor_school_bell.wav", "Okul Zili", true),
    METEOR_WHOOSH("distractor_meteor_whoosh.wav", "Kayan Yıldız Islığı", true),
    BALLOON_POP("distractor_balloon_pop.wav", "Balon Patlaması", true),
    FIREWORK_BOOM("distractor_firework_boom.wav", "Havai Fişek Patlaması", true),
    DOG_BARK("distractor_dog_bark.wav", "Köpek Havlaması", false),
    BABY_CRY("distractor_baby_cry.wav", "Ağlayan Bebek Tonu", false),
    CAR_BRAKE_HORN("distractor_car_brake_horn.wav", "Fren & Klakson", false),
    POLICE_SIREN("distractor_police_siren.wav", "Polis Sireni", false),
    DOOR_KNOCK("distractor_door_knock.wav", "Kapı Tıklatma", false),
    PHONE_NOTIFY("distractor_phone_notify.wav", "Bildirim Chime", false),
    PHONE_RING("distractor_phone_ring.wav", "Telefon Zil Sesi", false),
    RADAR_PING("distractor_radar_ping.wav", "Radar Sonar Ping", false),
    FOOTSTEPS_RUN("distractor_footsteps_run.wav", "Koşan Ayak Sesleri", false),
    CAMERA_SHUTTER("distractor_camera_shutter.wav", "Kamera Deklanşörü", false),
    CONFETTI_POP("distractor_confetti_pop.wav", "Konfeti Patlaması", false)
}

enum class DesktopVisualDistractor(val label: String, val childFocused: Boolean) {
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

fun DesktopVisualDistractor.pairedAudio(): DesktopAudio = when (this) {
    DesktopVisualDistractor.FLYING_PLANE -> DesktopAudio.AIRPLANE_FLYBY
    DesktopVisualDistractor.THREE_BIRDS -> DesktopAudio.BIRD_FLOCK
    DesktopVisualDistractor.BOWLING_BALL -> DesktopAudio.BOWLING_CRASH
    DesktopVisualDistractor.BOUNCING_BALL -> DesktopAudio.CARTOON_BOING
    DesktopVisualDistractor.RINGING_GONG -> DesktopAudio.GONG_STRIKE
    DesktopVisualDistractor.METEOR_SHOWER -> DesktopAudio.METEOR_WHOOSH
    DesktopVisualDistractor.FAKE_NOTIFICATION -> DesktopAudio.PHONE_NOTIFY
    DesktopVisualDistractor.POLICE_FLASHER -> DesktopAudio.POLICE_SIREN
    DesktopVisualDistractor.SPINNING_RADAR -> DesktopAudio.RADAR_PING
    DesktopVisualDistractor.RUNNING_FIGURE -> DesktopAudio.FOOTSTEPS_RUN
    DesktopVisualDistractor.RINGING_PHONE -> DesktopAudio.PHONE_RING
    DesktopVisualDistractor.CAMERA_FLASH -> DesktopAudio.CAMERA_SHUTTER
    DesktopVisualDistractor.COLOR_BALLOON -> DesktopAudio.BALLOON_POP
    DesktopVisualDistractor.FIREWORK_BURST -> DesktopAudio.FIREWORK_BOOM
    DesktopVisualDistractor.PAPER_CONFETTI -> DesktopAudio.CONFETTI_POP
    DesktopVisualDistractor.SIREN_CAR -> DesktopAudio.CAR_BRAKE_HORN
}

data class ActiveDesktopVisualDistractor(
    val id: Int,
    val type: DesktopVisualDistractor,
    val zone: Int,
    val startEpochMs: Long,
    val durationMs: Long,
    val messageText: String = "",
    val scaleFactor: Float = 1.0f
)

enum class DesktopSleepQuality(val label: String) { GOOD("İyi"), MODERATE("Orta"), POOR("Yetersiz") }
enum class DesktopHungerState(val label: String) { FED("Tok / Dengeli"), HUNGRY("Aç") }
enum class DesktopAmbientNoise(val label: String) { QUIET("Sessiz"), MODERATE("Orta"), NOISY("Gürültülü") }

data class DesktopPreContext(
    val sleepQuality: DesktopSleepQuality = DesktopSleepQuality.GOOD,
    val hungerState: DesktopHungerState = DesktopHungerState.FED,
    val ambientNoise: DesktopAmbientNoise = DesktopAmbientNoise.QUIET,
    val note: String = ""
)

enum class DesktopResponsePhase { STIMULUS_WINDOW, VOID_WINDOW }

data class DesktopResponseEvent(
    val uptimeMs: Long,
    val reactionTimeMs: Double,
    val phase: DesktopResponsePhase,
    val isRepeatPress: Boolean,
    val isAnticipatory: Boolean,
    val fromKeyboard: Boolean
)

data class DesktopTrialSpec(
    val globalIndex: Int,
    val stageIndex: Int,
    val trialInStage: Int,
    val distractorMode: DesktopDistractorMode,
    val symbol: DesktopStimulus,
    val stimulusDurationMs: Long,
    val voidDurationMs: Long
)

data class DesktopTrialRecord(
    val spec: DesktopTrialSpec,
    val presentationUptimeMs: Long,
    val responses: List<DesktopResponseEvent>
)

enum class DesktopPerformanceLevel(val label: String, val badgeCode: String) {
    LEVEL_1_GOOD("İyi Performans", "SEVİYE 1 • İYİ"),
    LEVEL_2_STANDARD("Standart Aralık", "SEVİYE 2 • STANDART"),
    LEVEL_3_WEAK("Zayıf Performans", "SEVİYE 3 • ZAYIF"),
    LEVEL_4_DIFFICULTY("Belirgin Zorlanma", "SEVİYE 4 • ZORLANMA")
}

enum class DesktopSeverityBand(val code: String) {
    NONE("—"),
    S1_LOW("S1 (Hafif)"),
    S2_MODERATE("S2 (Orta)"),
    S3_HIGH("S3 (Yüksek)"),
    S4_EXTREME("S4 (Çok Yüksek)")
}

data class DesktopIndexSummary(
    val name: String,
    val scorePercent: Double,
    val zScoreEstimate: Double,
    val level: DesktopPerformanceLevel,
    val severity: DesktopSeverityBand,
    val description: String
)

data class DesktopValidityAssessment(
    val isValid: Boolean,
    val statusLabel: String,
    val anticipatoryPercent: Double,
    val flags: List<String>
)

data class DesktopSdtMetrics(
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

data class DesktopStageMetrics(
    val stageIndex: Int,
    val distractorMode: DesktopDistractorMode,
    val targetCount: Int,
    val nonTargetCount: Int,
    val attentionPercent: Double,
    val timelinessPercent: Double,
    val impulsivityPercent: Double,
    val hyperactivityPercent: Double,
    val meanRtMs: Double
)

data class DesktopDistractorSensitivity(
    val baselineAttention: Double,
    val visualDelta: Double,
    val auditoryDelta: Double,
    val combinedDelta: Double,
    val visualRtDeltaMs: Double,
    val auditoryRtDeltaMs: Double,
    val combinedRtDeltaMs: Double,
    val mostSensitiveChannel: String
)

data class DesktopLongitudinalDelta(
    val previousSessionId: String,
    val attentionDelta: Double,
    val rtDeltaMs: Double,
    val rciScore: Double,
    val interpretation: String
)

data class DesktopSessionReport(
    val sessionId: String,
    val participantName: String,
    val participantAge: Int,
    val participantGender: DesktopGender,
    val participantBirthDate: String,
    val targetSymbol: DesktopStimulus,
    val ageForm: DesktopAgeForm,
    val timestampEpochMs: Long,
    val totalDurationSec: Int,
    val preContext: DesktopPreContext,
    val validity: DesktopValidityAssessment,
    val attention: DesktopIndexSummary,
    val timeliness: DesktopIndexSummary,
    val impulsivity: DesktopIndexSummary,
    val hyperactivity: DesktopIndexSummary,
    val sdt: DesktopSdtMetrics,
    val omissionErrors: Int,
    val commissionErrors: Int,
    val repeatHyperErrors: Int,
    val wrongKeyErrors: Int = 0,
    val focusLossCount: Int = 0,
    val meanReactionTimeMs: Double,
    val medianReactionTimeMs: Double,
    val sdReactionTimeMs: Double,
    val cvReactionTimePercent: Double,
    val fatigueDropPercent: Double,
    val stageMetrics: List<DesktopStageMetrics>,
    val distractorSensitivity: DesktopDistractorSensitivity,
    val longitudinalDelta: DesktopLongitudinalDelta?,
    val clinicalNotes: List<String>,
    val rawTrials: List<DesktopTrialRecord> = emptyList()
)

data class DesktopSessionRecord(
    val sessionId: String,
    val participantName: String,
    val participantAge: Int,
    val participantGender: String,
    val participantBirthDate: String,
    val targetSymbolLabel: String,
    val ageFormLabel: String = "Hızlı d-CPT Tarama",
    val timestampEpochMs: Long,
    val totalTrials: Int,
    val targetHits: Int,
    val omissions: Int,
    val commissions: Int,
    val attentionScore: Double,
    val timelinessScore: Double,
    val impulsivityScore: Double,
    val hyperactivityScore: Double,
    val meanRtMs: Double,
    val dPrime: Double,
    val criterionC: Double = 0.0,
    val validityLabel: String = "GEÇERLİ OTURUM",
    val mostSensitiveChannel: String = "Dengeli"
)

data class DesktopParticipantProfile(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String,
    val gender: DesktopGender = DesktopGender.UNSPECIFIED,
    val birthDate: String = "",
    val age: Int = 22
)

data class DesktopSettings(
    val distractorVolume: Float = 0.85f,
    val focusLock: Boolean = true,
    val colorblindSafeMode: Boolean = false,
    val largeTextMode: Boolean = false,
    val lockTargetSymbol: Boolean = false,
    val minimizeToTray: Boolean = true,
    val lastTargetSymbolName: String = "",
    val skippedVersionTag: String = ""
)
