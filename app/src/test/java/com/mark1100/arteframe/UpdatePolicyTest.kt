package com.mark1100.arteframe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyTest {

    // ---------------------------------------------------------------
    // isUpdateAvailable: persisted latest version vs current version
    // ---------------------------------------------------------------

    @Test
    fun testUpdateAvailable_largerVersion_isTrue() {
        assertTrue(isUpdateAvailable("1.3.8", "1.3.7"))
        assertTrue(isUpdateAvailable("v1.3.8", "1.3.7"))
        // Numeric comparison, not string: 1.3.10 > 1.3.9
        assertTrue(isUpdateAvailable("1.3.10", "1.3.9"))
        assertTrue(isUpdateAvailable("1.4.0", "1.3.9"))
        assertTrue(isUpdateAvailable("2.0.0", "1.9.9"))
    }

    @Test
    fun testUpdateAvailable_equalOrSmaller_isFalse() {
        assertFalse(isUpdateAvailable("1.3.7", "1.3.7"))
        assertFalse(isUpdateAvailable("1.3.6", "1.3.7"))
        assertFalse(isUpdateAvailable("1.3.9", "1.3.10"))
    }

    @Test
    fun testUpdateAvailable_emptyOrInvalidData_isFalse() {
        assertFalse(isUpdateAvailable(null, "1.3.7"))
        assertFalse(isUpdateAvailable("", "1.3.7"))
        assertFalse(isUpdateAvailable("   ", "1.3.7"))
        assertFalse(isUpdateAvailable("latest", "1.3.7"))
        assertFalse(isUpdateAvailable("1.4", "1.3.7"))
        assertFalse(isUpdateAvailable("1.4.0-rc1", "1.3.7"))
        assertFalse(isUpdateAvailable("garbage", "1.3.7"))
    }

    @Test
    fun testUpdateAvailable_invalidCurrentVersion_isFalse() {
        assertFalse(isUpdateAvailable("1.3.8", ""))
        assertFalse(isUpdateAvailable("1.3.8", "not-a-version"))
    }

    // ---------------------------------------------------------------
    // isCheckDue: last checked time vs 24h interval
    // ---------------------------------------------------------------

    private val interval24h = 24L * 60 * 60 * 1000

    @Test
    fun testCheckDue_neverChecked_isTrue() {
        assertTrue(isCheckDue(0L, 1000L, interval24h))
        assertTrue(isCheckDue(-1L, 1000L, interval24h))
    }

    @Test
    fun testCheckDue_lessThan24h_isFalse() {
        val now = 10_000_000_000L
        val lastChecked = now - (interval24h - 1)
        assertFalse(isCheckDue(lastChecked, now, interval24h))
        assertFalse(isCheckDue(now, now, interval24h))
    }

    @Test
    fun testCheckDue_exactly24hOrMore_isTrue() {
        val now = 10_000_000L
        val lastChecked = now - interval24h
        assertTrue(isCheckDue(lastChecked, now, interval24h))
        val older = now - (interval24h * 5)
        assertTrue(isCheckDue(older, now, interval24h))
    }

    @Test
    fun testCheckDue_futureTimestamp_clockSkew_isTrue() {
        // Clock set backwards (timestamp in the future): safe behaviour = re-check.
        val futureTimestamp = 10_000_000L + (interval24h * 2)
        assertTrue(isCheckDue(futureTimestamp, 10_000_000L, interval24h))
    }

    // ---------------------------------------------------------------
    // shouldShowUpdateIcon: settings + data combination
    // ---------------------------------------------------------------

    @Test
    fun testShowIcon_allToggleCombinations() {
        val current = "1.3.7"

        // Icon enabled + update available -> true
        assertTrue(shouldShowUpdateIcon(true, "1.3.8", current))
        // Icon disabled + update available -> false
        assertFalse(shouldShowUpdateIcon(false, "1.3.8", current))
        // Icon enabled + no update -> false
        assertFalse(shouldShowUpdateIcon(true, "1.3.7", current))
        // Icon disabled + no update -> false
        assertFalse(shouldShowUpdateIcon(false, "1.3.7", current))
        // Icon enabled + stale/invalid data -> false
        assertFalse(shouldShowUpdateIcon(true, null, current))
        assertFalse(shouldShowUpdateIcon(true, "", current))
    }

    // ---------------------------------------------------------------
    // Release notes cleaning helper
    // ---------------------------------------------------------------

    @Test
    fun testCleanReleaseNotes_stripsMarkdownAndHtml() {
        assertEquals(
            "Some release note text done",
            LastKnownReleaseStore.cleanReleaseNotes("## Some *release* `note` - text_ > done")
        )
        assertEquals("", LastKnownReleaseStore.cleanReleaseNotes(""))
        assertEquals("", LastKnownReleaseStore.cleanReleaseNotes("   "))
        assertEquals("Title text", LastKnownReleaseStore.cleanReleaseNotes("<b>Title</b> text"))
    }

    @Test
    fun testSemanticVersionParse_invalidReturnsNull() {
        assertNull(SemanticVersion.parse(null))
        assertNull(SemanticVersion.parse(""))
        assertNull(SemanticVersion.parse("latest"))
        assertNull(SemanticVersion.parse("1.4"))
        assertNull(SemanticVersion.parse("1.4.0-rc1"))
        assertEquals(10, SemanticVersion.parse("1.3.10")!!.patch)
        assertEquals(10, SemanticVersion.parse("v1.3.10")!!.patch)
        assertEquals("1.3.10", SemanticVersion.parse("v1.3.10")!!.toString())
    }
}
