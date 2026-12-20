package com.salyasumukogullari.odakcpt.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Odak v2.2.0 — Android ↔ Windows Evrensel Çevrimdışı JSON Yedekleme & Senkronizasyon Yöneticisi.
 * `odak_universal_backup_v2` şeması ile Android ve Windows arasında tek dosya veri aktarımı sağlar.
 */
object BackupManager {

    private const val PRIVACY_PREFS = "odak_cpt_privacy"
    private const val PROFILE_PREFS = "odak_cpt_profiles"
    private const val HISTORY_FILE = "odak_cpt_history_v3.json"
    private const val ADHD_SUITE_FILE = "odak_adhd_suite_v2.json"
    private const val GAME_STATS_FILE = "odak_games_stats_v4.json"

    fun exportBackupJson(context: Context): File {
        val root = JSONObject()
        root.put("format", "odak_universal_backup_v2")
        root.put("platform", "android")
        root.put("exportedAtEpochMs", System.currentTimeMillis())

        // 1) Evrensel oturum geçmişi (PC ve Android ortak alan adları)
        val histFile = File(context.filesDir, HISTORY_FILE)
        val sessionsArr = JSONArray()
        if (histFile.exists()) {
            val src = runCatching { JSONArray(histFile.readText(Charsets.UTF_8)) }.getOrDefault(JSONArray())
            for (i in 0 until src.length()) {
                val o = src.optJSONObject(i) ?: continue
                sessionsArr.put(
                    JSONObject().apply {
                        put("sessionId", o.optString("sessionId"))
                        put("participantName", o.optString("participantName", "Katılımcı"))
                        put("participantAge", o.optInt("participantAge", 18))
                        put("participantGender", o.optString("participantGender", "Belirtilmedi"))
                        put("participantBirthDate", o.optString("participantBirthDate", ""))
                        put("targetSymbolLabel", o.optString("targetSymbolName", o.optString("targetSymbolLabel", "Dolu Yıldız")))
                        put("ageFormLabel", o.optString("ageForm", o.optString("ageFormLabel", "Hızlı d-CPT Tarama")))
                        put("deviceModel", o.optString("deviceModel", "Android"))
                        put("timestampEpochMs", o.optLong("timestampEpochMs"))
                        put("attentionScore", o.optDouble("attention", o.optDouble("attentionScore", 0.0)))
                        put("timelinessScore", o.optDouble("timeliness", o.optDouble("timelinessScore", 0.0)))
                        put("impulsivityScore", o.optDouble("impulsivity", o.optDouble("impulsivityScore", 0.0)))
                        put("hyperactivityScore", o.optDouble("hyperactivity", o.optDouble("hyperactivityScore", 0.0)))
                        put("dPrime", o.optDouble("dPrime", 0.0))
                        put("meanRtMs", o.optDouble("meanRtMs", 0.0))
                    }
                )
            }
        }
        root.put("sessions", sessionsArr)

        // 2) Katılımcı Profilleri
        val profRaw = context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE).getString("saved_profiles_json", null)
        if (!profRaw.isNullOrBlank()) {
            runCatching { root.put("profiles", JSONArray(profRaw)) }
        }

        // 3) DEHB Bugün / Odaklan Suite (checkins, focusDays, focusMinutesByDay, brainDump, tasks)
        val adhdFile = File(context.filesDir, ADHD_SUITE_FILE)
        if (adhdFile.exists()) {
            runCatching { root.put("adhdSuite", JSONObject(adhdFile.readText(Charsets.UTF_8))) }
        }

        // 4) Oyun İstatistikleri
        val statsFile = File(context.filesDir, GAME_STATS_FILE)
        if (statsFile.exists()) {
            runCatching { root.put("gameStats", JSONObject(statsFile.readText(Charsets.UTF_8))) }
        }

