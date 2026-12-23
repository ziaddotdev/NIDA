package com.ziadev.nida.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.TimeZone
import kotlin.math.abs

/**
 * Pure JVM acceptance tests matching spec §4.6 and §10.
 * Zero Android dependencies.
 */
class PrayerEngineTest {

    private fun minutesOfDay(day: PrayerDay, prayer: Prayer): Int {
        val lt = day.displayInstant(prayer).atZone(day.zoneId).toLocalTime()
        return lt.hour * 60 + lt.minute
    }

    private fun assertWithinMinutes(label: String, expected: String, actualDay: PrayerDay, prayer: Prayer, toleranceMin: Int = 1) {
        val expTime = LocalTime.parse(expected)
        val expMin = expTime.hour * 60 + expTime.minute
        val actMin = minutesOfDay(actualDay, prayer)
        val diff = abs(actMin - expMin)
        assertTrue(
            "$label ($prayer): expected $expected ($expMin), actual ${actualDay.displayInstant(prayer).atZone(actualDay.zoneId).toLocalTime()} ($actMin), diff=$diff min",
            diff <= toleranceMin
        )
    }

    @Test
    fun `cairo 23 dec 2026 matches verified AlAdhan and IslamicFinder fixtures within 1 minute`() {
        val cairo = PrayerLocation(
            id = "cairo",
            nameAr = "القاهرة",
            countryAr = "مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 0, // match reference APIs without elevation first
            timeZoneId = "Africa/Cairo"
        )
        val day = PrayerEngine.calculateDay(cairo, LocalDate.of(2026, 12, 23))

        assertTrue("Times must be strictly ordered", day.isStrictlyOrdered())
        // Verified fixture table from §4.6:
        assertWithinMinutes("Cairo 23 Dec 2026", "05:15", day, Prayer.FAJR, 1)
        assertWithinMinutes("Cairo 23 Dec 2026", "06:48", day, Prayer.SUNRISE, 1)
        assertWithinMinutes("Cairo 23 Dec 2026", "11:54", day, Prayer.DHUHR, 1)
        assertWithinMinutes("Cairo 23 Dec 2026", "14:42", day, Prayer.ASR, 1)
        assertWithinMinutes("Cairo 23 Dec 2026", "17:00", day, Prayer.MAGHRIB, 1)
        assertWithinMinutes("Cairo 23 Dec 2026", "18:24", day, Prayer.ISHA, 1)
    }

    @Test
    fun `cairo 21 june 2026 shifts by exactly 1 hour for DST UTC+3 vs UTC+2`() {
        val cairoSummer = PrayerLocation(
            id = "cairo_dst",
            nameAr = "القاهرة",
            countryAr = "مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23,
            timeZoneId = "Africa/Cairo"
        )
        val cairoFixedUtc2 = cairoSummer.copy(timeZoneId = "UTC+02:00")
        val date = LocalDate.of(2026, 6, 21)

        val dstDay = PrayerEngine.calculateDay(cairoSummer, date)
        val utc2Day = PrayerEngine.calculateDay(cairoFixedUtc2, date)

        assertTrue("Summer Cairo must be strictly ordered", dstDay.isStrictlyOrdered())
        // Underlying UTC instants must be identical
        assertEquals(utc2Day.dhuhrExact, dstDay.dhuhrExact)
        // Wall-clock local hour must differ by +1 hour (Africa/Cairo is UTC+3 in June)
        val dstOffset = ZoneId.of("Africa/Cairo").rules.getOffset(dstDay.dhuhrExact).totalSeconds
        assertEquals(3 * 3600, dstOffset)
        val dstLocal = dstDay.dhuhrDisplay.atZone(dstDay.zoneId).toLocalTime()
        val utc2Local = utc2Day.dhuhrDisplay.atZone(utc2Day.zoneId).toLocalTime()
        assertEquals(60L, Duration.between(utc2Local, dstLocal).toMinutes())
    }

