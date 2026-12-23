package com.ziadev.nida.prayer

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerAdjustments
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import com.batoulapps.adhan2.model.Rounding
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sqrt

/**
 * Pure Kotlin/JVM prayer calculation engine wrapping com.batoulapps.adhan:adhan2:0.0.7.
 * Zero android.* imports.
 *
 * Key spec guarantees:
 * - Never double-adds Dhuhr +1 minute for EGYPTIAN (already inside adhan2's methodAdjustments).
 * - Applies elevation horizon dip correction: dipArcMin = 1.76 * sqrt(elevationMeters) to Sunrise and Maghrib.
 * - Applies Umm al-Qura +30 min on Isha during Hijri month 9 (Ramadan).
 * - Separates unrounded exact instants (for scheduling) from nearest-minute rounded instants (for display).
 * - Enforces monotonic ordering Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha, falling back safely if violated.
 */
object PrayerEngine {

    /**
     * Horizon dip in arcminutes from observer elevation (§4.4).
     */
    fun elevationDipArcMinutes(elevationMeters: Int): Double {
        if (elevationMeters <= 0) return 0.0
        return 1.76 * sqrt(elevationMeters.toDouble())
    }

    /**
     * Approximate time shift in seconds caused by a horizon dip of [dipArcMinutes]
     * at latitude [latitudeDegrees] and day of year [dayOfYear].
     *
     * Uses the standard solar altitude derivative: dt = dAlt / (15 deg/hour * cos(lat) * cos(decl))
     * At Cairo (30°N, 23m): dip ≈ 8.44' = 0.141° → ~38 seconds (under a minute).
     * At Taif (21°N, 1500m): dip ≈ 68.16' = 1.136° → ~5 minutes.
     */
    fun elevationShiftSeconds(elevationMeters: Int, latitudeDegrees: Double, date: LocalDate): Long {
        if (elevationMeters <= 0) return 0L
        val dipDeg = elevationDipArcMinutes(elevationMeters) / 60.0
        val latRad = Math.toRadians(latitudeDegrees.coerceIn(-65.0, 65.0))
        // Solar declination approximation (sufficient for the small elevation derivative)
        val declDeg = -23.44 * cos(Math.toRadians((360.0 / 365.0) * (date.dayOfYear + 10)))
        val declRad = Math.toRadians(declDeg)
        val denom = (cos(latRad) * cos(declRad)).coerceAtLeast(0.15)
        // Earth rotates 15 degrees per 3600 seconds -> 240 seconds per degree
        val shiftSeconds = (dipDeg / denom) * 240.0
        return shiftSeconds.roundToLong().coerceIn(0L, 1200L)
    }

    fun isRamadan(date: LocalDate): Boolean = runCatching {
        val hijrah = HijrahDate.from(date)
        hijrah.get(ChronoField.MONTH_OF_YEAR) == 9
    }.getOrDefault(false)

    private fun buildParameters(
        coordinates: Coordinates,
        config: CalculationConfig,
        date: LocalDate
    ): CalculationParameters {
        val base = when (config.method) {
            NidaMethod.OTHER -> CalculationParameters(
                fajrAngle = config.customFajrAngle.coerceIn(10.0, 25.0),
                ishaAngle = config.customIshaAngle.coerceIn(10.0, 25.0),
                method = CalculationMethod.OTHER
            )
            else -> config.method.adhanMethod.parameters
        }

        val ramadanIshaExtra =
            if (config.method == NidaMethod.UMM_AL_QURA && isRamadan(date)) 30 else 0

        val madhab = when (config.madhab) {
            MadhabOption.SHAFI -> Madhab.SHAFI
            MadhabOption.HANAFI -> Madhab.HANAFI
        }

        val highLatRule = when (config.highLatitudeOption) {
            HighLatitudeOption.AUTO -> HighLatitudeRule.recommendedFor(coordinates)
            HighLatitudeOption.MIDDLE_OF_THE_NIGHT -> HighLatitudeRule.MIDDLE_OF_THE_NIGHT
            HighLatitudeOption.SEVENTH_OF_THE_NIGHT -> HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            HighLatitudeOption.TWILIGHT_ANGLE -> HighLatitudeRule.TWILIGHT_ANGLE
        }

        // Preserve adhan2's built-in methodAdjustments (e.g., EGYPTIAN dhuhr = +1) without doubling.
        val userAdj = PrayerAdjustments(
            fajr = config.adjustments.fajr,
            sunrise = config.adjustments.sunrise,
            dhuhr = config.adjustments.dhuhr,
            asr = config.adjustments.asr,
            maghrib = config.adjustments.maghrib,
            isha = config.adjustments.isha + ramadanIshaExtra
        )

        return base.copy(
            madhab = madhab,
            highLatitudeRule = highLatRule,
            prayerAdjustments = userAdj,
            rounding = Rounding.NONE
        )
    }

