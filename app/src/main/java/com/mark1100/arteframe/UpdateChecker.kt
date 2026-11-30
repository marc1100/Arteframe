package com.mark1100.arteframe

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Information model for a GitHub Release asset & metadata.
 * Shared by the manual update flow and the background check.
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
 * Pure model of the last known remote release, as persisted in SharedPreferences.
 * Contains no Android dependencies (usable from unit tests).
 */
data class LastKnownRelease(
    val checkedAtMillis: Long,
    val latestVersion: String,
    val tagName: String,
    val htmlUrl: String,
    val notes: String,
    val apkDownloadUrl: String?,
    val apkSize: Long?,
    val checksumDownloadUrl: String?
)

/**
 * Result of a release check performed by UpdateChecker.
 */
sealed class ReleaseCheckOutcome {
    data class Available(val release: ReleaseInfo) : ReleaseCheckOutcome()
    data class UpToDate(val currentVersion: String) : ReleaseCheckOutcome()
    data class Failure(val message: String, val retryable: Boolean) : ReleaseCheckOutcome()
}

/**
 * Decides whether an update is available given the persisted latest version and the current app version.
 * Pure function: null/blank/invalid persisted data means "no update".
 */
fun isUpdateAvailable(latestVersion: String?, currentVersion: String): Boolean {
    if (latestVersion == null || latestVersion.trim().isEmpty()) return false
    val latest = SemanticVersion.parse(latestVersion.trim()) ?: return false
    val current = SemanticVersion.parse(currentVersion.trim()) ?: return false
    return latest > current
}

/**
 * Decides whether a new background check is due.
 * Pure function: never checked -> due; future timestamp (clock skew) -> treated as due (safe re-check);
 * exactly 24h or more since the last check -> due.
 */
fun isCheckDue(lastCheckedAtMillis: Long, nowMillis: Long, intervalMillis: Long = 24L * 60 * 60 * 1000): Boolean {
    if (lastCheckedAtMillis <= 0L) return true
    if (nowMillis < lastCheckedAtMillis) return true // clock set backwards: re-check safely
    return (nowMillis - lastCheckedAtMillis) >= intervalMillis
}

/**
 * Decides whether the screensaver update icon should be shown. Pure function.
 */
fun shouldShowUpdateIcon(
    showIconSetting: Boolean,
    latestVersion: String?,
    currentVersion: String
): Boolean {
    if (!showIconSetting) return false
    return isUpdateAvailable(latestVersion, currentVersion)
}

/**
 * Shared GitHub release client used both by the manual "Check for updates" button
 * and the daily background WorkManager job.
 */
class UpdateChecker {

    /**
     * Fetches the latest release from GitHub and compares it with the current version.
     * No authentication, no tokens.
     */
    suspend fun checkLatestRelease(currentVersionName: String): ReleaseCheckOutcome =
        withContext(Dispatchers.IO) {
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
                return@withContext ReleaseCheckOutcome.Failure("Network connection failed: ${e.message}", true)
            }

            try {
                val responseCode = conn.responseCode
                if (responseCode == 404) {
                    return@withContext ReleaseCheckOutcome.Failure("No releases found on GitHub.", false)
                }
                if (responseCode == 403 || responseCode == 429) {
                    return@withContext ReleaseCheckOutcome.Failure(
                        "GitHub API rate limit exceeded (HTTP $responseCode). Please try again later.", true
                    )
                }
                if (responseCode != 200) {
                    return@withContext ReleaseCheckOutcome.Failure(
                        "GitHub API returned error (HTTP $responseCode).", false
                    )
                }

                val jsonText = conn.inputStream.bufferedReader().readText()
                val root = JSONObject(jsonText)

                val tagName = root.optString("tag_name", "").trim()
                val remoteVer = SemanticVersion.parse(tagName)
                    ?: return@withContext ReleaseCheckOutcome.UpToDate(currentVersionName)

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

                if (remoteVer.toString() == SemanticVersion.parse(currentVersionName)?.toString()) {
                    return@withContext ReleaseCheckOutcome.UpToDate(currentVersionName)
                }

                if (remoteVer > (SemanticVersion.parse(currentVersionName) ?: return@withContext
                            ReleaseCheckOutcome.Failure("Current app version '$currentVersionName' is invalid.", false))
                ) {
                    ReleaseCheckOutcome.Available(
                        ReleaseInfo(
                            tagName = tagName,
                            versionName = remoteVer.toString(),
                            name = name,
                            body = body,
                            htmlUrl = htmlUrl,
                            apkDownloadUrl = apkDownloadUrl,
                            apkSize = apkSize,
                            checksumDownloadUrl = checksumDownloadUrl
                        )
                    )
                } else {
                    ReleaseCheckOutcome.UpToDate(currentVersionName)
                }
            } catch (e: Exception) {
                ReleaseCheckOutcome.Failure("Failed to parse update information: ${e.message}", false)
            } finally {
                conn.disconnect()
            }
        }
}

