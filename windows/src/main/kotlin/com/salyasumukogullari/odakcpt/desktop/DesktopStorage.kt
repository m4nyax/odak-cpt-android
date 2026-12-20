package com.salyasumukogullari.odakcpt.desktop

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

/**
 * Odak v2.1.0 Windows — %100 Yerel Depolama (%APPDATA%\Odak\).
 * Oturum arşivi, katılımcı profilleri, oyun istatistikleri, tuzlu SHA-256 PIN kilidi,
 * tek dosya JSON yedekleme/geri yükleme ve KVKK kalıcı silme.
 */
object DesktopStorage {
    private val baseDir: File by lazy {
        val appData = System.getenv("APPDATA")
        val dir = if (!appData.isNullOrBlank()) {
            File(appData, "Odak")
        } else {
            File(System.getProperty("user.home"), ".odak")
        }
        dir.apply { mkdirs() }
    }

    // Eski v2.0.0 klasörü ile geriye dönük uyumluluk
    private val legacyDir: File by lazy {
        val appData = System.getenv("APPDATA")
        if (!appData.isNullOrBlank()) File(appData, "OdakCPT")
        else File(System.getProperty("user.home"), ".odakcpt")
    }

    private val historyFile: File get() = File(baseDir, "history.json")
    private val legacyHistoryFile: File get() = File(legacyDir, "history.json")
    private val settingsFile: File get() = File(baseDir, "settings.json")
    private val legacySettingsFile: File get() = File(legacyDir, "settings.json")
    private val profilesFile: File get() = File(baseDir, "profiles.json")
    private val gameStatsFile: File get() = File(baseDir, "game_stats.json")
    private val securityFile: File get() = File(baseDir, "security.json")

    // ===================== AYARLAR =====================
    fun loadSettings(): DesktopSettings {
        return runCatching {
            val f = when {
                settingsFile.exists() -> settingsFile
                legacySettingsFile.exists() -> legacySettingsFile
                else -> return DesktopSettings()
            }
            val o = JSONObject(f.readText(Charsets.UTF_8))
            DesktopSettings(
                distractorVolume = o.optDouble("distractorVolume", 0.85).toFloat().coerceIn(0f, 1f),
                focusLock = o.optBoolean("focusLock", true),
                colorblindSafeMode = o.optBoolean("colorblindSafeMode", false),
                largeTextMode = o.optBoolean("largeTextMode", false),
                lockTargetSymbol = o.optBoolean("lockTargetSymbol", false),
                minimizeToTray = o.optBoolean("minimizeToTray", true),
                lastTargetSymbolName = o.optString("lastTargetSymbolName", ""),
                skippedVersionTag = o.optString("skippedVersionTag", "")
            )
        }.getOrDefault(DesktopSettings())
    }

    fun saveSettings(s: DesktopSettings) {
        val o = JSONObject().apply {
            put("distractorVolume", s.distractorVolume.toDouble())
            put("focusLock", s.focusLock)
            put("colorblindSafeMode", s.colorblindSafeMode)
            put("largeTextMode", s.largeTextMode)
            put("lockTargetSymbol", s.lockTargetSymbol)
            put("minimizeToTray", s.minimizeToTray)
            put("lastTargetSymbolName", s.lastTargetSymbolName)
            put("skippedVersionTag", s.skippedVersionTag)
        }
        settingsFile.writeText(o.toString(2), Charsets.UTF_8)
    }