    @Test
    fun `egypt oct 2026 DST fallback transitions cleanly from UTC+3 to UTC+2`() {
        val cairo = PrayerLocation(
            id = "cairo",
            nameAr = "القاهرة",
            countryAr = "مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23,
            timeZoneId = "Africa/Cairo"
        )
        val oct29 = PrayerEngine.calculateDay(cairo, LocalDate.of(2026, 10, 29)) // Last Thursday of Oct 2026
        val oct30 = PrayerEngine.calculateDay(cairo, LocalDate.of(2026, 10, 30)) // Friday after fallback
        assertTrue(oct29.isStrictlyOrdered())
        assertTrue(oct30.isStrictlyOrdered())
        // Solar dhuhr UTC instant moves by < 2 minutes across 1 day; wall-clock drops ~1 hour
        val diffWallMin = Duration.between(
            oct30.dhuhrDisplay.atZone(oct30.zoneId).toLocalTime(),
            oct29.dhuhrDisplay.atZone(oct29.zoneId).toLocalTime()
        ).toMinutes()
        assertTrue("Expected ~60 min wall-clock shift across DST end, got $diffWallMin", abs(diffWallMin - 60) <= 3)
    }

    @Test
    fun `london 21 june 2026 high latitude seventh of night produces valid ordered times`() {
        val london = PrayerLocation(
            id = "london",
            nameAr = "لندن",
            countryAr = "بريطانيا",
            latitude = 51.5074,
            longitude = -0.1278,
            elevationMeters = 11,
            timeZoneId = "Europe/London"
        )
        val config = CalculationConfig(
            method = NidaMethod.MUSLIM_WORLD_LEAGUE,
            highLatitudeOption = HighLatitudeOption.SEVENTH_OF_THE_NIGHT
        )
        val date = LocalDate.of(2026, 6, 21)
        val day = PrayerEngine.calculateDay(london, date, config)

        assertTrue("London summer times must be ordered", day.isStrictlyOrdered())
        assertTrue("Fajr must be before Sunrise", day.fajrExact.isBefore(day.sunriseExact))
        assertTrue("Isha must be after Maghrib", day.ishaExact.isAfter(day.maghribExact))
        val ishaLocalDate = day.ishaExact.atZone(day.zoneId).toLocalDate()
        assertEquals("Isha should not cross midnight with SEVENTH_OF_THE_NIGHT", date, ishaLocalDate)
    }

    @Test
    fun `cape town southern hemisphere has valid ordered times`() {
        val capeTown = PrayerLocation(
            id = "cape_town",
            nameAr = "كيب تاون",
            countryAr = "جنوب أفريقيا",
            latitude = -33.9249,
            longitude = 18.4241,
            elevationMeters = 25,
            timeZoneId = "Africa/Johannesburg"
        )
        val winter = PrayerEngine.calculateDay(capeTown, LocalDate.of(2026, 6, 21))
        val summer = PrayerEngine.calculateDay(capeTown, LocalDate.of(2026, 12, 21))

        assertTrue(winter.isStrictlyOrdered())
        assertTrue(summer.isStrictlyOrdered())
        // In southern hemisphere, winter (June) has later Fajr than summer (Dec)
        assertTrue(
            winter.fajrDisplay.atZone(winter.zoneId).toLocalTime()
                .isAfter(summer.fajrDisplay.atZone(summer.zoneId).toLocalTime())
        )
    }

    @Test
    fun `elevation correction shifts sunrise earlier and maghrib later at Taif 1500m`() {
        val taif0 = PrayerLocation(
            id = "taif",
            nameAr = "الطائف",
            countryAr = "السعودية",
            latitude = 21.2703,
            longitude = 40.4158,
            elevationMeters = 0,
            timeZoneId = "Asia/Riyadh"
        )
        val taif1500 = taif0.copy(elevationMeters = 1500)
        val date = LocalDate.of(2026, 3, 21)

        val d0 = PrayerEngine.calculateDay(taif0, date)
        val d1500 = PrayerEngine.calculateDay(taif1500, date)

        val sunriseDiffSec = Duration.between(d1500.sunriseExact, d0.sunriseExact).seconds
        val maghribDiffSec = Duration.between(d0.maghribExact, d1500.maghribExact).seconds

        // Spec §4.4: at 1,500m dip ≈ 1.13°, roughly 4–6 minutes
        assertTrue("Expected sunrise ~4-6 min earlier, got ${sunriseDiffSec}s", sunriseDiffSec in 240..360)
        assertTrue("Expected maghrib ~4-6 min later, got ${maghribDiffSec}s", maghribDiffSec in 240..360)
        assertTrue(d1500.isStrictlyOrdered())
    }

