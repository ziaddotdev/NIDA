package com.ziadev.nida.prayer

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Pure Kotlin/JVM prayer domain models. Zero android.* imports: the @Immutable markers are
 * Compose's stability annotations, which tell the compiler these values never change after
 * construction, so composables that take them can skip.
 */
enum class Prayer(val arabicName: String, val isObligatory: Boolean) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true);

    companion object {
        val OBLIGATORY: List<Prayer> = entries.filter { it.isObligatory }
    }
}

enum class MadhabOption(val arabicName: String) {
    SHAFI("الجمهور"),
    HANAFI("الحنفي")
}

enum class HighLatitudeOption(val arabicName: String) {
    AUTO("تلقائي حسب خط العرض"),
    MIDDLE_OF_THE_NIGHT("منتصف الليل"),
    SEVENTH_OF_THE_NIGHT("سُبع الليل"),
    TWILIGHT_ANGLE("زاوية الشفق")
}

@Immutable
data class PrayerLocation(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Int = 0,
    val timeZoneId: String = "Africa/Cairo",
    val isCustom: Boolean = false
) {
    fun zoneId(): ZoneId = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneId.systemDefault())
}

@Immutable
data class PrayerAdjustmentsConfig(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(prayer: Prayer): Int = when (prayer) {
        Prayer.FAJR -> fajr
        Prayer.SUNRISE -> sunrise
        Prayer.DHUHR -> dhuhr
        Prayer.ASR -> asr
        Prayer.MAGHRIB -> maghrib
        Prayer.ISHA -> isha
    }

    fun withPrayer(prayer: Prayer, minutes: Int): PrayerAdjustmentsConfig {
        val clamped = minutes.coerceIn(-30, 30)
        return when (prayer) {
            Prayer.FAJR -> copy(fajr = clamped)
            Prayer.SUNRISE -> copy(sunrise = clamped)
            Prayer.DHUHR -> copy(dhuhr = clamped)
            Prayer.ASR -> copy(asr = clamped)
            Prayer.MAGHRIB -> copy(maghrib = clamped)
            Prayer.ISHA -> copy(isha = clamped)
        }
    }

    val isZero: Boolean
        get() = fajr == 0 && sunrise == 0 && dhuhr == 0 && asr == 0 && maghrib == 0 && isha == 0
}

@Immutable
data class CalculationConfig(
    val method: NidaMethod = NidaMethod.EGYPTIAN,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val highLatitudeOption: HighLatitudeOption = HighLatitudeOption.AUTO,
    val customFajrAngle: Double = 19.5,
    val customIshaAngle: Double = 17.5,
    val elevationCorrectionEnabled: Boolean = true,
    val adjustments: PrayerAdjustmentsConfig = PrayerAdjustmentsConfig()
)

/**
 * Single solar day's prayer instants.
 * [exact] holds unrounded instants for alarm scheduling (§4.5).
 * [display] holds nearest-minute rounded instants for UI display (§4.5).
 */
@Immutable
data class PrayerDay(
    val date: LocalDate,
    val zoneId: ZoneId,
    val fajrExact: Instant,
    val sunriseExact: Instant,
    val dhuhrExact: Instant,
    val asrExact: Instant,
    val maghribExact: Instant,
    val ishaExact: Instant,
    val fajrDisplay: Instant,
    val sunriseDisplay: Instant,
    val dhuhrDisplay: Instant,
    val asrDisplay: Instant,
    val maghribDisplay: Instant,
    val ishaDisplay: Instant,
    val elevationDipMinutes: Double = 0.0,
    val usedFallback: Boolean = false
) {
    fun exactInstant(prayer: Prayer): Instant = when (prayer) {
        Prayer.FAJR -> fajrExact
        Prayer.SUNRISE -> sunriseExact
        Prayer.DHUHR -> dhuhrExact
        Prayer.ASR -> asrExact
        Prayer.MAGHRIB -> maghribExact
        Prayer.ISHA -> ishaExact
    }

    fun displayInstant(prayer: Prayer): Instant = when (prayer) {
        Prayer.FAJR -> fajrDisplay
        Prayer.SUNRISE -> sunriseDisplay
        Prayer.DHUHR -> dhuhrDisplay
        Prayer.ASR -> asrDisplay
        Prayer.MAGHRIB -> maghribDisplay
        Prayer.ISHA -> ishaDisplay
    }

    fun isStrictlyOrdered(): Boolean {
        val list = listOf(fajrExact, sunriseExact, dhuhrExact, asrExact, maghribExact, ishaExact)
        return list.zipWithNext().all { (a, b) -> a.isBefore(b) }
    }
}

enum class DayGlyphState {
    BETWEEN_PRAYERS,
    IN_PRAYER_TIME,
    AFTER_LAST_PRAYER
}

@Immutable
data class NextPrayerStatus(
    val nextPrayer: Prayer,
    val nextInstant: Instant,
    val nextDisplayInstant: Instant,
    val previousPrayer: Prayer,
    val previousInstant: Instant,
    val fractionElapsed: Float,
    val totalDurationSeconds: Long,
    val secondsRemaining: Long,
    val isTomorrow: Boolean,
    val glyphState: DayGlyphState = DayGlyphState.BETWEEN_PRAYERS
)

object ArabicFormat {
    fun formatTime(instant: Instant, zoneId: ZoneId, @Suppress("UNUSED_PARAMETER") useArabicNumerals: Boolean = true): String =
        PrayerClock.format(instant, zoneId)

    fun toArabicDigits(input: String): String = NidaDigits.of(input)

    fun formatNumber(value: Int, @Suppress("UNUSED_PARAMETER") useArabicNumerals: Boolean = true): String =
        NidaDigits.of(value)

    fun formatCountdownAr(secondsRemaining: Long, useArabicNumerals: Boolean): String {
        val totalMinutes = ((secondsRemaining + 59L) / 60L).coerceAtLeast(0L)
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        val hStr = formatNumber(hours.toInt(), useArabicNumerals)
        val mStr = formatNumber(mins.toInt(), useArabicNumerals)
        return when {
            totalMinutes == 0L -> "دلوقتي"
            hours == 0L -> "$mStr دقيقة"
            mins == 0L -> if (hours == 1L) "ساعة" else "$hStr ساعات"
            hours == 1L -> "ساعة و $mStr دقيقة"
            else -> "$hStr س و $mStr د"
        }
    }
}
