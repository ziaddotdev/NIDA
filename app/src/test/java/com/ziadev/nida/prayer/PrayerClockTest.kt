package com.ziadev.nida.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Fixtures from NIDA-Build-Spec §4.6 and NIDA-Fix-03 §10:
 * Cairo, 30.0444 N, 31.2357 E, Africa/Cairo, Egyptian General Authority of Survey, Asr Shafi.
 */
class PrayerClockTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")
    private val day: LocalDate = LocalDate.of(2026, 12, 23)
    private val screenshotDay: LocalDate = LocalDate.of(2026, 12, 22)

    private fun cairoDay(date: LocalDate, times: Map<Prayer, String>): PrayerDay {
        fun inst(p: Prayer) = PrayerClock.instantAt(date, LocalTime.parse(times.getValue(p)), cairo)
        return PrayerDay(
            date = date,
            zoneId = cairo,
            fajrExact = inst(Prayer.FAJR),
            sunriseExact = inst(Prayer.SUNRISE),
            dhuhrExact = inst(Prayer.DHUHR),
            asrExact = inst(Prayer.ASR),
            maghribExact = inst(Prayer.MAGHRIB),
            ishaExact = inst(Prayer.ISHA),
            fajrDisplay = inst(Prayer.FAJR),
            sunriseDisplay = inst(Prayer.SUNRISE),
            dhuhrDisplay = inst(Prayer.DHUHR),
            asrDisplay = inst(Prayer.ASR),
            maghribDisplay = inst(Prayer.MAGHRIB),
            ishaDisplay = inst(Prayer.ISHA)
        )
    }

    private val dec23 = cairoDay(
        day,
        mapOf(
            Prayer.FAJR to "05:15",
            Prayer.SUNRISE to "06:48",
            Prayer.DHUHR to "11:54",
            Prayer.ASR to "14:42",
            Prayer.MAGHRIB to "17:00",
            Prayer.ISHA to "18:24"
        )
    )

    private val dec22 = cairoDay(
        screenshotDay,
        mapOf(
            Prayer.FAJR to "05:14",
            Prayer.SUNRISE to "06:47",
            Prayer.DHUHR to "11:55",
            Prayer.ASR to "14:41",
            Prayer.MAGHRIB to "17:01",
            Prayer.ISHA to "18:23"
        )
    )

    private fun at(hhmm: String): Instant =
        PrayerClock.instantAt(screenshotDay, LocalTime.parse(hhmm), cairo)

    @Test
    fun `display is the Cairo wall clock, 24 hour`() {
        assertEquals("٠٥:١٥", PrayerClock.format(dec23.exactInstant(Prayer.FAJR), cairo))
        assertEquals("٠٦:٤٨", PrayerClock.format(dec23.exactInstant(Prayer.SUNRISE), cairo))
        assertEquals("١١:٥٤", PrayerClock.format(dec23.exactInstant(Prayer.DHUHR), cairo))
        assertEquals("١٤:٤٢", PrayerClock.format(dec23.exactInstant(Prayer.ASR), cairo))
        assertEquals("١٧:٠٠", PrayerClock.format(dec23.exactInstant(Prayer.MAGHRIB), cairo))
        assertEquals("١٨:٢٤", PrayerClock.format(dec23.exactInstant(Prayer.ISHA), cairo))
    }

    @Test
    fun `rebuilding a local time as UTC is what shifted the app by two hours`() {
        val wrong = LocalDateTime.of(2026, 12, 23, 11, 54).toInstant(ZoneOffset.UTC)
        assertEquals("١٣:٥٤", PrayerClock.format(wrong, cairo))

        val right = PrayerClock.instantAt(day, LocalTime.of(11, 54), cairo)
        assertEquals("١١:٥٤", PrayerClock.format(right, cairo))
    }

    @Test
    fun `next prayer at 08_05 is Dhuhr, three hours fifty, and sunrise is skipped`() {
        val next = PrayerClock.next(dec22, null, at("08:05"))
        assertNotNull(next)
        assertEquals(Prayer.DHUHR, next!!.target.prayer)
        assertEquals(Prayer.SUNRISE, next.previous.prayer)

        val c = PrayerClock.countdown(next.target.instant, at("08:05"))
        assertEquals(3L, c.hours)
        assertEquals(50L, c.minutes)
        assertEquals(0L, c.seconds)
        assertEquals("٣:٥٠", PrayerClock.formatCountdown(c))
    }

    @Test
    fun `next prayer never lands on sunrise`() {
        val next = PrayerClock.next(dec22, null, at("05:20"))
        assertEquals(Prayer.DHUHR, next!!.target.prayer)
    }

    @Test
    fun `after isha the countdown rolls to tomorrow fajr`() {
        val tomorrow = cairoDay(
            screenshotDay.plusDays(1),
            mapOf(
                Prayer.FAJR to "05:15",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:55",
                Prayer.ASR to "14:42",
                Prayer.MAGHRIB to "17:01",
                Prayer.ISHA to "18:24"
            )
        )
        val next = PrayerClock.next(dec22, tomorrow, at("23:00"))
        assertNotNull(next)
        assertEquals(Prayer.FAJR, next!!.target.prayer)
        assertEquals(tomorrow.date, next.target.instant.atZone(cairo).toLocalDate())
        assertEquals(6L, PrayerClock.countdown(next.target.instant, at("23:00")).hours)
    }

    @Test
    fun `summer date uses UTC plus three, not a fixed plus two`() {
        val summer = LocalDate.of(2026, 6, 21)
        val dhuhr = PrayerClock.instantAt(summer, LocalTime.of(11, 54), cairo)
        assertEquals("١١:٥٤", PrayerClock.format(dhuhr, cairo))
        assertEquals(3 * 3600, cairo.rules.getOffset(dhuhr).totalSeconds)
    }

    @Test
    fun `ring progress is the elapsed fraction of the interval, clamped`() {
        val from = dec22.exactInstant(Prayer.SUNRISE)
        val to = dec22.exactInstant(Prayer.DHUHR)
        val p = PrayerClock.progress(from, to, at("08:05"))
        assertTrue(p > 0.24f && p < 0.26f)
        assertEquals(0f, PrayerClock.progress(from, to, at("05:00")), 0.0001f)
        assertEquals(1f, PrayerClock.progress(from, to, at("12:30")), 0.0001f)
    }

    @Test
    fun `digits are Arabic-Indic, mapped by hand and not by a locale`() {
        assertEquals("٠١٢٣٤٥٦٧٨٩", NidaDigits.of("0123456789"))
        assertEquals("٠٥:١٤", NidaDigits.of("05:14"))
        assertEquals("٣:٥٠", NidaDigits.of("3:50"))
        assertEquals("٦٢٪", NidaDigits.of("62٪"))
        assertEquals("عدّى ٦٢٪ من الوقت", NidaDigits.of("عدّى 62٪ من الوقت"))
        assertEquals("الظهر ١١:٥٥", NidaDigits.of("الظهر 11:55"))
        assertEquals("", NidaDigits.of(""))
        assertEquals("٣", NidaDigits.of(3L))
        assertEquals("٢٠٢٦", NidaDigits.of(2026))
        assertFalse(NidaDigits.of("2026-12-23 11:55").any { it in '0'..'9' })
    }

    @Test
    fun `a formatted time never carries a Latin digit`() {
        val text = PrayerClock.format(dec22.exactInstant(Prayer.ASR), cairo)
        assertEquals("١٤:٤١", text)
        assertFalse(text.any { it in '0'..'9' })
    }

    @Test
    fun `countdown never goes negative`() {
        val c = PrayerClock.countdown(at("11:54"), at("12:30"))
        assertEquals(0L, c.totalSeconds)
    }

    @Test
    fun `the next prayer comes from the clock alone in every moment of the day`() {
        val d22 = LocalDate.of(2026, 12, 22)
        val d23 = LocalDate.of(2026, 12, 23)
        val d24 = LocalDate.of(2026, 12, 24)

        val dec23Fix = cairoDay(
            d23,
            mapOf(
                Prayer.FAJR to "05:13",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:52",
                Prayer.ASR to "14:40",
                Prayer.MAGHRIB to "17:00",
                Prayer.ISHA to "18:24"
            )
        )
        val dec24Fix = cairoDay(
            d24,
            mapOf(
                Prayer.FAJR to "05:13",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:51",
                Prayer.ASR to "14:39",
                Prayer.MAGHRIB to "16:59",
                Prayer.ISHA to "18:24"
            )
        )
        fun atOn(date: LocalDate, hhmm: String): Instant =
            PrayerClock.instantAt(date, LocalTime.parse(hhmm), cairo)

        data class NextCase(
            val label: String,
            val now: Instant,
            val target: Instant,
            val start: Instant,
            val previous: Instant
        )

        val cases = listOf(
            // Midnight: next is Fajr, interval starts at yesterday's Isha.
            NextCase("00:30", atOn(d23, "00:30"), atOn(d23, "05:13"), atOn(d22, "18:23"), atOn(d22, "18:23")),
            // Between Fajr and Sunrise: still in Fajr time, Sunrise is not an interval start.
            NextCase("05:30", atOn(d23, "05:30"), atOn(d23, "11:52"), atOn(d23, "05:13"), atOn(d23, "05:13")),
            // After Sunrise: interval start stays Fajr, previous moment becomes Sunrise.
            NextCase("06:53", atOn(d23, "06:53"), atOn(d23, "11:52"), atOn(d23, "05:13"), atOn(d23, "06:48")),
            // After Isha: target is tomorrow's Fajr, interval starts at today's Isha.
            NextCase("19:00", atOn(d23, "19:00"), atOn(d24, "05:13"), atOn(d23, "18:24"), atOn(d23, "18:24"))
        )

        cases.forEach { c ->
            val next = PrayerClock.next(dec23Fix, dec24Fix, c.now, dec22)!!
            assertEquals("${c.label}: target", c.target, next.target.instant)
            assertEquals("${c.label}: start", c.start, next.start.instant)
            assertEquals("${c.label}: previous", c.previous, next.previous.instant)
            assertFalse("${c.label}: start in the future", next.start.instant.isAfter(c.now))
            assertFalse("${c.label}: previous in the future", next.previous.instant.isAfter(c.now))
        }
    }

    @Test
    fun `the 06_53 countdown is 4 hours 59 and progress grows from 06_37`() {
        val d23 = LocalDate.of(2026, 12, 23)
        val dec23Fix = cairoDay(
            d23,
            mapOf(
                Prayer.FAJR to "05:13",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:52",
                Prayer.ASR to "14:40",
                Prayer.MAGHRIB to "17:00",
                Prayer.ISHA to "18:24"
            )
        )
        val dec24Fix = cairoDay(
            d23.plusDays(1),
            mapOf(
                Prayer.FAJR to "05:13",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:51",
                Prayer.ASR to "14:39",
                Prayer.MAGHRIB to "16:59",
                Prayer.ISHA to "18:24"
            )
        )
        val earlyNow = LocalDateTime.parse("2026-12-23T06:37:00.250").atZone(cairo).toInstant()
        val laterNow = LocalDateTime.parse("2026-12-23T06:53:00.250").atZone(cairo).toInstant()

        val earlyNext = PrayerClock.next(dec23Fix, dec24Fix, earlyNow, dec22)!!
        val laterNext = PrayerClock.next(dec23Fix, dec24Fix, laterNow, dec22)!!

        assertEquals(Prayer.DHUHR, earlyNext.target.prayer)
        assertEquals(Prayer.DHUHR, laterNext.target.prayer)
        assertEquals("٥:١٥", PrayerClock.formatCountdown(PrayerClock.countdownRoundedUp(PrayerClock.countdown(earlyNext.target.instant, earlyNow))))
        assertEquals("٤:٥٩", PrayerClock.formatCountdown(PrayerClock.countdownRoundedUp(PrayerClock.countdown(laterNext.target.instant, laterNow))))

        val earlyProgress = PrayerClock.progress(earlyNext.start.instant, earlyNext.target.instant, earlyNow)
        val laterProgress = PrayerClock.progress(laterNext.start.instant, laterNext.target.instant, laterNow)
        assertTrue("progress must grow across Sunrise", laterProgress > earlyProgress)
        assertTrue("21 percent at 06:37", earlyProgress in 0.20f..0.22f)
        assertTrue("25 percent at 06:53", laterProgress in 0.24f..0.26f)
    }

    @Test
    fun `the tick lands a quarter second after the minute`() {
        fun atMs(local: String): Instant = LocalDateTime.parse(local).atZone(cairo).toInstant()
        assertEquals(47_850L, PrayerClock.millisUntilNextMinute(atMs("2026-12-23T06:53:12.400")))
        assertEquals(350L, PrayerClock.millisUntilNextMinute(atMs("2026-12-23T06:52:59.900")))
        assertEquals(60_250L, PrayerClock.millisUntilNextMinute(atMs("2026-12-23T06:53:00.000")))
    }
}
