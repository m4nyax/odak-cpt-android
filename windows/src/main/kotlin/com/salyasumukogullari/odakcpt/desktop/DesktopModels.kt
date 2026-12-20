package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.ui.graphics.Color

val StudioBlack = Color(0xFF000000)
val StudioSurface = Color(0xFF101012)
val StudioSurfaceAlt = Color(0xFF1A1A1E)
val StudioBorder = Color(0xFF28282E)
val StudioBorderStrong = Color(0xFF4B4B55)
val StudioWhite = Color(0xFFFFFFFF)
val StudioSilver = Color(0xFFC8C8D0)
val StudioMuted = Color(0xFF8A8A94)

const val APP_VERSION = "2.0.0"

enum class DesktopScreen {
    SPLASH,
    TODAY,
    FOCUS,
    HOME,
    TEST,
    REPORT,
    HISTORY,
    TRENDS,
    DISTRACTOR_LAB,
    GAMES_GATE,
    GAMES,
    STUDIO
}

enum class DesktopStimulus(val label: String, val isTarget: Boolean) {
    SOLID_STAR("Dolu Yıldız", true),
    SOLID_DIAMOND("Dolu Elmas", true),
    SOLID_HEXAGON("Dolu Altıgen", true),
    SOLID_TRIANGLE("Dolu Üçgen", true),
    SOLID_CIRCLE("Dolu Daire", true),
    SOLID_SQUARE("Dolu Kare", true),
    SOLID_HEART("Dolu Kalp", true),
    SOLID_PLUS("Dolu Artı", true),
    SOLID_SHIELD("Dolu Kalkan", true),
    SOLID_CROWN("Dolu Taç", true),
    HOLLOW_CIRCLE("Boş Daire", false),
    HOLLOW_SQUARE("Boş Kare", false),
    HOLLOW_TRIANGLE("Boş Üçgen", false),
    HOLLOW_DIAMOND("Boş Elmas", false),
    HOLLOW_HEXAGON("Boş Altıgen", false),
    CROSSED_CIRCLE("Çizili Daire", false),
    CROSSED_SQUARE("Çizili Kare", false),
    RING_DOT("Halka Nokta", false),
    DOUBLE_BAR("Çift Çizgi", false),
    EMPTY_STAR("Boş Yıldız", false)
}

enum class DesktopAudio(val fileName: String, val label: String) {
    GONG_STRIKE("distractor_gong_strike.wav", "Gong Vuruşu"),
    BOWLING_CRASH("distractor_bowling_crash.wav", "Bovling Çarpışı"),
    BIRD_FLOCK("distractor_bird_flock.wav", "3 Kuş Cıvıltısı"),
    AIRPLANE_FLYBY("distractor_airplane_flyby.wav", "Uçak Geçişi"),
    CARTOON_BOING("distractor_cartoon_boing.wav", "Yay / Boing"),
    SCHOOL_BELL("distractor_school_bell.wav", "Okul Zili"),
    METEOR_WHOOSH("distractor_meteor_whoosh.wav", "Kayan Yıldız Islığı"),
    BALLOON_POP("distractor_balloon_pop.wav", "Balon Patlaması"),
    FIREWORK_BOOM("distractor_firework_boom.wav", "Havai Fişek Patlaması"),
    DOG_BARK("distractor_dog_bark.wav", "Köpek Havlaması"),
    BABY_CRY("distractor_baby_cry.wav", "Ağlayan Bebek Tonu"),
    CAR_BRAKE_HORN("distractor_car_brake_horn.wav", "Fren & Klakson"),
    POLICE_SIREN("distractor_police_siren.wav", "Polis Sireni"),
    DOOR_KNOCK("distractor_door_knock.wav", "Kapı Tıklatma"),
    PHONE_NOTIFY("distractor_phone_notify.wav", "Bildirim Chime"),
    PHONE_RING("distractor_phone_ring.wav", "Telefon Zil Sesi"),
    RADAR_PING("distractor_radar_ping.wav", "Radar Sonar Ping"),
    FOOTSTEPS_RUN("distractor_footsteps_run.wav", "Koşan Ayak Sesleri"),
    CAMERA_SHUTTER("distractor_camera_shutter.wav", "Kamera Deklanşörü"),
    CONFETTI_POP("distractor_confetti_pop.wav", "Konfeti Patlaması")
}

data class DesktopSessionRecord(
    val sessionId: String,
    val participantName: String,
    val participantAge: Int,
    val participantGender: String,
    val participantBirthDate: String,
    val targetSymbolLabel: String,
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
    val dPrime: Double
)

data class DesktopSettings(
    val distractorVolume: Float = 0.85f,
    val focusLock: Boolean = true,
    val skippedVersionTag: String = ""
)
