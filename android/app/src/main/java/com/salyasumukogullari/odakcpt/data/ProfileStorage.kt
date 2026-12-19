package com.salyasumukogullari.odakcpt.data

import android.content.Context
import com.salyasumukogullari.odakcpt.model.ParticipantGender
import com.salyasumukogullari.odakcpt.util.AppLog
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ParticipantProfile(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String,
    val gender: ParticipantGender = ParticipantGender.UNSPECIFIED,
    val birthDate: String = "",
    val age: Int = 12
)

/**
 * Tek cihazda birden fazla katılımcı profilini (kardeş, öğrenci, yetişkin)
 * %100 yerel ve çevrimdışı saklar. KVKK silme işlemiyle birlikte temizlenir.
 */
class ProfileStorage(context: Context) {
    private val prefs = context.getSharedPreferences("odak_cpt_profiles", Context.MODE_PRIVATE)
    private val keyProfiles = "saved_profiles_json"

    fun listProfiles(): List<ParticipantProfile> {
        val raw = prefs.getString(keyProfiles, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val gName = o.optString("gender", ParticipantGender.UNSPECIFIED.name)
                    val gender = ParticipantGender.entries.firstOrNull { it.name == gName } ?: ParticipantGender.UNSPECIFIED
                    add(
                        ParticipantProfile(
                            id = o.optString("id", UUID.randomUUID().toString().take(8)),
                            name = o.optString("name", "Katılımcı"),
                            gender = gender,
                            birthDate = o.optString("birthDate", ""),
                            age = o.optInt("age", 12)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            AppLog.w("ProfileStorage", "Profil listesi okunamadı", e)
            emptyList()
        }
    }

    fun saveProfile(profile: ParticipantProfile) {
        val cleanName = profile.name.trim()
        if (cleanName.isEmpty()) return
        val existing = listProfiles().filterNot { it.name.equals(cleanName, ignoreCase = true) }.toMutableList()
        existing.add(0, profile.copy(name = cleanName))
        val trimmed = existing.take(10)
        persist(trimmed)
    }

    fun deleteProfile(id: String) {
        val filtered = listProfiles().filterNot { it.id == id }
        persist(filtered)
    }

    fun wipeAll() {
        prefs.edit().clear().apply()
    }

    private fun persist(list: List<ParticipantProfile>) {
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
        prefs.edit().putString(keyProfiles, arr.toString()).apply()
    }
}
