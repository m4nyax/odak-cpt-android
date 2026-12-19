package com.salyasumukogullari.odakcpt.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.time.Duration

data class DesktopReleaseInfo(
    val versionTag: String,
    val notes: String,
    val exeDownloadUrl: String?,
    val releasePageUrl: String,
    val expectedSha256: String?
)

/**
 * Windows Masaüstü — Sunucusuz GitHub Releases OTA Güncelleme Kontrolcüsü.
 * SemVer karşılaştırmasıyla aynı veya daha yeni sürüm kuruluysa asla tekrar sormaz.
 */
object DesktopUpdateChecker {
    private const val API_URL = "https://api.github.com/repos/m4nyax/odak-cpt-android/releases/latest"
    private const val PAGE_URL = "https://github.com/m4nyax/odak-cpt-android/releases/latest"

    fun isStrictlyNewer(remoteTag: String, local: String = APP_VERSION): Boolean {
        val r = parse(remoteTag) ?: return false
        val l = parse(local) ?: return false
        if (r[0] != l[0]) return r[0] > l[0]
        if (r[1] != l[1]) return r[1] > l[1]
        return r[2] > l[2]
    }

    private fun parse(raw: String): IntArray? {
        val c = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-").substringBefore("+")
        val p = c.split(".")
        if (p.isEmpty()) return null
        return runCatching {
            intArrayOf(p.getOrNull(0)?.toInt() ?: 0, p.getOrNull(1)?.toInt() ?: 0, p.getOrNull(2)?.toInt() ?: 0)
        }.getOrNull()
    }

    suspend fun check(skippedTag: String = "", ignoreSkipped: Boolean = false): Result<DesktopReleaseInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build()
                val req = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "Odak-CPT-Windows/$APP_VERSION")
                    .timeout(Duration.ofSeconds(8))
                    .GET().build()
                val res = client.send(req, HttpResponse.BodyHandlers.ofString())
                if (res.statusCode() == 404) return@runCatching null
                if (res.statusCode() !in 200..299) error("GitHub HTTP ${res.statusCode()}")
                val json = JSONObject(res.body())
                val tag = json.optString("tag_name", "").trim()
                if (tag.isBlank() || !isStrictlyNewer(tag)) return@runCatching null
                if (!ignoreSkipped && tag == skippedTag) return@runCatching null

                val assets = json.optJSONArray("assets")
                var exeUrl: String? = null
                var sha: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name", "").lowercase()
                        if (name.endsWith(".exe") && exeUrl == null) {
                            exeUrl = a.optString("browser_download_url").takeIf { it.isNotBlank() }
                            val rawDigest = a.optString("digest", "")
                            if (rawDigest.startsWith("sha256:")) sha = rawDigest.removePrefix("sha256:").trim().lowercase()
                        }
                    }
                }
                DesktopReleaseInfo(
                    versionTag = tag,
                    notes = json.optString("body", "Yeni sürüm iyileştirmeleri."),
                    exeDownloadUrl = exeUrl,
                    releasePageUrl = json.optString("html_url", PAGE_URL).ifBlank { PAGE_URL },
                    expectedSha256 = sha
                )
            }
        }

    suspend fun downloadAndRunInstaller(info: DesktopReleaseInfo): Result<File> = withContext(Dispatchers.IO) {
        val url = info.exeDownloadUrl ?: return@withContext Result.failure(IllegalStateException("Bu sürümde .exe paketi bulunamadı."))
        runCatching {
            val client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .connectTimeout(Duration.ofSeconds(10)).build()
            val req = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "Odak-CPT-Windows/$APP_VERSION").GET().build()
            val outFile = File(System.getProperty("java.io.tmpdir"), "Odak-CPT-Setup-${info.versionTag}.exe")
            val res = client.send(req, HttpResponse.BodyHandlers.ofByteArray())
            val bytes = res.body()
            val md = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
            if (!info.expectedSha256.isNullOrBlank() && md != info.expectedSha256) {
                error("EXE SHA-256 doğrulaması başarısız.")
            }
            FileOutputStream(outFile).use { it.write(bytes) }
            ProcessBuilder(outFile.absolutePath).start()
            outFile
        }
    }
}
