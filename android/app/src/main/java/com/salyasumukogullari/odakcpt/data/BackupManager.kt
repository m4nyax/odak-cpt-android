package com.salyasumukogullari.odakcpt.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Odak-CPT v5.6 — Tek Dosya JSON Yedekleme & Geri Yükleme Yöneticisi.
 * Tüm yerel tercihler, oturum özetleri, profiller ve oyun istatistiklerini
 * çevrimdışı olarak tek bir .json dosyasında yedekler ve geri yükler.
 */
object BackupManager {

    private const val PRIVACY_PREFS = "odak_cpt_privacy"
    private const val PROFILE_PREFS = "odak_cpt_profiles"
    private const val GAME_STATS_FILE = "odak_games_stats_v4.json"

    fun exportBackupJson(context: Context): File {
        val root = JSONObject()
        root.put("format", "odak_cpt_backup_v1")
        root.put("exportedAtEpochMs", System.currentTimeMillis())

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

        val statsFile = File(context.filesDir, GAME_STATS_FILE)
        if (statsFile.exists()) {
            root.put("gameStatsJson", statsFile.readText(Charsets.UTF_8))
        }

        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val out = File(dir, "OdakCPT_Yedek_$stamp.json")
        out.writeText(root.toString(2), Charsets.UTF_8)
        return out
    }

    fun importBackupJson(context: Context, jsonText: String): Boolean {
        return runCatching {
            val root = JSONObject(jsonText)
            if (root.optString("format") != "odak_cpt_backup_v1") return false
            val prefsObj = root.getJSONObject("sharedPreferences")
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
            val gameJson = root.optString("gameStatsJson", "")
            if (gameJson.isNotBlank()) {
                File(context.filesDir, GAME_STATS_FILE).writeText(gameJson, Charsets.UTF_8)
            }
            true
        }.getOrDefault(false)
    }
}
