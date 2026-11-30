package com.mark1100.arteframe

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Result state of checking for updates (manual flow, Stage A UI contract).
 */
sealed class UpdateCheckResult {
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class UpdateAvailable(val info: ReleaseInfo) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Result state of downloading an update APK.
 */
sealed class UpdateDownloadResult {
    data class Success(val apkFile: File) : UpdateDownloadResult()
    data class ChecksumNotPublished(val htmlUrl: String) : UpdateDownloadResult()
    data class Error(val message: String) : UpdateDownloadResult()
}

/**
 * Result state of initiating APK installation.
 */
sealed class UpdateInstallResult {
    object Launched : UpdateInstallResult()
    object NeedsPermission : UpdateInstallResult()
    object ManualInstructions : UpdateInstallResult()
    data class Error(val message: String) : UpdateInstallResult()
}

/**
 * Manual update manager used by the Settings "Check for updates" button.
 * Delegates the GitHub request to the shared UpdateChecker so the background job
 * and the button use one implementation. The UI contract of Stage A is unchanged.
 */
class AppUpdateManager {

    private val checker = UpdateChecker()
    private lateinit var store: LastKnownReleaseStore

    suspend fun checkLatestRelease(context: Context, currentVersionName: String): UpdateCheckResult {
        store = LastKnownReleaseStore(context)
        return when (val outcome = checker.checkLatestRelease(currentVersionName)) {
            is ReleaseCheckOutcome.Available -> {
                store.save(outcome, System.currentTimeMillis())
                UpdateCheckResult.UpdateAvailable(outcome.release)
            }
            is ReleaseCheckOutcome.UpToDate -> {
                store.save(outcome, System.currentTimeMillis())
                UpdateCheckResult.UpToDate(outcome.currentVersion)
            }
            is ReleaseCheckOutcome.Failure ->
                UpdateCheckResult.Error(outcome.message)
        }
    }

    /**
     * Reads the persisted latest release info and computes "update available" fresh
     * against the current app version. Returns null when nothing is known yet.
     */
    fun lastKnownRelease(context: Context): LastKnownRelease? {
        return LastKnownReleaseStore(context).load()
    }

    /**
     * Clears old downloaded update APKs from the cache directory.
     */
    fun clearUpdatesDir(updatesDir: File) {
        try {
            if (updatesDir.exists()) {
                updatesDir.listFiles()?.forEach { it.delete() }
            }
        } catch (e: Exception) {
            // Ignore cache cleanup errors
        }
    }

    /**
     * Downloads the release APK and verifies SHA-256 checksum & file size.
     */
    suspend fun downloadUpdate(
        context: Context,
        info: ReleaseInfo,
        onProgress: (Int) -> Unit
    ): UpdateDownloadResult = withContext(Dispatchers.IO) {
        val apkUrl = info.apkDownloadUrl
        val checksumUrl = info.checksumDownloadUrl

        if (checksumUrl.isNullOrBlank()) {
            return@withContext UpdateDownloadResult.ChecksumNotPublished(info.htmlUrl)
        }
        if (apkUrl.isNullOrBlank() || !isAllowedDownloadUrl(apkUrl) || !isAllowedDownloadUrl(checksumUrl)) {
            return@withContext UpdateDownloadResult.Error("Invalid or unauthorized download URL.")
        }

        val updatesDir = File(context.cacheDir, "updates")
        clearUpdatesDir(updatesDir)
        if (!updatesDir.exists()) {
            updatesDir.mkdirs()
        }

        val targetApkFile = File(updatesDir, "Arteframe_${info.tagName}.apk")

        try {
            // 1. Download SHA-256 checksum file
            val sha256Content = httpGetWithHttpsRedirects(checksumUrl)
            val expectedHash = parseSha256Checksum(sha256Content)
                ?: return@withContext UpdateDownloadResult.Error("Failed to parse SHA-256 checksum file.")

            // 2. Download APK file with progress
            downloadFileWithProgress(apkUrl, targetApkFile, info.apkSize, onProgress)

            // 3. Verify file size if available
            if (info.apkSize != null && info.apkSize > 0 && targetApkFile.length() != info.apkSize) {
                clearUpdatesDir(updatesDir)
                return@withContext UpdateDownloadResult.Error("Downloaded file size mismatch (${targetApkFile.length()} vs expected ${info.apkSize}).")
            }

            // 4. Verify SHA-256 checksum
            val actualHash = calculateFileSha256(targetApkFile)
            if (!actualHash.equals(expectedHash, ignoreCase = true)) {
                clearUpdatesDir(updatesDir)
                return@withContext UpdateDownloadResult.Error("Checksum verification failed ($actualHash vs expected $expectedHash).")
            }

            UpdateDownloadResult.Success(targetApkFile)
        } catch (e: Exception) {
            clearUpdatesDir(updatesDir)
            UpdateDownloadResult.Error("Download failed: ${e.message}")
        }
    }