/**
 * Persists the last known release info in the same SharedPreferences used by all other settings.
 * Reading is dependency-free except for Context; parsing helpers are pure (testable).
 */
class LastKnownReleaseStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("arteframe_prefs", Context.MODE_PRIVATE)

    fun save(outcome: ReleaseCheckOutcome, nowMillis: Long) {
        val editor = prefs.edit()
            .putLong(KEY_LAST_CHECKED, nowMillis)
        when (outcome) {
            is ReleaseCheckOutcome.Available -> {
                editor.putString(KEY_LATEST_VERSION, outcome.release.versionName)
                editor.putString(KEY_LATEST_TAG, outcome.release.tagName)
                editor.putString(KEY_LATEST_HTML_URL, outcome.release.htmlUrl)
                editor.putString(
                    KEY_LATEST_NOTES,
                    cleanReleaseNotes(outcome.release.body).take(MAX_NOTES_LENGTH)
                )
                editor.putString(KEY_LATEST_APK_URL, outcome.release.apkDownloadUrl.orEmpty())
                editor.putString(KEY_LATEST_CHECKSUM_URL, outcome.release.checksumDownloadUrl.orEmpty())
                editor.putLong(KEY_LATEST_APK_SIZE, outcome.release.apkSize ?: 0L)
            }
            is ReleaseCheckOutcome.UpToDate -> {
                editor.putString(KEY_LATEST_VERSION, outcome.currentVersion)
                editor.remove(KEY_LATEST_TAG)
                editor.remove(KEY_LATEST_HTML_URL)
                editor.remove(KEY_LATEST_NOTES)
                editor.remove(KEY_LATEST_APK_URL)
                editor.remove(KEY_LATEST_CHECKSUM_URL)
                editor.remove(KEY_LATEST_APK_SIZE)
            }
            is ReleaseCheckOutcome.Failure -> {
                // Keep any previous release info; only the "last checked" time is updated.
            }
        }
        editor.apply()
    }

    fun load(): LastKnownRelease? {
        val checkedAt = prefs.getLong(KEY_LAST_CHECKED, 0L)
        if (checkedAt <= 0L) return null
        val version = prefs.getString(KEY_LATEST_VERSION, null) ?: return null
        if (version.trim().isEmpty()) return null
        if (SemanticVersion.parse(version) == null) return null
        return LastKnownRelease(
            checkedAtMillis = checkedAt,
            latestVersion = version.trim(),
            tagName = prefs.getString(KEY_LATEST_TAG, "").orEmpty(),
            htmlUrl = prefs.getString(KEY_LATEST_HTML_URL, "").orEmpty(),
            notes = prefs.getString(KEY_LATEST_NOTES, "").orEmpty(),
            apkDownloadUrl = prefs.getString(KEY_LATEST_APK_URL, null).takeIf { !it.isNullOrBlank() },
            apkSize = prefs.getLong(KEY_LATEST_APK_SIZE, 0L).takeIf { it > 0L },
            checksumDownloadUrl = prefs.getString(KEY_LATEST_CHECKSUM_URL, null).takeIf { !it.isNullOrBlank() }
        )
    }

    companion object {
        const val KEY_LAST_CHECKED = "update_last_checked_at"
        const val KEY_LATEST_VERSION = "update_latest_version"
        const val KEY_LATEST_TAG = "update_latest_tag"
        const val KEY_LATEST_HTML_URL = "update_latest_html_url"
        const val KEY_LATEST_NOTES = "update_latest_notes"
        const val KEY_LATEST_APK_URL = "update_latest_apk_url"
        const val KEY_LATEST_CHECKSUM_URL = "update_latest_checksum_url"
        const val KEY_LATEST_APK_SIZE = "update_latest_apk_size"
        const val MAX_NOTES_LENGTH = 200

        /**
         * Strips Markdown formatting and HTML tags from release notes. Pure function.
         */
        fun cleanReleaseNotes(raw: String): String {
            if (raw.isBlank()) return ""
            return raw
                .replace(Regex("""<[^>]*>"""), "")
                .replace(Regex("""[#*`\-_>]"""), "")
                .replace(Regex("""\s+"""), " ")
                .trim()
        }
    }
}
