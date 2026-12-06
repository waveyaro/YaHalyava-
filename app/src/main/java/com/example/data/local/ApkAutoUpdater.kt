package com.example.data.local

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ApkAutoUpdater {
    private const val UPDATES_DIR = "updates"
    private const val MIN_VALID_APK_BYTES = 100_000L
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 6

    fun updatesDirectory(context: Context): File =
        File(context.cacheDir, UPDATES_DIR).apply { if (!exists()) mkdirs() }

    fun targetApkFile(context: Context, versionCode: Int): File =
        File(updatesDirectory(context), "YaHalyava-v$versionCode.apk")

    fun isApkCached(context: Context, versionCode: Int): Boolean {
        val file = targetApkFile(context, versionCode)
        return isValidApkFile(file)
    }

    internal fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < MIN_VALID_APK_BYTES) {
            return false
        }
        return runCatching {
            FileInputStream(file).use { input ->
                val b0 = input.read()
                val b1 = input.read()
                b0 == 0x50 && b1 == 0x4B // 'P', 'K' ZIP/APK magic bytes
            }
        }.getOrDefault(false)
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchSystemApkInstaller(context: Context, apkFile: File): Boolean {
        if (!isValidApkFile(apkFile)) return false
        return runCatching {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        versionCode: Int,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val destFile = targetApkFile(context, versionCode)
        if (isValidApkFile(destFile)) {
            onProgress(100)
            return@withContext Result.success(destFile)
        }

        // Remove older cached APK files before downloading the newest version
        updatesDirectory(context).listFiles()?.forEach { old ->
            if (old.name != destFile.name) {
                runCatching { old.delete() }
            }
        }

        val tmpFile = File(updatesDirectory(context), "YaHalyava-v$versionCode.apk.tmp")
        var conn: HttpURLConnection? = null
        try {
            conn = openWithRedirects(apkUrl)
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP_$code"))
            }
            val totalBytes = conn.contentLengthLong
            var downloadedBytes = 0L
            var lastReportedPct = -1

            onProgress(0)
            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        if (totalBytes > 0L) {
                            val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            if (pct >= lastReportedPct + 2) {
                                lastReportedPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (!isValidApkFile(tmpFile)) {
                runCatching { tmpFile.delete() }
                return@withContext Result.failure(IllegalStateException("INVALID_APK_FILE"))
            }

            if (destFile.exists()) {
                destFile.delete()
            }
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
            onProgress(100)
            Result.success(destFile)
        } catch (ce: CancellationException) {
            runCatching { tmpFile.delete() }
            throw ce
        } catch (t: Throwable) {
            runCatching { tmpFile.delete() }
            Result.failure(t)
        } finally {
            conn?.disconnect()
        }
    }

    private fun openWithRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects < MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
            }
            val status = conn.responseCode
            if (status in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("EMPTY_REDIRECT")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                redirects++
                continue
            }
            return conn
        }
        throw IllegalStateException("TOO_MANY_REDIRECTS")
    }
}
