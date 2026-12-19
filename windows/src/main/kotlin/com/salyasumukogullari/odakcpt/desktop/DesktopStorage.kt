package com.salyasumukogullari.odakcpt.desktop

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * %100 Yerel Depolama (%APPDATA%/OdakCPT/): Sunucu veya internet gerektirmez.
 */
object DesktopStorage {
    private val baseDir: File by lazy {
        val appData = System.getenv("APPDATA")
        val dir = if (!appData.isNullOrBlank()) {
            File(appData, "OdakCPT")
        } else {
            File(System.getProperty("user.home"), ".odakcpt")
        }
        dir.apply { mkdirs() }
    }

    private val historyFile: File get() = File(baseDir, "history.json")
    private val settingsFile: File get() = File(baseDir, "settings.json")

    fun loadSettings(): DesktopSettings {
        return runCatching {
            if (!settingsFile.exists()) return DesktopSettings()
            val o = JSONObject(settingsFile.readText(Charsets.UTF_8))
            DesktopSettings(
                distractorVolume = o.optDouble("distractorVolume", 0.85).toFloat().coerceIn(0f, 1f),
                focusLock = o.optBoolean("focusLock", true),
                skippedVersionTag = o.optString("skippedVersionTag", "")
            )
        }.getOrDefault(DesktopSettings())
    }

    fun saveSettings(s: DesktopSettings) {
        val o = JSONObject().apply {
            put("distractorVolume", s.distractorVolume.toDouble())
            put("focusLock", s.focusLock)
            put("skippedVersionTag", s.skippedVersionTag)
        }
        settingsFile.writeText(o.toString(2), Charsets.UTF_8)
    }

    fun saveRecord(r: DesktopSessionRecord) {
        val arr = loadArray()
        val o = JSONObject().apply {
            put("sessionId", r.sessionId)
            put("participantName", r.participantName)
            put("participantAge", r.participantAge)
            put("participantGender", r.participantGender)
            put("participantBirthDate", r.participantBirthDate)
            put("targetSymbolLabel", r.targetSymbolLabel)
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
        }
        arr.put(o)
        historyFile.writeText(arr.toString(2), Charsets.UTF_8)
    }

    fun listRecords(): List<DesktopSessionRecord> {
        val arr = loadArray()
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
                    dPrime = o.optDouble("dPrime")
                )
            )
        }
        return out
    }

    private fun loadArray(): JSONArray {
        return runCatching {
            if (!historyFile.exists()) return JSONArray()
            JSONArray(historyFile.readText(Charsets.UTF_8))
        }.getOrDefault(JSONArray())
    }
}