    /**
     * Launches the system APK installation screen or prompts for unknown apps permission.
     */
    fun installUpdate(context: Context, apkFile: File): UpdateInstallResult {
        if (!apkFile.exists()) {
            return UpdateInstallResult.Error("APK file not found.")
        }

        val packageManager = context.packageManager
        val canInstall = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            packageManager.canRequestPackageInstalls()
        } else {
            true
        }

        if (!canInstall) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                return try {
                    val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    UpdateInstallResult.NeedsPermission
                } catch (e: ActivityNotFoundException) {
                    UpdateInstallResult.ManualInstructions
                }
            }
        }

        return try {
            val authority = "${context.packageName}.fileprovider"
            val apkUri: Uri = FileProvider.getUriForFile(context, authority, apkFile)

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            UpdateInstallResult.Launched
        } catch (e: Exception) {
            UpdateInstallResult.Error("Failed to launch installer: ${e.message}")
        }
    }

    private fun httpGetWithHttpsRedirects(urlString: String): String {
        var currentUrl = urlString
        var redirectCount = 0
        while (redirectCount < 5) {
            if (!isAllowedDownloadUrl(currentUrl)) {
                throw IOException("Unauthorized download URL redirect: $currentUrl")
            }
            val conn = URL(currentUrl).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", "Arteframe")

            val code = conn.responseCode
            if (code in 301..308) {
                val newUrl = conn.getHeaderField("Location")
                    ?: throw IOException("HTTP $code redirect without Location header")
                currentUrl = newUrl
                redirectCount++
            } else if (code == 200) {
                return conn.inputStream.bufferedReader().readText()
            } else {
                throw IOException("HTTP $code when downloading $currentUrl")
            }
        }
        throw IOException("Too many redirects")
    }

    private fun downloadFileWithProgress(
        urlString: String,
        targetFile: File,
        expectedSize: Long?,
        onProgress: (Int) -> Unit
    ) {
        var currentUrl = urlString
        var redirectCount = 0

        while (redirectCount < 5) {
            if (!isAllowedDownloadUrl(currentUrl)) {
                throw IOException("Unauthorized download URL redirect: $currentUrl")
            }
            val conn = URL(currentUrl).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", "Arteframe")

            val code = conn.responseCode
            if (code in 301..308) {
                val newUrl = conn.getHeaderField("Location")
                    ?: throw IOException("HTTP $code redirect without Location header")
                currentUrl = newUrl
                redirectCount++
                conn.disconnect()
            } else if (code == 200) {
                val contentLength = if (conn.contentLengthLong > 0) conn.contentLengthLong else expectedSize ?: -1L
                conn.inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(8192)
                        var bytesRead: Int
                        var totalRead = 0L
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                            totalRead += bytesRead
                            if (contentLength > 0) {
                                val percent = ((totalRead * 100) / contentLength).toInt().coerceIn(0, 100)
                                onProgress(percent)
                            }
                        }
                    }
                }
                return
            } else {
                conn.disconnect()
                throw IOException("HTTP $code when downloading $currentUrl")
            }
        }
        throw IOException("Too many redirects")
    }
}