        // 5) Android SharedPreferences yedeği (geriye dönük tam uyum)
        val prefsObj = JSONObject()
        listOf(PRIVACY_PREFS, PROFILE_PREFS).forEach { name ->
            val sp = context.getSharedPreferences(name, Context.MODE_PRIVATE)
            val section = JSONObject()
            sp.all.forEach { (k, v) ->
                when (v) {
                    is Boolean -> section.put(k, JSONObject().put("t", "b").put("v", v))
                    is Int -> section.put(k, JSONObject().put("t", "i").put("v", v))
                    is Long -> section.put(k, JSONObject().put("t", "l").put("v", v))
                    is Float -> section.put(k, JSONObject().put("t", "f").put("v", v.toDouble()))
                    is String -> section.put(k, JSONObject().put("t", "s").put("v", v))
                }
            }
            prefsObj.put(name, section)
        }
        root.put("sharedPreferences", prefsObj)

        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val out = File(dir, "Odak_Evrensel_Yedek_$stamp.json")
        out.writeText(root.toString(2), Charsets.UTF_8)
        return out
    }

    fun importBackupJson(context: Context, jsonText: String): Boolean {
        return runCatching {
            val root = JSONObject(jsonText)
            val fmt = root.optString("format", "")
            if (fmt != "odak_universal_backup_v2" && fmt != "odak_cpt_backup_v1" && !fmt.startsWith("odak_desktop_backup")) {
                return false
            }

            // Evrensel veya masaüstü oturumlarını Android geçmiş formatına dönüştürüp kaydet
            val incomingSessions = root.optJSONArray("sessions") ?: root.optJSONArray("history")
            if (incomingSessions != null) {
                val converted = JSONArray()
                for (i in 0 until incomingSessions.length()) {
                    val o = incomingSessions.optJSONObject(i) ?: continue
                    converted.put(
                        JSONObject().apply {
                            put("sessionId", o.optString("sessionId"))
                            put("participantName", o.optString("participantName", "Katılımcı"))
                            put("participantAge", o.optInt("participantAge", 18))
                            put("participantGender", o.optString("participantGender", "Belirtilmedi"))
                            put("participantBirthDate", o.optString("participantBirthDate", ""))
                            put("targetSymbolName", o.optString("targetSymbolLabel", o.optString("targetSymbolName", "Dolu Yıldız")))
                            put("ageForm", o.optString("ageFormLabel", o.optString("ageForm", "Hızlı d-CPT Tarama")))
                            put("deviceModel", o.optString("deviceModel", "Windows PC"))
                            put("timestampEpochMs", o.optLong("timestampEpochMs"))
                            put("attention", o.optDouble("attentionScore", o.optDouble("attention", 0.0)))
                            put("timeliness", o.optDouble("timelinessScore", o.optDouble("timeliness", 0.0)))
                            put("impulsivity", o.optDouble("impulsivityScore", o.optDouble("impulsivity", 0.0)))
                            put("hyperactivity", o.optDouble("hyperactivityScore", o.optDouble("hyperactivity", 0.0)))
                            put("dPrime", o.optDouble("dPrime", 0.0))
                            put("meanRtMs", o.optDouble("meanRtMs", 0.0))
                        }
                    )
                }
                File(context.filesDir, HISTORY_FILE).writeText(converted.toString(2), Charsets.UTF_8)
            }

            // Profiller
            root.optJSONArray("profiles")?.let { profArr ->
                context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
                    .edit().putString("saved_profiles_json", profArr.toString()).apply()
            }

            // DEHB Suite
            root.optJSONObject("adhdSuite")?.let { adhd ->
                File(context.filesDir, ADHD_SUITE_FILE).writeText(adhd.toString(2), Charsets.UTF_8)
            }

            // Oyun İstatistikleri
            root.optJSONObject("gameStats")?.let { gs ->
                File(context.filesDir, GAME_STATS_FILE).writeText(gs.toString(2), Charsets.UTF_8)
            } ?: run {
                val legacyGame = root.optString("gameStatsJson", "")
                if (legacyGame.isNotBlank()) File(context.filesDir, GAME_STATS_FILE).writeText(legacyGame, Charsets.UTF_8)
            }

            // Android SharedPreferences (varsa)
            root.optJSONObject("sharedPreferences")?.let { prefsObj ->
                listOf(PRIVACY_PREFS, PROFILE_PREFS).forEach { name ->
                    if (!prefsObj.has(name)) return@forEach
                    val section = prefsObj.getJSONObject(name)
                    val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
                    val keys = section.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = section.getJSONObject(k)
                        when (item.optString("t")) {
                            "b" -> editor.putBoolean(k, item.getBoolean("v"))
                            "i" -> editor.putInt(k, item.getInt("v"))
                            "l" -> editor.putLong(k, item.getLong("v"))
                            "f" -> editor.putFloat(k, item.getDouble("v").toFloat())
                            "s" -> editor.putString(k, item.getString("v"))
                        }
                    }
                    editor.apply()
                }
            }
            true
        }.getOrDefault(false)
    }
}