    fun calculateDay(
        location: PrayerLocation,
        date: LocalDate,
        config: CalculationConfig = CalculationConfig(),
        allowFallback: Boolean = true
    ): PrayerDay {
        val zone = location.zoneId()
        val coordinates = Coordinates(location.latitude, location.longitude)
        val params = buildParameters(coordinates, config, date)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val pt = PrayerTimes(coordinates, dateComponents, params)

        val elevShiftSec = if (config.elevationCorrectionEnabled && abs(location.latitude) < 66.0) {
            elevationShiftSeconds(location.elevationMeters, location.latitude, date)
        } else {
            0L
        }
        val elevDipMin = if (config.elevationCorrectionEnabled) {
            elevationDipArcMinutes(location.elevationMeters)
        } else {
            0.0
        }

        val fajrExact = Instant.ofEpochMilli(pt.fajr.toEpochMilliseconds())
        // Elevated observer sees sunrise earlier and sunset later.
        val sunriseExact = Instant.ofEpochMilli(pt.sunrise.toEpochMilliseconds()).minusSeconds(elevShiftSec)
        val dhuhrExact = Instant.ofEpochMilli(pt.dhuhr.toEpochMilliseconds())
        val asrExact = Instant.ofEpochMilli(pt.asr.toEpochMilliseconds())
        val maghribExact = Instant.ofEpochMilli(pt.maghrib.toEpochMilliseconds()).plusSeconds(elevShiftSec)
        val ishaExact = Instant.ofEpochMilli(pt.isha.toEpochMilliseconds())

        val day = PrayerDay(
            date = date,
            zoneId = zone,
            fajrExact = fajrExact,
            sunriseExact = sunriseExact,
            dhuhrExact = dhuhrExact,
            asrExact = asrExact,
            maghribExact = maghribExact,
            ishaExact = ishaExact,
            fajrDisplay = roundToNearestMinute(fajrExact),
            sunriseDisplay = roundToNearestMinute(sunriseExact),
            dhuhrDisplay = roundToNearestMinute(dhuhrExact),
            asrDisplay = roundToNearestMinute(asrExact),
            maghribDisplay = roundToNearestMinute(maghribExact),
            ishaDisplay = roundToNearestMinute(ishaExact),
            elevationDipMinutes = elevDipMin,
            usedFallback = false
        )

        if (!day.isStrictlyOrdered() && allowFallback) {
            val prev = calculateDay(location, date.minusDays(1), config, allowFallback = false)
            if (prev.isStrictlyOrdered()) {
                return prev.copy(date = date, usedFallback = true)
            }
        }
        return day
    }

    fun calculateRange(
        location: PrayerLocation,
        startDate: LocalDate,
        days: Int,
        config: CalculationConfig = CalculationConfig()
    ): List<PrayerDay> = (0 until days).map { offset ->
        calculateDay(location, startDate.plusDays(offset.toLong()), config)
    }