    // ===================== OTURUM ARŞİVİ =====================
    fun saveRecord(r: DesktopSessionRecord) {
        val arr = loadHistoryArray()
        val o = JSONObject().apply {
            put("sessionId", r.sessionId)
            put("participantName", r.participantName)
            put("participantAge", r.participantAge)
            put("participantGender", r.participantGender)
            put("participantBirthDate", r.participantBirthDate)
            put("targetSymbolLabel", r.targetSymbolLabel)
            put("ageFormLabel", r.ageFormLabel)
            put("timestampEpochMs", r.timestampEpochMs)
            put("totalTrials", r.totalTrials)
            put("targetHits", r.targetHits)
            put("omissions", r.omissions)
            put("commissions", r.commissions)
            put("attentionScore", r.attentionScore)
            put("timelinessScore", r.timelinessScore)
            put("impulsivityScore", r.impulsivityScore)
            put("hyperactivityScore", r.hyperactivityScore)
            put("meanRtMs", r.meanRtMs)
            put("dPrime", r.dPrime)
            put("criterionC", r.criterionC)
            put("validityLabel", r.validityLabel)
            put("mostSensitiveChannel", r.mostSensitiveChannel)
        }
        arr.put(o)
        historyFile.writeText(arr.toString(2), Charsets.UTF_8)
    }

