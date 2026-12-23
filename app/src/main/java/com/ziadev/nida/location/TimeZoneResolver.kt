package com.ziadev.nida.location

import com.ziadev.nida.data.CityTable
import com.ziadev.nida.prayer.NidaDigits
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.roundToInt

/**
 * Pure Kotlin/JVM offline geographic timezone resolver.
 *
 * Ensures GPS fixes and custom coordinates NEVER inherit an unrelated device timezone
 * (e.g. an emulator set to America/Los_Angeles computing prayer times for Cairo).
 */
object TimeZoneResolver {

    /** Primary IANA zone for single-zone countries (ISO-3166 alpha-2). */
    private val COUNTRY_ZONES: Map<String, String> = mapOf(
        "EG" to "Africa/Cairo",
        "SA" to "Asia/Riyadh",
        "AE" to "Asia/Dubai",
        "KW" to "Asia/Kuwait",
        "QA" to "Asia/Qatar",
        "BH" to "Asia/Bahrain",
        "OM" to "Asia/Muscat",
        "YE" to "Asia/Aden",
        "JO" to "Asia/Amman",
        "PS" to "Asia/Jerusalem",
        "IL" to "Asia/Jerusalem",
        "LB" to "Asia/Beirut",
        "SY" to "Asia/Damascus",
        "IQ" to "Asia/Baghdad",
        "SD" to "Africa/Khartoum",
        "LY" to "Africa/Tripoli",
        "TN" to "Africa/Tunis",
        "DZ" to "Africa/Algiers",
        "MA" to "Africa/Casablanca",
        "MR" to "Africa/Nouakchott",
        "SO" to "Africa/Mogadishu",
        "DJ" to "Africa/Djibouti",
        "TR" to "Europe/Istanbul",
        "GB" to "Europe/London",
        "IE" to "Europe/Dublin",
        "FR" to "Europe/Paris",
        "DE" to "Europe/Berlin",
        "NL" to "Europe/Amsterdam",
        "BE" to "Europe/Brussels",
        "IT" to "Europe/Rome",
        "ES" to "Europe/Madrid",
        "CH" to "Europe/Zurich",
        "AT" to "Europe/Vienna",
        "SE" to "Europe/Stockholm",
        "NO" to "Europe/Oslo",
        "DK" to "Europe/Copenhagen",
        "FI" to "Europe/Helsinki",
        "GR" to "Europe/Athens",
        "MY" to "Asia/Kuala_Lumpur",
        "SG" to "Asia/Singapore",
        "PK" to "Asia/Karachi",
        "IN" to "Asia/Kolkata",
        "BD" to "Asia/Dhaka",
        "ZA" to "Africa/Johannesburg",
        "NG" to "Africa/Lagos",
        "KE" to "Africa/Nairobi",
        "JP" to "Asia/Tokyo",
        "KR" to "Asia/Seoul",
        "CN" to "Asia/Shanghai"
    )

    private data class BoundingBoxZone(
        val minLat: Double,
        val maxLat: Double,
        val minLon: Double,
        val maxLon: Double,
        val zoneId: String
    )

