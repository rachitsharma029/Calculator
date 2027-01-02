package com.rachitsharma.calqora.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.rachitsharma.calqora.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionTag: String,
    val title: String,
    val notes: String,
    val apkName: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class NoReleaseYet(val message: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object AppUpdater {

    private const val LATEST_API_URL =
        "https://api.github.com/repos/rachitsharma029/Calqora/releases/latest"

    suspend fun checkForUpdates(): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9000
                readTimeout = 9000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Calqora-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code == 404) {
                conn.disconnect()
                return@withContext UpdateCheckResult.NoReleaseYet("No release published yet (v${BuildConfig.VERSION_NAME})")
            }
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error("Could not check updates (HTTP $code)")
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val root = JSONObject(body)
            val tag = root.optString("tag_name").trim()
            if (tag.isEmpty()) {
                return@withContext UpdateCheckResult.NoReleaseYet("No release published yet")
            }

            val cmp = compareVersions(tag, BuildConfig.VERSION_NAME)
            if (cmp <= 0) {
                return@withContext UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
            }

            val assets = root.optJSONArray("assets")
            var apkName = ""
            var downloadUrl = ""
            var apkSize = 0L
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    val name = a.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkName = name
                        downloadUrl = a.optString("browser_download_url")
                        apkSize = a.optLong("size", 0L)
                        break
                    }
                }
            }

            if (downloadUrl.isEmpty()) {
                return@withContext UpdateCheckResult.Error("Update $tag found, but no APK asset attached")
            }

            UpdateCheckResult.UpdateAvailable(
                ReleaseInfo(
                    versionTag = tag,
                    title = root.optString("name").ifBlank { tag },
                    notes = root.optString("body").trim().ifBlank { "Bug fixes and improvements." },
                    apkName = apkName,
                    downloadUrl = downloadUrl,
                    sizeBytes = apkSize
                )
            )
        } catch (_: Exception) {
            UpdateCheckResult.Error("No internet connection or server unreachable")
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: ReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            // Remove stale cached APKs
            dir.listFiles()?.forEach { it.delete() }
            val safeName = release.apkName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(dir, safeName.ifBlank { "Calqora-update.apk" })

            val conn = (URL(release.downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "Calqora-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext Result.failure(RuntimeException("Download failed (HTTP $code)"))
            }

            val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.sizeBytes
            var downloaded = 0L
            var lastEmitMs = 0L
            var lastPct = -1
            conn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read == -1) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        val pct = if (total > 0L) ((downloaded * 100L) / total).toInt() else -1
                        if (pct != lastPct || now - lastEmitMs >= 80L || downloaded == total) {
                            lastPct = pct
                            lastEmitMs = now
                            val snapDone = downloaded
                            withContext(Dispatchers.Main) {
                                onProgress(snapDone, total)
                            }
                        }
                    }
                    output.flush()
                }
            }
            conn.disconnect()

            if (!target.exists() || target.length() == 0L) {
                return@withContext Result.failure(RuntimeException("Downloaded file is empty"))
            }
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Launches system installer using FileProvider; redirects to install permission screen if needed. */
    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(permIntent)
            return false
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }

    fun compareVersions(remote: String, local: String): Int {
        val rParts = remote.trim().removePrefix("v").removePrefix("V")
            .split("-", "+").first()
            .split(".")
            .map { it.toIntOrNull() ?: 0 }
        val lParts = local.trim().removePrefix("v").removePrefix("V")
            .split("-", "+").first()
            .split(".")
            .map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }
}