    fun deleteRecord(sessionId: String) {
        val arr = loadHistoryArray()
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("sessionId") != sessionId) next.put(o)
        }
        historyFile.writeText(next.toString(2), Charsets.UTF_8)
    }

    fun listRecords(): List<DesktopSessionRecord> {
        val arr = loadHistoryArray()
        val out = mutableListOf<DesktopSessionRecord>()
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                DesktopSessionRecord(
                    sessionId = o.optString("sessionId"),
                    participantName = o.optString("participantName", "Katılımcı"),
                    participantAge = o.optInt("participantAge", 18),
                    participantGender = o.optString("participantGender", "Belirtilmedi"),
                    participantBirthDate = o.optString("participantBirthDate", ""),
                    targetSymbolLabel = o.optString("targetSymbolLabel", "Dolu Yıldız"),
                    ageFormLabel = o.optString("ageFormLabel", "Hızlı d-CPT Tarama"),
                    timestampEpochMs = o.optLong("timestampEpochMs"),
                    totalTrials = o.optInt("totalTrials"),
                    targetHits = o.optInt("targetHits"),
                    omissions = o.optInt("omissions"),
                    commissions = o.optInt("commissions"),
                    attentionScore = o.optDouble("attentionScore"),
                    timelinessScore = o.optDouble("timelinessScore"),
                    impulsivityScore = o.optDouble("impulsivityScore"),
                    hyperactivityScore = o.optDouble("hyperactivityScore"),
                    meanRtMs = o.optDouble("meanRtMs"),
                    dPrime = o.optDouble("dPrime"),
                    criterionC = o.optDouble("criterionC", 0.0),
                    validityLabel = o.optString("validityLabel", "GEÇERLİ OTURUM"),
                    mostSensitiveChannel = o.optString("mostSensitiveChannel", "Dengeli")
                )
            )
        }
        return out
    }

    private fun loadHistoryArray(): JSONArray {
        return runCatching {
            val f = when {
                historyFile.exists() -> historyFile
                legacyHistoryFile.exists() -> legacyHistoryFile
                else -> return JSONArray()
            }
            JSONArray(f.readText(Charsets.UTF_8))
        }.getOrDefault(JSONArray())
    }

    // ===================== ÇOKLU KATILIMCI PROFİLLERİ =====================
    fun listProfiles(): List<DesktopParticipantProfile> {
        return runCatching {
            if (!profilesFile.exists()) return emptyList()
            val arr = JSONArray(profilesFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val gName = o.optString("gender", DesktopGender.UNSPECIFIED.name)
                    val g = DesktopGender.entries.firstOrNull { it.name == gName } ?: DesktopGender.UNSPECIFIED
                    add(
                        DesktopParticipantProfile(
                            id = o.optString("id", UUID.randomUUID().toString().take(8)),
                            name = o.optString("name", "Katılımcı"),
                            gender = g,
                            birthDate = o.optString("birthDate", ""),
                            age = o.optInt("age", 22)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveProfile(profile: DesktopParticipantProfile) {
        val clean = profile.name.trim()
        if (clean.isEmpty()) return
        val existing = listProfiles().filterNot { it.name.equals(clean, ignoreCase = true) }.toMutableList()
        existing.add(0, profile.copy(name = clean))
        persistProfiles(existing.take(10))
    }

    fun deleteProfile(id: String) {
        persistProfiles(listProfiles().filterNot { it.id == id })
    }

    private fun persistProfiles(list: List<DesktopParticipantProfile>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("gender", p.gender.name)
                    put("birthDate", p.birthDate)
                    put("age", p.age)
                }
            )
        }
        profilesFile.writeText(arr.toString(2), Charsets.UTF_8)
    }

    // ===================== OYUN İSTATİSTİKLERİ (AYRI DEPO) =====================
    fun recordGamePlay(gameKey: String, scoreText: String, numericScore: Double, lowerIsBetter: Boolean) {
        val obj = loadGameStatsObj()
        val games = obj.optJSONObject("games") ?: JSONObject()
        val entry = games.optJSONObject(gameKey) ?: JSONObject()

        val plays = entry.optInt("plays", 0) + 1
        val prevBest = if (entry.has("bestVal")) entry.getDouble("bestVal") else null
        val isNewBest = prevBest == null || (if (lowerIsBetter) numericScore < prevBest else numericScore > prevBest)

        entry.put("plays", plays)
        entry.put("lastScore", scoreText)
        if (isNewBest) {
            entry.put("bestVal", numericScore)
            entry.put("bestText", scoreText)
        }
        games.put(gameKey, entry)
        obj.put("games", games)

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastDay = obj.optString("lastPlayDay", "")
        val streak = obj.optInt("streak", 0)
        if (lastDay != today) {
            obj.put("streak", streak + 1)
            obj.put("lastPlayDay", today)
        }
        obj.put("totalPlays", obj.optInt("totalPlays", 0) + 1)
        gameStatsFile.writeText(obj.toString(2), Charsets.UTF_8)
    }

    fun getGameBestLabel(gameKey: String): String {
        val games = loadGameStatsObj().optJSONObject("games") ?: return "Henüz oynanmadı"
        val entry = games.optJSONObject(gameKey) ?: return "Henüz oynanmadı"
        val best = entry.optString("bestText", "—")
        val plays = entry.optInt("plays", 0)
        return "Rekor: $best • $plays oyun"
    }

    fun getGameTotalPlays(): Int = loadGameStatsObj().optInt("totalPlays", 0)
    fun getGameStreakDays(): Int = loadGameStatsObj().optInt("streak", 0)

    private fun loadGameStatsObj(): JSONObject = runCatching {
        if (gameStatsFile.exists()) JSONObject(gameStatsFile.readText(Charsets.UTF_8)) else JSONObject()
    }.getOrDefault(JSONObject())

    // ===================== EBEVEYN / UZMAN PIN (TUZLU SHA-256) =====================
    private fun hashPin(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest("$salt:$pin:odak_v2".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun hasParentPin(): Boolean {
        val o = runCatching {
            if (securityFile.exists()) JSONObject(securityFile.readText(Charsets.UTF_8)) else JSONObject()
        }.getOrDefault(JSONObject())
        return o.optString("pinHash", "").isNotBlank()
    }

    fun setParentPin(pin: String?) {
        if (pin.isNullOrBlank()) {
            if (securityFile.exists()) securityFile.delete()
            return
        }
        val salt = UUID.randomUUID().toString().take(12)
        val o = JSONObject().apply {
            put("salt", salt)
            put("pinHash", hashPin(pin, salt))
        }
        securityFile.writeText(o.toString(2), Charsets.UTF_8)
    }

    fun verifyParentPin(input: String): Boolean {
        val o = runCatching {
            if (!securityFile.exists()) return true
            JSONObject(securityFile.readText(Charsets.UTF_8))
        }.getOrNull() ?: return true
        val expected = o.optString("pinHash", "")
        if (expected.isBlank()) return true
        val salt = o.optString("salt", "")
        return hashPin(input, salt) == expected
    }

    // ===================== EVRENSEL JSON YEDEKLEME & SENKRONİZASYON (ANDROID ↔ PC) =====================
    fun exportBackupDialog(): File? {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val chooser = JFileChooser().apply {
            dialogTitle = "Odak Evrensel JSON Yedeğini Kaydet (Android & PC Uyumlu)"
            fileFilter = FileNameExtensionFilter("JSON Yedek (*.json)", "json")
            selectedFile = File("Odak_Evrensel_Yedek_$stamp.json")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = if (chooser.selectedFile.name.lowercase().endsWith(".json")) {
            chooser.selectedFile
        } else {
            File(chooser.selectedFile.parentFile, chooser.selectedFile.name + ".json")
        }
        val hist = loadHistoryArray()
        val root = JSONObject().apply {
            put("format", "odak_universal_backup_v2")
            put("platform", "windows")
            put("exportedAtEpochMs", System.currentTimeMillis())
            put("sessions", hist)
            put("history", hist)
            if (settingsFile.exists()) put("settings", JSONObject(settingsFile.readText(Charsets.UTF_8)))
            if (profilesFile.exists()) put("profiles", JSONArray(profilesFile.readText(Charsets.UTF_8)))
            if (gameStatsFile.exists()) put("gameStats", JSONObject(gameStatsFile.readText(Charsets.UTF_8)))
            val adhdFile = File(baseDir, "adhd_suite_v2.json")
            if (adhdFile.exists()) put("adhdSuite", JSONObject(adhdFile.readText(Charsets.UTF_8)))
        }
        target.writeText(root.toString(2), Charsets.UTF_8)
        return target
    }

    fun importBackupDialog(): Boolean {
        val chooser = JFileChooser().apply {
            dialogTitle = "Odak Evrensel JSON Yedeğini İçe Aktar (Android veya PC)"
            fileFilter = FileNameExtensionFilter("JSON Yedek (*.json)", "json")
        }
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return false
        return runCatching {
            val root = JSONObject(chooser.selectedFile.readText(Charsets.UTF_8))
            val fmt = root.optString("format", "")
            if (fmt != "odak_universal_backup_v2" && !fmt.startsWith("odak_desktop_backup") && fmt != "odak_cpt_backup_v1") {
                return false
            }
            val incoming = root.optJSONArray("sessions") ?: root.optJSONArray("history")
            if (incoming != null) {
                val normalized = JSONArray()
                for (i in 0 until incoming.length()) {
                    val o = incoming.optJSONObject(i) ?: continue
                    normalized.put(
                        JSONObject().apply {
                            put("sessionId", o.optString("sessionId"))
                            put("participantName", o.optString("participantName", "Katılımcı"))
                            put("participantAge", o.optInt("participantAge", 18))
                            put("participantGender", o.optString("participantGender", "Belirtilmedi"))
                            put("participantBirthDate", o.optString("participantBirthDate", ""))
                            put("targetSymbolLabel", o.optString("targetSymbolLabel", o.optString("targetSymbolName", "Dolu Yıldız")))
                            put("ageFormLabel", o.optString("ageFormLabel", o.optString("ageForm", "Hızlı d-CPT Tarama")))
                            put("timestampEpochMs", o.optLong("timestampEpochMs"))
                            put("totalTrials", o.optInt("totalTrials", 80))
                            put("targetHits", o.optInt("targetHits", 0))
                            put("omissions", o.optInt("omissions", 0))
                            put("commissions", o.optInt("commissions", 0))
                            put("attentionScore", o.optDouble("attentionScore", o.optDouble("attention", 0.0)))
                            put("timelinessScore", o.optDouble("timelinessScore", o.optDouble("timeliness", 0.0)))
                            put("impulsivityScore", o.optDouble("impulsivityScore", o.optDouble("impulsivity", 0.0)))
                            put("hyperactivityScore", o.optDouble("hyperactivityScore", o.optDouble("hyperactivity", 0.0)))
                            put("meanRtMs", o.optDouble("meanRtMs", 0.0))
                            put("dPrime", o.optDouble("dPrime", 0.0))
                            put("criterionC", o.optDouble("criterionC", 0.0))
                            put("validityLabel", o.optString("validityLabel", "GEÇERLİ OTURUM"))
                            put("mostSensitiveChannel", o.optString("mostSensitiveChannel", "Dengeli"))
                        }
                    )
                }
                historyFile.writeText(normalized.toString(2), Charsets.UTF_8)
            }
            root.optJSONObject("settings")?.let { settingsFile.writeText(it.toString(2), Charsets.UTF_8) }
            root.optJSONArray("profiles")?.let { profilesFile.writeText(it.toString(2), Charsets.UTF_8) }
            root.optJSONObject("gameStats")?.let { gameStatsFile.writeText(it.toString(2), Charsets.UTF_8) }
            root.optJSONObject("adhdSuite")?.let { File(baseDir, "adhd_suite_v2.json").writeText(it.toString(2), Charsets.UTF_8) }
            true
        }.getOrDefault(false)
    }

    // ===================== KVKK KALICI SİLME =====================
    fun wipeAllUserData() {
        listOf(
            historyFile,
            legacyHistoryFile,
            settingsFile,
            legacySettingsFile,
            profilesFile,
            gameStatsFile,
            securityFile,
            File(baseDir, "adhd_suite_v2.json")
        ).forEach { f ->
            runCatching { if (f.exists()) f.delete() }
        }
    }
}

/**
 * Windows — Ham Deneme Verisi CSV Dışa Aktarıcı (UTF-8 BOM, Excel uyumlu).
 */
object DesktopCsvExporter {
    fun saveTrialsCsvDialog(report: DesktopSessionReport): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Ham Veri CSV Kaydet"
            fileFilter = FileNameExtensionFilter("CSV Dosyası (*.csv)", "csv")
            selectedFile = File("OdakCPT_HamVeri_${report.sessionId}.csv")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = if (chooser.selectedFile.name.lowercase().endsWith(".csv")) {
            chooser.selectedFile
        } else {
            File(chooser.selectedFile.parentFile, chooser.selectedFile.name + ".csv")
        }
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(
            "OturumID,Katilimci,Yas,KatilimciCinsiyet,KatilimciDogumTarihi,HedefSimge,Form," +
                "DenemeNo,Asama,CeldiriciTuru,CeldiriciYuku,HedefMi,UyaranSuresiMs," +
                "TepkiSayisi,IlkTepkiMs,TepkiPenceresi,OngoruselMi,TekrarliBasim,KlavyeMi"
        )
        val safeName = report.participantName.replace(",", " ")
        val safeGender = report.participantGender.label.replace(",", " ")
        val safeDob = report.participantBirthDate.replace(",", " ")
        val safeTarget = report.targetSymbol.displayName.replace(",", " ")
        val safeForm = report.ageForm.label.replace(",", " ")

        report.rawTrials.forEach { r ->
            val first = r.responses.firstOrNull()
            val repeats = r.responses.count { it.isRepeatPress }
            sb.appendLine(
                listOf(
                    report.sessionId,
                    safeName,
                    report.participantAge,
                    safeGender,
                    safeDob,
                    safeTarget,
                    safeForm,
                    r.spec.globalIndex + 1,
                    r.spec.stageIndex,
                    r.spec.distractorMode.category.label,
                    r.spec.distractorMode.loadLevel,
                    if (r.spec.symbol.isTarget) "EVET" else "HAYIR",
                    r.spec.stimulusDurationMs,
                    r.responses.size,
                    first?.reactionTimeMs?.toInt() ?: "",
                    first?.phase?.name ?: "YOK",
                    if (first?.isAnticipatory == true) "EVET" else "HAYIR",
                    repeats,
                    if (first?.fromKeyboard == true) "EVET" else "HAYIR"
                ).joinToString(",")
            )
        }
        target.writeText(sb.toString(), Charsets.UTF_8)
        return target
    }
}