    /** Offline regional fallback boxes ordered from tightest to widest. */
    private val BOUNDING_BOXES: List<BoundingBoxZone> = listOf(
        // Egypt (including Sinai & Upper Egypt)
        BoundingBoxZone(22.0, 31.7, 24.7, 36.9, "Africa/Cairo"),
        // Lebanon
        BoundingBoxZone(33.05, 34.7, 35.05, 36.65, "Asia/Beirut"),
        // Palestine
        BoundingBoxZone(29.5, 33.35, 34.2, 35.65, "Asia/Jerusalem"),
        // Jordan
        BoundingBoxZone(29.15, 33.4, 34.95, 39.3, "Asia/Amman"),
        // Kuwait
        BoundingBoxZone(28.5, 30.15, 46.5, 48.5, "Asia/Kuwait"),
        // Bahrain
        BoundingBoxZone(25.55, 26.35, 50.3, 50.85, "Asia/Bahrain"),
        // Qatar
        BoundingBoxZone(24.45, 26.25, 50.7, 51.7, "Asia/Qatar"),
        // UAE
        BoundingBoxZone(22.6, 26.2, 51.5, 56.5, "Asia/Dubai"),
        // Oman
        BoundingBoxZone(16.6, 26.4, 52.0, 59.9, "Asia/Muscat"),
        // Saudi Arabia
        BoundingBoxZone(16.3, 32.2, 34.5, 55.7, "Asia/Riyadh"),
        // Iraq
        BoundingBoxZone(29.0, 37.4, 38.8, 48.6, "Asia/Baghdad"),
        // Syria
        BoundingBoxZone(32.3, 37.35, 35.7, 42.4, "Asia/Damascus"),
        // Yemen
        BoundingBoxZone(12.1, 19.0, 42.5, 54.6, "Asia/Aden"),
        // Sudan
        BoundingBoxZone(8.6, 22.25, 21.8, 38.6, "Africa/Khartoum"),
        // Libya
        BoundingBoxZone(19.5, 33.2, 9.3, 25.15, "Africa/Tripoli"),
        // Tunisia
        BoundingBoxZone(30.2, 37.6, 7.5, 11.6, "Africa/Tunis"),
        // Algeria
        BoundingBoxZone(18.9, 37.1, -1.5, 12.0, "Africa/Algiers"),
        // Morocco (placed before wide regional boxes so Casablanca/Rabat never match Algeria)
        BoundingBoxZone(27.6, 36.0, -13.2, -1.0, "Africa/Casablanca"),
        // Turkey
        BoundingBoxZone(35.8, 42.15, 25.6, 44.85, "Europe/Istanbul"),
        // United Kingdom
        BoundingBoxZone(49.9, 60.9, -8.6, 1.8, "Europe/London")
    )

    fun resolve(latitude: Double, longitude: Double, countryCode: String? = null): String {
        val normalizedCode = countryCode?.trim()?.uppercase()
        if (!normalizedCode.isNullOrEmpty()) {
            COUNTRY_ZONES[normalizedCode]?.let { return it }
        }

        // Exact nearby city beats coarse bounding boxes along country borders.
        CityTable.nearestCityWithin(latitude, longitude, maxDistanceKm = 120.0)
            ?.let { return it.timeZoneId }

        // Check Morocco before Algeria in case a point sits near the western border.
        if (latitude in 27.6..36.0 && longitude in -13.2..-1.5) return "Africa/Casablanca"

        BOUNDING_BOXES.firstOrNull {
            latitude in it.minLat..it.maxLat && longitude in it.minLon..it.maxLon
        }?.let { return it.zoneId }

        CityTable.nearestCityWithin(latitude, longitude, maxDistanceKm = 250.0)
            ?.let { return it.timeZoneId }

        // Last-resort offline solar-time offset from longitude (never an unrelated phone TZ).
        val offsetHours = (longitude / 15.0).roundToInt().coerceIn(-12, 14)
        return ZoneOffset.ofHours(offsetHours).id
    }

    /** Formats current UTC offset in Arabic-Indic digits (e.g. "UTC+٢", "UTC+٣", "UTC-٨"). */
    fun formatOffsetAr(zoneId: String, at: Instant): String {
        val zone = runCatching { ZoneId.of(zoneId) }.getOrNull() ?: return zoneId
        val totalSeconds = zone.rules.getOffset(at).totalSeconds
        val sign = if (totalSeconds >= 0) "+" else "-"
        val absSec = kotlin.math.abs(totalSeconds)
        val hours = absSec / 3600
        val mins = (absSec % 3600) / 60
        val label = if (mins == 0) {
            "UTC$sign$hours"
        } else {
            "UTC$sign$hours:${mins.toString().padStart(2, '0')}"
        }
        return NidaDigits.of(label)
    }
}
