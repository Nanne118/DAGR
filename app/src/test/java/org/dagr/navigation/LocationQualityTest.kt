package org.dagr.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationQualityTest {
    @Test
    fun firstFixIsAlwaysAccepted() {
        assertTrue(isBetterFix(FixQuality(0, 50f, "network"), null))
    }

    @Test
    fun recentGpsFixIsNotReplacedByLessAccurateNetworkFix() {
        val gps = FixQuality(10_000, 5f, "gps")
        assertFalse(isBetterFix(FixQuality(12_000, 30f, "network"), gps))
    }

    @Test
    fun networkFixTakesOverWhenGpsFixGoesStale() {
        val gps = FixQuality(10_000, 5f, "gps")
        assertTrue(isBetterFix(FixQuality(10_000 + FIX_REPLACE_AFTER_MILLIS + 1, 30f, "network"), gps))
    }

    @Test
    fun moreAccurateFixWins() {
        val network = FixQuality(10_000, 30f, "network")
        assertTrue(isBetterFix(FixQuality(11_000, 6f, "gps"), network))
    }

    @Test
    fun newerFixFromSameProviderWinsDespiteSlightlyWorseAccuracy() {
        val gps = FixQuality(10_000, 4f, "gps")
        assertTrue(isBetterFix(FixQuality(11_000, 6f, "gps"), gps))
    }

    @Test
    fun muchOlderFixIsRejected() {
        val current = FixQuality(100_000, 30f, "network")
        assertFalse(isBetterFix(FixQuality(10_000, 3f, "gps"), current))
    }

    @Test
    fun describesFreshAndStaleFixes() {
        assertEquals("GPS FIX ±4 M", describeFix("gps", 4.2f, 1_000))
        assertEquals("NETWORK FIX ±25 M", describeFix("network", 25f, 0))
        assertEquals("LAST GPS FIX 45S AGO", describeFix("gps", 4f, 45_000))
        assertEquals("LAST NETWORK FIX 5 MIN AGO", describeFix("network", 25f, 300_000))
    }
}
