package com.salyasumukogullari.odakcpt.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.salyasumukogullari.odakcpt.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class UpdateReleaseInfo(
    val versionTag: String,
    val title: String,
    val notes: String,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
    val expectedSha256: String?
)

sealed class UpdateCheckResult {
    data class Available(val info: UpdateReleaseInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Odak-CPT v1.0.0 — Sunucusuz GitHub Releases Canlı Güncelleme (OTA) Yardımcısı.
 * - Doğrudan https://api.github.com/repos/m4nyax/odak-cpt-android/releases/latest kullanır.
 * - SemVer (MAJOR.MINOR.PATCH) karşılaştırması yapar; kurulu sürüm güncel veya daha yeniyse ASLA tekrar sormaz.
 * - APK indirme, isteğe bağlı SHA-256 doğrulama ve FileProvider ile kurulum başlatma içerir.
 */
object GitHubUpdateChecker {

    private const val REPO_OWNER = "m4nyax"
    private const val REPO_NAME = "odak-cpt-android"
    private const val LATEST_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val RELEASES_PAGE = "https://github.com/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val PREFS_NAME = "odak_cpt_ota"
    private const val KEY_SKIPPED_TAG = "skipped_tag"

    fun currentCleanVersion(): String =
        BuildConfig.VERSION_NAME.substringBefore("-").trim().removePrefix("v").removePrefix("V")

    fun getSkippedTag(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_SKIPPED_TAG, null)

    fun skipTag(context: Context, tag: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_SKIPPED_TAG, tag.trim()).apply()
    }

    /**
     * Returns true ONLY if remote SemVer is strictly newer than local SemVer.
     */
    fun isStrictlyNewer(remoteTag: String, localVersion: String = currentCleanVersion()): Boolean {
        val r = parseSemVer(remoteTag) ?: return false
        val l = parseSemVer(localVersion) ?: return false
        if (r[0] != l[0]) return r[0] > l[0]
        if (r[1] != l[1]) return r[1] > l[1]
        return r[2] > l[2]
    }

    private fun parseSemVer(raw: String): IntArray? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore("+")
        val parts = cleaned.split(".")
        if (parts.isEmpty()) return null
        return try {
            intArrayOf(
                parts.getOrNull(0)?.toInt() ?: 0,
                parts.getOrNull(1)?.toInt() ?: 0,
                parts.getOrNull(2)?.toInt() ?: 0
            )
        } catch (_: NumberFormatException) {
            null
        }
    }

    suspend fun checkForUpdate(
        context: Context,
        ignoreSkipped: Boolean = false
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Odak-CPT/${BuildConfig.VERSION_NAME} (Android)")
            }
            val code = conn.responseCode
            if (code == 404) {
                conn.disconnect()
                return@withContext UpdateCheckResult.UpToDate(currentCleanVersion())
            }
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error("GitHub yanıt kodu: $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            if (tag.isBlank()) {
                return@withContext UpdateCheckResult.UpToDate(currentCleanVersion())
            }
            if (!isStrictlyNewer(tag)) {
                return@withContext UpdateCheckResult.UpToDate(currentCleanVersion())
            }
            if (!ignoreSkipped && getSkippedTag(context) == tag) {
                return@withContext UpdateCheckResult.UpToDate(currentCleanVersion())
            }

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            var shaDigest: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "").lowercase()
                    if (name.endsWith(".apk") && apkUrl == null) {
                        apkUrl = asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                        val rawDigest = asset.optString("digest", "")
                        if (rawDigest.startsWith("sha256:")) {
                            shaDigest = rawDigest.removePrefix("sha256:").trim().lowercase()
                        }
                    }
                }
            }

            UpdateCheckResult.Available(
                UpdateReleaseInfo(
                    versionTag = tag,
                    title = json.optString("name", tag).ifBlank { tag },
                    notes = json.optString("body", "Yeni sürüm iyileştirmeleri ve hata düzeltmeleri."),
                    apkDownloadUrl = apkUrl,
                    releasePageUrl = json.optString("html_url", RELEASES_PAGE).ifBlank { RELEASES_PAGE },
                    expectedSha256 = shaDigest
                )
            )
        } catch (e: Exception) {
            AppLog.w("GitHubUpdateChecker", "Güncelleme kontrolü başarısız: ${e.message}")
            UpdateCheckResult.Error("İnternet bağlantısı veya GitHub erişimi yok.")
        }
    }

    suspend fun downloadAndVerifyApk(
        context: Context,
        info: UpdateReleaseInfo,
        onProgress: (Int) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        val url = info.apkDownloadUrl ?: return@withContext Result.failure(
            IllegalStateException("Bu sürümde doğrudan APK paketi bulunamadı.")
        )
        runCatching {
            val outDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val outFile = File(outDir, "Odak-CPT-${info.versionTag}.apk")
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 30000
                setRequestProperty("User-Agent", "Odak-CPT/${BuildConfig.VERSION_NAME} (Android)")
            }
            val total = conn.contentLengthLong
            val md = MessageDigest.getInstance("SHA-256")
            conn.inputStream.use { inp ->
                FileOutputStream(outFile).use { out ->
                    val buf = ByteArray(16 * 1024)
                    var readTotal = 0L
                    var lastPct = -1
                    while (true) {
                        val n = inp.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        md.update(buf, 0, n)
                        readTotal += n
                        if (total > 0L) {
                            val pct = ((readTotal * 100L) / total).toInt().coerceIn(0, 100)
                            if (pct != lastPct) {
                                lastPct = pct
                                withContext(Dispatchers.Main) { onProgress(pct) }
                            }
                        }
                    }
                }
            }
            conn.disconnect()

            val actualSha = md.digest().joinToString("") { "%02x".format(it) }
            val expected = info.expectedSha256
            if (!expected.isNullOrBlank() && actualSha != expected) {
                outFile.delete()
                throw SecurityException("APK SHA-256 doğrulaması başarısız oldu.")
            }
            outFile
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrElse { err ->
            AppLog.w("GitHubUpdateChecker", "APK yükleyici başlatılamadı: ${err.message}")
            false
        }
    }
}
