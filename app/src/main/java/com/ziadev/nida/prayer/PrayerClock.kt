package com.ziadev.nida.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * NIDA-Fix-03 §6: Arabic-Indic digits everywhere in the UI, ٠١٢٣٤٥٦٧٨٩.
 *
 * The mapping is written here, character by character, instead of trusting a locale.
 * `ar-EG-u-nu-arab` renders Arabic-Indic on most phones and Latin on some, a phone whose
 * default locale is not Arabic ignores it, and a `Locale` that changes under the app turns
 * one screen into two numeral systems. Ten characters in a table cannot do any of that.
 */
object NidaDigits {

    private const val ARABIC = "٠١٢٣٤٥٦٧٨٩"

    /** Replaces every ASCII digit, and leaves everything else alone. */
    fun of(text: String): String = buildString(text.length) {
        for (ch in text) append(if (ch in '0'..'9') ARABIC[ch - '0'] else ch)
    }

    fun of(value: Long): String = of(value.toString())

    fun of(value: Int): String = of(value.toLong())
}

/** One prayer on one solar day. The instant is UTC; the zone is only for display. */
data class PrayerMoment(val prayer: Prayer, val instant: Instant)

/**
 * The next obligatory prayer, the immediately preceding moment ([previous], may be Sunrise),
 * and the obligatory prayer that started the current interval ([start], never Sunrise).
 */
data class NextPrayer(
    val target: PrayerMoment,
    val previous: PrayerMoment,
    val start: PrayerMoment = previous
)

data class Countdown(val hours: Long, val minutes: Long, val seconds: Long) {
    val totalSeconds: Long get() = hours * 3600L + minutes * 60L + seconds
}

/**
 * Every conversion between an instant and something a person reads happens here, once.
 *
 * Rules this file exists to enforce (NIDA-Fix-03 & Fix-05):
 *  1. An Instant is never turned into a clock time anywhere else. No offset arithmetic,
 *     no "+2", no hardcoded Cairo hours.
 *  2. A LocalTime is only turned back into an Instant with a real ZoneId, never with
 *     ZoneOffset.UTC. Doing that is what shifts every prayer by the zone offset.
 *  3. Display is always 24-hour, Arabic-Indic digits, and one format in one place.
 *  4. Every digit a person reads goes through [NidaDigits]. No `String.format` result reaches
 *     a Text without it, and no locale decides the digits for us.
 */
object PrayerClock {

    private val HH_MM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    private const val MINUTE_MS = 60_000L

    /**
     * Fix-05 §2.2: land a quarter second after the minute boundary so both the prayer flip
     * and the rounded-up countdown match the new minute immediately.
     */
    private const val TICK_OFFSET_MS = 250L

    /** Wall clock in [zone]. The only place an Instant becomes a time a human sees. */
    fun wallClock(instant: Instant, zone: ZoneId): LocalTime = instant.atZone(zone).toLocalTime()

    /** "٠٥:١٤" in [zone]. 24-hour, never a 12-hour pattern, never a manual +12. */
    fun format(instant: Instant, zone: ZoneId): String =
        NidaDigits.of(wallClock(instant, zone).format(HH_MM))

    /** Single pre-formatted countdown string ("٣:٥٠") in Arabic-Indic digits via [NidaDigits]. */
    fun formatCountdown(countdown: Countdown): String =
        NidaDigits.of(String.format(Locale.ROOT, "%d:%02d", countdown.hours, countdown.minutes))

    /**
     * The hours half of a countdown on its own, for the hero's hours block. The hero prints the
     * two halves as separate runs so each one can carry its own unit label underneath.
     */
    fun formatCountdownHours(countdown: Countdown): String = NidaDigits.of(countdown.hours)

    /** The minutes half, always two digits, so ٥ minutes never prints as a lone ٥. */
    fun formatCountdownMinutes(countdown: Countdown): String =
        NidaDigits.of(String.format(Locale.ROOT, "%02d", countdown.minutes))

