package com.salyasumukogullari.odakcpt.data

import com.salyasumukogullari.odakcpt.util.AppLog
import android.content.Context
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Odak Antrenmanı Oyunları için d-CPT testinden TAMAMEN AYRI yerel istatistik deposu.
 * KVKK uyumlu, %100 cihaz içi.
 */
class GameStatsStorage(context: Context) {
    private val file = File(context.filesDir, "odak_games_stats_v4.json")

    fun recordPlay(gameKey: String, scoreText: String, numericScore: Double, lowerIsBetter: Boolean) {
        val obj = loadObj()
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

        // Günlük seri (streak)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastDay = obj.optString("lastPlayDay", "")
        val streak = obj.optInt("streak", 0)
        if (lastDay != today) {
            obj.put("streak", streak + 1)
            obj.put("lastPlayDay", today)
        }
        obj.put("totalPlays", obj.optInt("totalPlays", 0) + 1)
        file.writeText(obj.toString(2), Charsets.UTF_8)
    }

    fun getBestLabel(gameKey: String): String {
        val games = loadObj().optJSONObject("games") ?: return "Henüz oynanmadı"
        val entry = games.optJSONObject(gameKey) ?: return "Henüz oynanmadı"
        val best = entry.optString("bestText", "—")
        val plays = entry.optInt("plays", 0)
        return "Rekor: $best • $plays oyun"
    }

    fun getTotalPlays(): Int = loadObj().optInt("totalPlays", 0)
    fun getStreakDays(): Int = loadObj().optInt("streak", 0)

    fun wipeAll() {
        if (file.exists()) file.delete()
    }

    private fun loadObj(): JSONObject = try {
        if (file.exists()) JSONObject(file.readText(Charsets.UTF_8)) else JSONObject()
    } catch (_: Exception) {
        JSONObject()
    }
}
