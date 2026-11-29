package com.mark1100.arteframe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateUtilsTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testVersionParsingAndComparison() {
        val v137 = SemanticVersion.parse("1.3.7")
        val v138 = SemanticVersion.parse("v1.3.8")
        val v1310 = SemanticVersion.parse("1.3.10")
        val v139 = SemanticVersion.parse("v1.3.9")

        assertNotNull(v137)
        assertNotNull(v138)
        assertNotNull(v1310)
        assertNotNull(v139)

        assertTrue(v137!! < v138!!)
        assertTrue(v139!! < v1310!!)
        assertEquals(0, v137.compareTo(SemanticVersion.parse("v1.3.7")!!))

        // Invalid versions must return null
        assertNull(SemanticVersion.parse("latest"))
        assertNull(SemanticVersion.parse("1.4"))
        assertNull(SemanticVersion.parse("1.4.0-rc1"))
        assertNull(SemanticVersion.parse(""))
        assertNull(SemanticVersion.parse(null))
    }

    @Test
    fun testSha256Parsing() {
        val sampleHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"

        // Format: hash  filename
        assertEquals(sampleHash, parseSha256Checksum("$sampleHash  Arteframe_v1.3.8.apk\n"))

        // Format: raw hash
        assertEquals(sampleHash, parseSha256Checksum(sampleHash.uppercase()))

        // Extra whitespace and newlines around content
        assertEquals(sampleHash, parseSha256Checksum("   \n$sampleHash   \n"))

        // Invalid hashes must return null
        assertNull(parseSha256Checksum("invalid_hash"))
        assertNull(parseSha256Checksum("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b85")) // 63 chars
        assertNull(parseSha256Checksum("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855g")) // 64 chars with 'g'
        assertNull(parseSha256Checksum(null))
        assertNull(parseSha256Checksum(""))
    }

    @Test
    fun testFileSha256Calculation() {
        val testFile = tempFolder.newFile("test.txt")
        testFile.writeText("Arteframe Test Content")

        val calculatedHash = calculateFileSha256(testFile)
        assertNotNull(calculatedHash)
        assertEquals(64, calculatedHash.length)

        // Verifying hash matches calculated hash
        val expectedHash = calculateFileSha256(testFile)
        assertEquals(expectedHash, calculatedHash)

        // Modify content and ensure hash changes
        testFile.writeText("Modified Content")
        val modifiedHash = calculateFileSha256(testFile)
        assertFalse(calculatedHash == modifiedHash)
    }

    @Test
    fun testAllowedDownloadUrls() {
        assertTrue(isAllowedDownloadUrl("https://github.com/marc1100/Arteframe/releases/download/v1.3.8/Arteframe_v1.3.8.apk"))
        assertTrue(isAllowedDownloadUrl("https://objects.githubusercontent.com/github-production-release-asset-234234/file.apk"))
        assertTrue(isAllowedDownloadUrl("https://release-assets.githubusercontent.com/github-production-release-asset/file.apk"))
        assertTrue(isAllowedDownloadUrl("https://release-assets.github.com/github-production-release-asset/file.apk"))

        // Rejections
        assertFalse(isAllowedDownloadUrl("http://github.com/marc1100/Arteframe/releases/download/v1.3.8/Arteframe_v1.3.8.apk")) // http
        assertFalse(isAllowedDownloadUrl("https://github.com/otheruser/Arteframe/releases/download/v1.3.8/file.apk")) // other owner
        assertFalse(isAllowedDownloadUrl("https://malicious-site.com/Arteframe_v1.3.8.apk")) // untrusted domain
        assertFalse(isAllowedDownloadUrl(null))
        assertFalse(isAllowedDownloadUrl(""))
    }
}