    /**
     * Rebuild an Instant from a wall clock, using the zone's real rules, so DST is the
     * platform's problem and not ours.
     */
    fun instantAt(date: LocalDate, time: LocalTime, zone: ZoneId): Instant =
        date.atTime(time).atZone(zone).toInstant()

    /** Remaining time, never negative. */
    fun countdown(target: Instant, now: Instant): Countdown {
        val seconds = Duration.between(now, target).seconds.coerceAtLeast(0L)
        return Countdown(seconds / 3600L, (seconds % 3600L) / 60L, seconds % 60L)
    }

    /**
     * Fix-05 §2.2: rounds any remaining seconds up to the next whole minute so a
     * hours:minutes label matches wall-clock subtraction (e.g. 4:58:59 -> 4:59).
     */
    fun countdownRoundedUp(raw: Countdown): Countdown {
        val leftMinutes = raw.hours * 60L + raw.minutes + if (raw.seconds > 0L) 1L else 0L
        return Countdown(leftMinutes / 60L, leftMinutes % 60L, 0L)
    }

    /** Convenience overload converting total remaining seconds into a rounded-up Countdown. */
    fun countdownRoundedUp(secondsRemaining: Long): Countdown {
        val safe = secondsRemaining.coerceAtLeast(0L)
        val raw = Countdown(safe / 3600L, (safe % 3600L) / 60L, safe % 60L)
        return countdownRoundedUp(raw)
    }

    /**
     * Milliseconds from [now] to a quarter second after the next whole minute.
     *
     * Uses epoch modulo instead of `truncatedTo(MINUTES).plusMinutes(1)` so DST transitions
     * never stall the ticker for an hour (Fix-05 §7.1).
     */
    fun millisUntilNextMinute(now: Instant): Long {
        val intoMinute = Math.floorMod(now.toEpochMilli(), MINUTE_MS)
        return MINUTE_MS - intoMinute + TICK_OFFSET_MS
    }

    /** Fraction of the interval [from, to] already elapsed, clamped to 0f..1f. */
    fun progress(from: Instant, to: Instant, now: Instant): Float {
        val span = Duration.between(from, to).seconds
        if (span <= 0L) return 0f
        val done = Duration.between(from, now).seconds.toDouble()
        return (done / span.toDouble()).coerceIn(0.0, 1.0).toFloat()
    }

    /**
     * Returns all six moments of [day] ordered strictly by instant.
     */
    fun momentsOf(day: PrayerDay, useDisplayInstant: Boolean = false): List<PrayerMoment> =
        Prayer.entries
            .map { p -> PrayerMoment(p, if (useDisplayInstant) day.displayInstant(p) else day.exactInstant(p)) }
            .sortedBy { it.instant }

    /**
     * The next obligatory prayer strictly after [now]. Sunrise is skipped as both a target
     * and an interval [start], while remaining a valid [previous] moment so day state
     * switches from InPrayer to Between after Sunrise (Fix-05 §4).
     */
    fun next(
        today: PrayerDay,
        tomorrow: PrayerDay?,
        now: Instant,
        yesterday: PrayerDay? = null
    ): NextPrayer? {
        val ordered = buildList {
            yesterday?.let { addAll(momentsOf(it)) }
            addAll(momentsOf(today))
            tomorrow?.let { addAll(momentsOf(it)) }
        }.sortedBy { it.instant }

        val index = ordered.indexOfFirst { it.prayer.isObligatory && it.instant.isAfter(now) }
        if (index < 0) return null

        val prior = ordered.subList(0, index).filter { !it.instant.isAfter(now) }
        val previous = prior.lastOrNull() ?: ordered[index]
        val start = prior.lastOrNull { it.prayer.isObligatory } ?: previous
        return NextPrayer(target = ordered[index], previous = previous, start = start)
    }
}
