package com.ziadev.nida.location

import com.ziadev.nida.data.CityTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class TimeZoneResolverAndLocationTest {

    @Test
    fun `resolve returns true geographic timezone even when device default is PST`() {
        val originalTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            // Offline bounding-box / nearest-city resolution (no country code)
            assertEquals("Africa/Cairo", TimeZoneResolver.resolve(30.0444, 31.2357))
            assertEquals("Africa/Cairo", TimeZoneResolver.resolve(31.2001, 29.9187)) // Alexandria
            assertEquals("Africa/Cairo", TimeZoneResolver.resolve(24.0889, 32.8998)) // Aswan
            assertEquals("Asia/Riyadh", TimeZoneResolver.resolve(21.4225, 39.8262)) // Makkah
            assertEquals("Asia/Dubai", TimeZoneResolver.resolve(25.2048, 55.2708)) // Dubai
            assertEquals("Asia/Amman", TimeZoneResolver.resolve(31.9454, 35.9284)) // Amman
            assertEquals("Africa/Casablanca", TimeZoneResolver.resolve(33.5731, -7.5898)) // Casablanca
            assertEquals("Europe/London", TimeZoneResolver.resolve(51.5074, -0.1278)) // London

            // Country-code lookup takes precedence
            assertEquals("Africa/Cairo", TimeZoneResolver.resolve(30.0, 31.0, "EG"))
            assertEquals("Asia/Riyadh", TimeZoneResolver.resolve(24.7, 46.7, "sa"))

            // Multi-zone country (US) falls back to nearest city / solar longitude, never blindly PST for NY
            assertEquals("America/New_York", TimeZoneResolver.resolve(40.7128, -74.0060, "US"))
            // Remote ocean point at +30°E resolves to UTC+02:00 solar offset, not America/Los_Angeles
            assertEquals("+02:00", TimeZoneResolver.resolve(0.0, 30.0, null))
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun `formatOffsetAr outputs Arabic-Indic digits including Egypt DST`() {
        val winter = Instant.parse("2026-12-23T10:00:00Z")
        val summer = Instant.parse("2026-06-21T10:00:00Z")
        assertEquals("UTC+٢", TimeZoneResolver.formatOffsetAr("Africa/Cairo", winter))
        assertEquals("UTC+٣", TimeZoneResolver.formatOffsetAr("Africa/Cairo", summer))
    }

    @Test
    fun `isBetterFix prefers accurate GPS fix over slightly newer coarse network fix`() {
        val now = 1_000_000_000L
        val coarseNew = LocationFixCandidate(timestampMs = now - 5_000L, accuracyMeters = 2500f, hasAccuracy = true)
        val fineSlightlyOlder = LocationFixCandidate(timestampMs = now - 20_000L, accuracyMeters = 8f, hasAccuracy = true)
        assertTrue(LocationFixScoring.isBetterFix(fineSlightlyOlder, coarseNew, now))
        assertFalse(LocationFixScoring.isBetterFix(coarseNew, fineSlightlyOlder, now))
    }

    @Test
    fun `isBetterFix prefers fresh fix over stale fix`() {
        val now = 1_000_000_000L
        val staleAccurate = LocationFixCandidate(timestampMs = now - 600_000L, accuracyMeters = 5f, hasAccuracy = true)
        val freshMedium = LocationFixCandidate(timestampMs = now - 10_000L, accuracyMeters = 60f, hasAccuracy = true)
        assertTrue(LocationFixScoring.isBetterFix(freshMedium, staleAccurate, now))
        assertFalse(LocationFixScoring.isBetterFix(staleAccurate, freshMedium, now))
    }

    @Test
    fun `CityTable uses Haversine distance accurately`() {
        val cairo = CityTable.nearestCity(30.0444, 31.2357)
        assertEquals("cairo", cairo?.id)

        val giza = CityTable.nearestCity(30.0131, 31.2089)
        assertEquals("giza", giza?.id)

        // Mid-Mediterranean sea > 25 km from any city returns null for nearestCity
        assertNull(CityTable.nearestCity(34.5, 25.0))

        // Cairo to Alexandria is ~180 km
        val km = CityTable.distanceKm(30.0444, 31.2357, 31.2001, 29.9187)
        assertTrue("Expected ~180 km, got $km", km in 170.0..190.0)
    }
}
