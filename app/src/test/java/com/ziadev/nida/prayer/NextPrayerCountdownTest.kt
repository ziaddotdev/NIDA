package com.ziadev.nida.prayer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * The home-screen countdown for the case in the v1.0.0 screenshots: Cairo, 19:44, next prayer
 * Fajr at 05:14 the next morning, nine hours and change away.
 *
 * The number on the screen is Arabic-Indic, and ٩ is easy to read as ٥ at a glance. These tests
 * pin the real value, so a countdown that drifts by a zone offset (the +2 [PrayerClock] exists to
 * prevent, applied twice) fails here instead of on a phone.
 */
class NextPrayerCountdownTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 23)

    private fun day(
        date: LocalDate,
        fajr: String,
        sunrise: String,
        dhuhr: String,
        asr: String,
        maghrib: String,
        isha: String
    ): PrayerDay {
        fun inst(time: String) = PrayerClock.instantAt(date, LocalTime.parse(time), cairo)
        return PrayerDay(
            date = date,
            zoneId = cairo,
            fajrExact = inst(fajr),
            sunriseExact = inst(sunrise),
            dhuhrExact = inst(dhuhr),
            asrExact = inst(asr),
            maghribExact = inst(maghrib),
            ishaExact = inst(isha),
            fajrDisplay = inst(fajr),
            sunriseDisplay = inst(sunrise),
            dhuhrDisplay = inst(dhuhr),
            asrDisplay = inst(asr),
            maghribDisplay = inst(maghrib),
            ishaDisplay = inst(isha)
        )
    }

    private val yesterday = day(today.minusDays(1), "05:13", "06:46", "11:54", "14:38", "17:07", "18:20")
    private val dec23 = day(today, "05:13", "06:46", "11:53", "14:39", "17:08", "18:21")
    private val dec24 = day(today.plusDays(1), "05:14", "06:47", "11:53", "14:39", "17:08", "18:22")
    private val dec24Fajr0513 = day(today.plusDays(1), "05:13", "06:47", "11:53", "14:39", "17:08", "18:22")

    private fun at(time: String): Instant = PrayerClock.instantAt(today, LocalTime.parse(time), cairo)

    @Test
    fun `19_44 with fajr at 05_14 shows 9_30, not 5_30`() {
        val now = at("19:44:05")
        val next = PrayerEngine.nextObligatoryPrayer(now, yesterday, dec23, dec24)

        assertEquals(Prayer.FAJR, next.nextPrayer)
        assertEquals(dec24.fajrExact, next.nextInstant)
        assertEquals(9L * 3600L + 29L * 60L + 55L, next.secondsRemaining)

        val shown = PrayerClock.formatCountdown(PrayerClock.countdownRoundedUp(next.secondsRemaining))
        assertEquals("٩:٣٠", shown)
        // Nine, not five: ٥ is the plain circle the timetable prints for 05:13.
        assertEquals('٩', shown.first())
        assertEquals(13, (next.fractionElapsed * 100f).roundToInt().coerceIn(0, 100))
    }

    @Test
    fun `19_44 with fajr at 05_13 shows 9_29 and the list still prints 05_13`() {
        val now = at("19:44")
        val next = PrayerEngine.nextObligatoryPrayer(now, yesterday, dec23, dec24Fajr0513)

        assertEquals(Prayer.FAJR, next.nextPrayer)
        assertEquals(9L * 3600L + 29L * 60L, next.secondsRemaining)
        assertEquals(
            "٩:٢٩",
            PrayerClock.formatCountdown(PrayerClock.countdownRoundedUp(next.secondsRemaining))
        )
        assertEquals("٠٥:١٣", PrayerClock.format(dec23.displayInstant(Prayer.FAJR), cairo))
    }

    @Test
    fun `the hero prints the same 9_29 as two blocks with a unit under each`() {
        val countdown = PrayerClock.countdownRoundedUp(9L * 3600L + 29L * 60L)

        // The hero splits the number: hours over its own label, minutes over theirs.
        assertEquals("٩", PrayerClock.formatCountdownHours(countdown))
        assertEquals("٢٩", PrayerClock.formatCountdownMinutes(countdown))
    }

    @Test
    fun `minutes keep a leading zero so the block never looks half empty`() {
        val countdown = PrayerClock.countdownRoundedUp(5L * 60L)

        assertEquals("٠", PrayerClock.formatCountdownHours(countdown))
        assertEquals("٠٥", PrayerClock.formatCountdownMinutes(countdown))
    }
}
