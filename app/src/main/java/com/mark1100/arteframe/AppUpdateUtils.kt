package com.mark1100.arteframe

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Data class representing a semantic version X.Y.Z.
 */
data class SemanticVersion(
    val major: Int,
    val minor: Int,
    val patch: Int
) : Comparable<SemanticVersion> {

    override fun compareTo(other: SemanticVersion): Int {
        if (this.major != other.major) return this.major.compareTo(other.major)
        if (this.minor != other.minor) return this.minor.compareTo(other.minor)
        return this.patch.compareTo(other.patch)
    }

    override fun toString(): String = "$major.$minor.$patch"

    companion object {
        private val VERSION_REGEX = Regex("""^v?(\d+)\.(\d+)\.(\d+)$""", RegexOption.IGNORE_CASE)

        /**
         * Parses a tag or version string (e.g. "v1.3.7" or "1.3.10").
         * Returns null for invalid or non-matching tags (e.g. "latest", "1.4", "1.4.0-rc1", "").
         */
        fun parse(tag: String?): SemanticVersion? {
            if (tag == null || tag.trim().isEmpty()) return null
            val match = VERSION_REGEX.matchEntire(tag.trim()) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            val patch = match.groupValues[3].toIntOrNull() ?: return null
            return SemanticVersion(major, minor, patch)
        }
    }
}

/**
 * Parses the SHA-256 hash string from a checksum file (e.g., "hash  file" or raw "hash").
 * Returns lower-case 64-char hex string, or null if invalid.
 */
fun parseSha256Checksum(content: String?): String? {
    if (content == null || content.trim().isEmpty()) return null
    val firstToken = content.trim().split("\\s+".toRegex()).firstOrNull() ?: return null
    val cleaned = firstToken.trim().lowercase()
    return if (cleaned.length == 64 && cleaned.all { it in '0'..'9' || it in 'a'..'f' }) {
        cleaned
    } else {
        null
    }
}

/**
 * Validates if the given download URL uses HTTPS and starts strictly with the repository release download path or trusted GitHub asset redirect hosts.
 */
fun isAllowedDownloadUrl(url: String?): Boolean {
    if (url == null || url.trim().isEmpty()) return false
    val trimmed = url.trim()
    val allowedPrefix = "https://github.com/marc1100/Arteframe/releases/download/"
    val isGitHubCdn = trimmed.startsWith("https://objects.githubusercontent.com/") ||
            trimmed.startsWith("https://release-assets.githubusercontent.com/") ||
            trimmed.startsWith("https://release-assets.github.com/")
    return trimmed.startsWith(allowedPrefix) || isGitHubCdn
}

/**
 * Calculates SHA-256 hash for a local file.
 */
fun calculateFileSha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { stream ->
        val buffer = ByteArray(8192)
        var bytesRead = stream.read(buffer)
        while (bytesRead != -1) {
            digest.update(buffer, 0, bytesRead)
            bytesRead = stream.read(buffer)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}
