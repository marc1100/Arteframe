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
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Information model for a GitHub Release asset & metadata.
 */
data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val name: String,
    val body: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkSize: Long?,
    val checksumDownloadUrl: String?
)

/**
 * Result state of checking for updates.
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

class AppUpdateManager {

    /**
     * Checks GitHub Releases API for the latest release without background timers or tokens.
     */
    suspend fun checkLatestRelease(currentVersionName: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val currentVer = SemanticVersion.parse(currentVersionName)
            ?: return@withContext UpdateCheckResult.Error("Current app version '$currentVersionName' is invalid.")

        val apiUrl = "https://api.github.com/repos/marc1100/Arteframe/releases/latest"
        val conn = try {
            val url = URL(apiUrl)
            (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Arteframe/$currentVersionName")
            }
        } catch (e: Exception) {
            return@withContext UpdateCheckResult.Error("Network connection failed: ${e.message}")
        }

        try {
            val responseCode = conn.responseCode
            if (responseCode == 404) {
                return@withContext UpdateCheckResult.Error("No releases found on GitHub.")
            }
            if (responseCode == 403 || responseCode == 429) {
                return@withContext UpdateCheckResult.Error("GitHub API rate limit exceeded (HTTP $responseCode). Please try again later.")
            }
            if (responseCode != 200) {
                return@withContext UpdateCheckResult.Error("GitHub API returned error (HTTP $responseCode).")
            }

            val jsonText = conn.inputStream.bufferedReader().readText()
            val root = JSONObject(jsonText)

            val tagName = root.optString("tag_name", "").trim()
            val remoteVer = SemanticVersion.parse(tagName)
                ?: return@withContext UpdateCheckResult.UpToDate(currentVersionName)

            val name = root.optString("name", tagName)
            val body = root.optString("body", "")
            val htmlUrl = root.optString("html_url", "https://github.com/marc1100/Arteframe/releases")

            var apkDownloadUrl: String? = null
            var apkSize: Long? = null
            var checksumDownloadUrl: String? = null

            val expectedApkName = "Arteframe_$tagName.apk"
            val expectedSha256Name = "$expectedApkName.sha256"

            val assetsArr = root.optJSONArray("assets")
            if (assetsArr != null) {
                for (i in 0 until assetsArr.length()) {
                    val asset = assetsArr.getJSONObject(i)
                    val assetName = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "")
                    val size = asset.optLong("size", 0L)

                    if (assetName.equals(expectedApkName, ignoreCase = true)) {
                        apkDownloadUrl = downloadUrl
                        apkSize = if (size > 0) size else null
                    } else if (assetName.equals(expectedSha256Name, ignoreCase = true)) {
                        checksumDownloadUrl = downloadUrl
                    }
                }
            }

            if (remoteVer > currentVer) {
                val releaseInfo = ReleaseInfo(
                    tagName = tagName,
                    versionName = remoteVer.toString(),
                    name = name,
                    body = body,
                    htmlUrl = htmlUrl,
                    apkDownloadUrl = apkDownloadUrl,
                    apkSize = apkSize,
                    checksumDownloadUrl = checksumDownloadUrl
                )
                UpdateCheckResult.UpdateAvailable(releaseInfo)
            } else {
                UpdateCheckResult.UpToDate(currentVersionName)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Failed to parse update information: ${e.message}")
        } finally {
            conn.disconnect()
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