    @Test
    fun `manual adjustment shifts only targeted prayer`() {
        val cairo = PrayerLocation(
            id = "cairo",
            nameAr = "القاهرة",
            countryAr = "مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23,
            timeZoneId = "Africa/Cairo"
        )
        val base = PrayerEngine.calculateDay(cairo, LocalDate.of(2026, 12, 23))
        val adj = PrayerEngine.calculateDay(
            cairo,
            LocalDate.of(2026, 12, 23),
            CalculationConfig(adjustments = PrayerAdjustmentsConfig(maghrib = 3, fajr = -2))
        )

        assertEquals(3L, Duration.between(base.maghribExact, adj.maghribExact).toMinutes())
        assertEquals(-2L, Duration.between(base.fajrExact, adj.fajrExact).toMinutes())
        assertEquals(0L, Duration.between(base.dhuhrExact, adj.dhuhrExact).toMinutes())
    }

    @Test
    fun `cairo keeps Africa_Cairo times even when device default timezone is PST`() {
        val originalTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            val cairo = PrayerLocation(
                id = "cairo",
                nameAr = "القاهرة",
                countryAr = "مصر",
                latitude = 30.0444,
                longitude = 31.2357,
                elevationMeters = 23,
                timeZoneId = "Africa/Cairo"
            )
            val date = LocalDate.of(2026, 12, 23)
            val yesterday = PrayerEngine.calculateDay(cairo, date.minusDays(1))
            val today = PrayerEngine.calculateDay(cairo, date)
            val tomorrow = PrayerEngine.calculateDay(cairo, date.plusDays(1))
            // Must format around 05:14-05:15 in Africa/Cairo, NOT 19:14 PST
            assertWithinMinutes("Cairo under PST JVM", "05:15", today, Prayer.FAJR, 2)
            assertWithinMinutes("Cairo under PST JVM", "11:54", today, Prayer.DHUHR, 2)

            // Simulate the screenshot clock instant: 2026-12-22 19:53 PST (= 2026-12-23 05:53 Cairo)
            val screenshotInstant = LocalDate.of(2026, 12, 22)
                .atTime(19, 53)
                .atZone(ZoneId.of("America/Los_Angeles"))
                .toInstant()
            val next = PrayerEngine.nextObligatoryPrayer(screenshotInstant, yesterday, today, tomorrow)
            assertEquals("Next prayer at 05:53 Cairo should be Dhuhr", Prayer.DHUHR, next.nextPrayer)
            assertTrue("secondsRemaining must be strictly positive", next.secondsRemaining > 0L)
            assertTrue("totalDurationSeconds must be positive", next.totalDurationSeconds > 0L)
            assertTrue("fractionElapsed must be in [0,1]", next.fractionElapsed in 0f..1f)
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun `glyphState transitions cleanly between IN_PRAYER_TIME, BETWEEN_PRAYERS, and AFTER_LAST_PRAYER`() {
        val cairo = PrayerLocation(
            id = "cairo",
            nameAr = "القاهرة",
            countryAr = "مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            elevationMeters = 23,
            timeZoneId = "Africa/Cairo"
        )
        val date = LocalDate.of(2026, 12, 23)
        val yesterday = PrayerEngine.calculateDay(cairo, date.minusDays(1))
        val today = PrayerEngine.calculateDay(cairo, date)
        val tomorrow = PrayerEngine.calculateDay(cairo, date.plusDays(1))

        val justAfterFajr = today.fajrExact.plusSeconds(10 * 60)
        assertEquals(
            DayGlyphState.IN_PRAYER_TIME,
            PrayerEngine.nextObligatoryPrayer(justAfterFajr, yesterday, today, tomorrow).glyphState
        )

        val afterSunrise = today.sunriseExact.plusSeconds(5 * 60)
        val afterSunriseStatus = PrayerEngine.nextObligatoryPrayer(afterSunrise, yesterday, today, tomorrow)
        assertEquals(DayGlyphState.BETWEEN_PRAYERS, afterSunriseStatus.glyphState)
        assertEquals(Prayer.FAJR, afterSunriseStatus.previousPrayer)

        val justAfterDhuhr = today.dhuhrExact.plusSeconds(10 * 60)
        assertEquals(
            DayGlyphState.IN_PRAYER_TIME,
            PrayerEngine.nextObligatoryPrayer(justAfterDhuhr, yesterday, today, tomorrow).glyphState
        )

        val lateNight = today.ishaExact.plusSeconds(60 * 60)
        assertEquals(
            DayGlyphState.AFTER_LAST_PRAYER,
            PrayerEngine.nextObligatoryPrayer(lateNight, yesterday, today, tomorrow).glyphState
        )
    }
}
