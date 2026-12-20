package com.salyasumukogullari.odakcpt.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyCheckIn(
    val dateKey: String,
    val sleepHours: Float = 7f,
    val caffeineCups: Int = 1,
    val stressLevel: Int = 2,
    val energyLevel: Int = 3
)

data class BrainDumpItem(
    val id: String,
    val text: String,
    val createdEpochMs: Long,
    val done: Boolean = false
)

data class MicroTaskStep(
    val id: String,
    val text: String,
    val done: Boolean = false
)

data class FocusTask(
    val id: String,
    val title: String,
    val steps: List<MicroTaskStep>
)

/**
 * Odak v2.0.0 — %100 Yerel DEHB Yaşam & Öz-Yönetim Depolaması (0 TL / Sunucusuz / KVKK).
 * Zincir kırma cezası olmayan esnek haftalık ritim, 10 sn bağlam check-in,
 * Beyin Boşaltma (Brain Dump) ve mikro-adım görev parçalayıcı verilerini cihazda saklar.
 */
class AdhdSuiteStorage(context: Context) {
    private val file = File(context.filesDir, "odak_adhd_suite_v2.json")
    private val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = dayFmt.format(Date())

    private fun loadRoot(): JSONObject = runCatching {
        if (!file.exists()) JSONObject() else JSONObject(file.readText(Charsets.UTF_8))
    }.getOrDefault(JSONObject())

    private fun saveRoot(root: JSONObject) {
        file.writeText(root.toString(2), Charsets.UTF_8)
    }

    fun getTodayCheckIn(): DailyCheckIn {
        val root = loadRoot()
        val map = root.optJSONObject("checkins") ?: return DailyCheckIn(todayKey())
        val o = map.optJSONObject(todayKey()) ?: return DailyCheckIn(todayKey())
        return DailyCheckIn(
            dateKey = todayKey(),
            sleepHours = o.optDouble("sleep", 7.0).toFloat(),
            caffeineCups = o.optInt("caffeine", 1),
            stressLevel = o.optInt("stress", 2),
            energyLevel = o.optInt("energy", 3)
        )
    }

    fun saveTodayCheckIn(checkIn: DailyCheckIn) {
        val root = loadRoot()
        val map = root.optJSONObject("checkins") ?: JSONObject()
        map.put(
            checkIn.dateKey,
            JSONObject().apply {
                put("sleep", checkIn.sleepHours.toDouble())
                put("caffeine", checkIn.caffeineCups)
                put("stress", checkIn.stressLevel)
                put("energy", checkIn.energyLevel)
            }
        )
        root.put("checkins", map)
        saveRoot(root)
    }

    fun markFocusDayCompleted() {
        val root = loadRoot()
        val days = root.optJSONArray("focusDays") ?: JSONArray()
        val today = todayKey()
        var exists = false
        for (i in 0 until days.length()) {
            if (days.optString(i) == today) { exists = true; break }
        }
        if (!exists) {
            days.put(today)
            root.put("focusDays", days)
            saveRoot(root)
        }
    }

    fun getWeeklyFocusCount(): Int {
        val root = loadRoot()
        val days = root.optJSONArray("focusDays") ?: return 0
        val now = System.currentTimeMillis()
        var count = 0
        for (i in 0 until days.length()) {
            val d = runCatching { dayFmt.parse(days.optString(i)) }.getOrNull() ?: continue
            if (now - d.time <= 7L * 24L * 3600L * 1000L) count++
        }
        return count.coerceAtMost(7)
    }