    fun roundToNearestMinute(instant: Instant): Instant {
        val epochSec = instant.epochSecond
        val nanos = instant.nano
        val secInMin = ((epochSec % 60L) + 60L) % 60L
        val roundedSec = if (secInMin > 30L || (secInMin == 30L && nanos >= 0)) {
            epochSec + (60L - secInMin)
        } else {
            epochSec - secInMin
        }
        return Instant.ofEpochSecond(roundedSec)
    }

    /**
     * Resolves the current/next obligatory prayer and progress fraction for Home screen.
     * Delegates to [PrayerClock.next] so interval start never resets at Sunrise (Fix-05 §4).
     */
    fun nextObligatoryPrayer(
        now: Instant,
        yesterday: PrayerDay,
        today: PrayerDay,
        tomorrow: PrayerDay
    ): NextPrayerStatus {
        val next = PrayerClock.next(today = today, tomorrow = tomorrow, now = now, yesterday = yesterday)
        if (next != null) {
            val isTomorrow = next.target.instant.atZone(today.zoneId).toLocalDate() != today.date
            val targetDay = when {
                isTomorrow -> tomorrow
                else -> today
            }
            return buildNextStatus(
                nextPrayer = next.target.prayer,
                nextInstant = next.target.instant,
                nextDisplay = targetDay.displayInstant(next.target.prayer),
                startPrayer = next.start.prayer,
                startInstant = next.start.instant,
                previousMomentPrayer = next.previous.prayer,
                now = now,
                isTomorrow = isTomorrow
            )
        }

        // Fallback if even tomorrow is behind `now`: advance cleanly.
        return buildNextStatus(
            nextPrayer = Prayer.FAJR,
            nextInstant = tomorrow.exactInstant(Prayer.FAJR),
            nextDisplay = tomorrow.displayInstant(Prayer.FAJR),
            startPrayer = Prayer.ISHA,
            startInstant = today.exactInstant(Prayer.ISHA),
            previousMomentPrayer = Prayer.ISHA,
            now = now,
            isTomorrow = true
        )
    }

    private fun buildNextStatus(
        nextPrayer: Prayer,
        nextInstant: Instant,
        nextDisplay: Instant,
        startPrayer: Prayer,
        startInstant: Instant,
        previousMomentPrayer: Prayer,
        now: Instant,
        isTomorrow: Boolean
    ): NextPrayerStatus {
        val totalSec = Duration.between(startInstant, nextInstant).seconds.coerceAtLeast(1L)
        val remainingSec = PrayerClock.countdown(nextInstant, now).totalSeconds
        val glyphState = when {
            previousMomentPrayer == Prayer.ISHA -> DayGlyphState.AFTER_LAST_PRAYER
            previousMomentPrayer.isObligatory -> DayGlyphState.IN_PRAYER_TIME
            else -> DayGlyphState.BETWEEN_PRAYERS
        }
        return NextPrayerStatus(
            nextPrayer = nextPrayer,
            nextInstant = nextInstant,
            nextDisplayInstant = nextDisplay,
            previousPrayer = startPrayer,
            previousInstant = startInstant,
            fractionElapsed = PrayerClock.progress(startInstant, nextInstant, now),
            totalDurationSeconds = totalSec,
            secondsRemaining = remainingSec,
            isTomorrow = isTomorrow,
            glyphState = glyphState
        )
    }

    /**
     * Checks if the most recent obligatory prayer was missed within [maxLookbackMinutes].
     */
    fun lastElapsedPrayer(now: Instant, today: PrayerDay): Pair<Prayer, Instant>? {
        val elapsed = Prayer.OBLIGATORY.filter { today.exactInstant(it).isBefore(now) }
        val last = elapsed.lastOrNull() ?: return null
        return last to today.exactInstant(last)
    }

    fun formatLocalTime(instant: Instant, zoneId: ZoneId, useArabicNumerals: Boolean = false): String =
        ArabicFormat.formatTime(instant, zoneId, useArabicNumerals)
}
