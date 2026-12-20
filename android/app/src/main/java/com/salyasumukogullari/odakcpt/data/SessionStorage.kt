package com.salyasumukogullari.odakcpt.data

import android.content.Context
import android.util.Base64
import com.salyasumukogullari.odakcpt.model.SessionReport
import com.salyasumukogullari.odakcpt.util.AppLog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * %100 Cihaz İçi KVKK Uyumlu Yerel Depolama:
 * - Ebeveyn PIN kilidi tuzlanmış SHA-256 hash olarak saklanır (düz metin PIN tutulmaz).
 * - Tek tıkla tüm oturum, profil ve tercih verilerini kalıcı silme desteği.
 */
class SessionStorage(private val context: Context) {
    private val file = File(context.filesDir, "odak_cpt_history_v3.json")
    private val prefs = context.getSharedPreferences("odak_cpt_privacy", Context.MODE_PRIVATE)

    fun saveSummary(report: SessionReport) {
        val arr = loadJsonArray()
        val obj = JSONObject().apply {
            put("sessionId", report.sessionId)
            put("participantName", report.participantName)
            put("participantAge", report.participantAge)
            put("participantGender", report.participantGender.label)
            put("participantBirthDate", report.participantBirthDate)
            put("targetSymbolName", report.targetSymbol.displayName)
            put("ageForm", report.ageForm.label)
            put("deviceModel", report.deviceMeta.deviceModel)
            put("timestampEpochMs", report.timestampEpochMs)
            put("attention", report.attention.scorePercent)
            put("timeliness", report.timeliness.scorePercent)
            put("impulsivity", report.impulsivity.scorePercent)
            put("hyperactivity", report.hyperactivity.scorePercent)
            put("dPrime", report.sdt.dPrime)
            put("meanRtMs", report.meanReactionTimeMs)
        }
        arr.put(obj)
        file.writeText(arr.toString(2), Charsets.UTF_8)
    }

    fun listSummaries(): List<SavedSessionItem> {
        val arr = loadJsonArray()
        val list = mutableListOf<SavedSessionItem>()
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.getJSONObject(i)
            list.add(
                SavedSessionItem(
                    sessionId = o.optString("sessionId"),
                    participantName = o.optString("participantName"),
                    participantAge = o.optInt("participantAge"),
                    participantGenderLabel = o.optString("participantGender", "Belirtilmedi"),
                    participantBirthDate = o.optString("participantBirthDate", ""),
                    targetSymbolLabel = o.optString("targetSymbolName", "Dolu Yıldız"),
                    ageFormName = o.optString("ageForm"),
                    deviceModel = o.optString("deviceModel", ""),
                    timestampEpochMs = o.optLong("timestampEpochMs"),
                    attention = o.optDouble("attention"),
                    timeliness = o.optDouble("timeliness"),
                    impulsivity = o.optDouble("impulsivity"),
                    hyperactivity = o.optDouble("hyperactivity"),
                    dPrime = o.optDouble("dPrime", 0.0),
                    meanRtMs = o.optDouble("meanRtMs")
                )
            )
        }
        return list
    }

    fun wipeAllUserDataPermanently() {
        if (file.exists()) file.delete()
        File(context.filesDir, "reports").deleteRecursively()
        prefs.edit().clear().apply()
    }

    fun hasParentPin(): Boolean =
        !prefs.getString("parent_pin_hash", null).isNullOrBlank() || !prefs.getString("parent_pin", null).isNullOrBlank()

    fun getParentPin(): String? = if (hasParentPin()) "PROTECTED" else null

    fun setParentPin(pin: String?) {
        if (pin.isNullOrBlank()) {
            prefs.edit()
                .remove("parent_pin")
                .remove("parent_pin_salt")
                .remove("parent_pin_hash")
                .apply()
        } else {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)
            val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
            val hash = sha256Hex(salt, pin)
            prefs.edit()
                .remove("parent_pin")
                .putString("parent_pin_salt", saltB64)
                .putString("parent_pin_hash", hash)
                .apply()
        }
    }

    fun verifyParentPin(input: String): Boolean {
        val hash = prefs.getString("parent_pin_hash", null)
        val saltB64 = prefs.getString("parent_pin_salt", null)
        if (!hash.isNullOrBlank() && !saltB64.isNullOrBlank()) {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            return MessageDigest.isEqual(
                sha256Hex(salt, input).toByteArray(Charsets.UTF_8),
                hash.toByteArray(Charsets.UTF_8)
            )
        }
        // Eski düz metin PIN kaydı varsa doğrula ve otomatik hash'e yükselt
        val legacy = prefs.getString("parent_pin", null) ?: return true
        val ok = legacy == input
        if (ok) setParentPin(input)
        return ok
    }

    fun getLastTargetSymbolName(): String? = prefs.getString("last_target_symbol", null)
    fun setLastTargetSymbolName(name: String) {
        prefs.edit().putString("last_target_symbol", name).apply()
    }

    fun isColorblindSafeMode(): Boolean = prefs.getBoolean("colorblind_safe_mode", false)
    fun setColorblindSafeMode(enabled: Boolean) {
        prefs.edit().putBoolean("colorblind_safe_mode", enabled).apply()
    }

    fun getDistractorVolume(): Float = prefs.getFloat("distractor_volume", 0.92f).coerceIn(0f, 1f)
    fun setDistractorVolume(vol: Float) {
        prefs.edit().putFloat("distractor_volume", vol.coerceIn(0f, 1f)).apply()
    }

    fun isVibrationEnabled(): Boolean = prefs.getBoolean("vibration_enabled", true)
    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("vibration_enabled", enabled).apply()
    }

    fun isTtsEnabled(): Boolean = prefs.getBoolean("tts_enabled", true)
    fun setTtsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("tts_enabled", enabled).apply()
    }

    fun isLargeTextMode(): Boolean = prefs.getBoolean("large_text_mode", false)
    fun setLargeTextMode(enabled: Boolean) {
        prefs.edit().putBoolean("large_text_mode", enabled).apply()
    }

    fun isFocusLockEnabled(): Boolean = prefs.getBoolean("focus_lock_enabled", false)
    fun setFocusLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("focus_lock_enabled", enabled).apply()
    }

    fun isTargetLocked(): Boolean = prefs.getBoolean("target_symbol_locked", false)
    fun setTargetLocked(locked: Boolean) {
        prefs.edit().putBoolean("target_symbol_locked", locked).apply()
    }

    private fun sha256Hex(salt: ByteArray, input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun loadJsonArray(): JSONArray = try {
        if (file.exists()) JSONArray(file.readText(Charsets.UTF_8)) else JSONArray()
    } catch (e: Exception) {
        AppLog.w("SessionStorage", "Oturum geçmişi okunamadı", e)
        JSONArray()
    }
}

data class SavedSessionItem(
    val sessionId: String,
    val participantName: String,
    val participantAge: Int,
    val participantGenderLabel: String = "Belirtilmedi",
    val participantBirthDate: String = "",
    val targetSymbolLabel: String = "Dolu Yıldız",
    val ageFormName: String,
    val deviceModel: String,
    val timestampEpochMs: Long,
    val attention: Double,
    val timeliness: Double,
    val impulsivity: Double,
    val hyperactivity: Double,
    val dPrime: Double,
    val meanRtMs: Double
)