    fun getAllCheckIns(): Map<String, DailyCheckIn> {
        val map = loadRoot().optJSONObject("checkins") ?: return emptyMap()
        val out = mutableMapOf<String, DailyCheckIn>()
        val keys = map.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val o = map.optJSONObject(k) ?: continue
            out[k] = DailyCheckIn(
                dateKey = k,
                sleepHours = o.optDouble("sleep", 7.0).toFloat(),
                caffeineCups = o.optInt("caffeine", 1),
                stressLevel = o.optInt("stress", 2),
                energyLevel = o.optInt("energy", 3)
            )
        }
        return out
    }

    fun addFocusMinutes(minutes: Int) {
        if (minutes <= 0) return
        val root = loadRoot()
        val map = root.optJSONObject("focusMinutesByDay") ?: JSONObject()
        val today = todayKey()
        map.put(today, map.optInt(today, 0) + minutes)
        root.put("focusMinutesByDay", map)
        saveRoot(root)
        markFocusDayCompleted()
    }

    fun getWeeklyFocusMinutes(): Int {
        val map = loadRoot().optJSONObject("focusMinutesByDay") ?: return 0
        val now = System.currentTimeMillis()
        var total = 0
        val keys = map.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val d = runCatching { dayFmt.parse(k) }.getOrNull() ?: continue
            if (now - d.time <= 7L * 24L * 3600L * 1000L) total += map.optInt(k, 0)
        }
        return total
    }

    fun listBrainDumps(): List<BrainDumpItem> {
        val root = loadRoot()
        val arr = root.optJSONArray("brainDump") ?: return emptyList()
        val out = mutableListOf<BrainDumpItem>()
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                BrainDumpItem(
                    id = o.optString("id"),
                    text = o.optString("text"),
                    createdEpochMs = o.optLong("createdEpochMs"),
                    done = o.optBoolean("done", false)
                )
            )
        }
        return out
    }

    fun addBrainDump(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val root = loadRoot()
        val arr = root.optJSONArray("brainDump") ?: JSONArray()
        arr.put(
            JSONObject().apply {
                put("id", "bd_${System.currentTimeMillis()}")
                put("text", clean)
                put("createdEpochMs", System.currentTimeMillis())
                put("done", false)
            }
        )
        root.put("brainDump", arr)
        saveRoot(root)
    }

    fun toggleBrainDump(id: String) {
        val root = loadRoot()
        val arr = root.optJSONArray("brainDump") ?: return
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") == id) {
                o.put("done", !o.optBoolean("done", false))
                break
            }
        }
        root.put("brainDump", arr)
        saveRoot(root)
    }

    fun deleteBrainDump(id: String) {
        val root = loadRoot()
        val arr = root.optJSONArray("brainDump") ?: return
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") != id) next.put(o)
        }
        root.put("brainDump", next)
        saveRoot(root)
    }

    fun listTasks(): List<FocusTask> {
        val root = loadRoot()
        val arr = root.optJSONArray("tasks") ?: return emptyList()
        val out = mutableListOf<FocusTask>()
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.optJSONObject(i) ?: continue
            val stepsArr = o.optJSONArray("steps") ?: JSONArray()
            val steps = mutableListOf<MicroTaskStep>()
            for (j in 0 until stepsArr.length()) {
                val s = stepsArr.optJSONObject(j) ?: continue
                steps.add(MicroTaskStep(s.optString("id"), s.optString("text"), s.optBoolean("done", false)))
            }
            out.add(FocusTask(o.optString("id"), o.optString("title"), steps))
        }
        return out
    }

    fun addTaskWithSteps(title: String, rawSteps: List<String>) {
        val t = title.trim()
        if (t.isEmpty()) return
        val stepsList = rawSteps.map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf("İlk 2 dakikayı aç ve hazırlan", "En küçük parçadan başla", "Kısa kontrol yapıp bitir") }
        val root = loadRoot()
        val arr = root.optJSONArray("tasks") ?: JSONArray()
        val sArr = JSONArray()
        stepsList.forEachIndexed { idx, st ->
            sArr.put(JSONObject().apply {
                put("id", "st_${System.currentTimeMillis()}_$idx")
                put("text", st)
                put("done", false)
            })
        }
        arr.put(JSONObject().apply {
            put("id", "tk_${System.currentTimeMillis()}")
            put("title", t)
            put("steps", sArr)
        })
        root.put("tasks", arr)
        saveRoot(root)
    }

    fun toggleTaskStep(taskId: String, stepId: String) {
        val root = loadRoot()
        val arr = root.optJSONArray("tasks") ?: return
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") == taskId) {
                val steps = o.optJSONArray("steps") ?: continue
                for (j in 0 until steps.length()) {
                    val s = steps.optJSONObject(j) ?: continue
                    if (s.optString("id") == stepId) {
                        s.put("done", !s.optBoolean("done", false))
                        break
                    }
                }
                break
            }
        }
        root.put("tasks", arr)
        saveRoot(root)
    }

    fun deleteTask(taskId: String) {
        val root = loadRoot()
        val arr = root.optJSONArray("tasks") ?: return
        val next = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("id") != taskId) next.put(o)
        }
        root.put("tasks", next)
        saveRoot(root)
    }

    fun wipeAll() {
        if (file.exists()) file.delete()
    }
}
