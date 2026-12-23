package com.ziadev.nida.data

import com.ziadev.nida.prayer.PrayerLocation

/**
 * Built-in offline city table with coordinates, elevation (meters), and IANA timezone IDs.
 */
object CityTable {
    val DEFAULT_CITY = PrayerLocation(
        id = "cairo",
        nameAr = "القاهرة",
        countryAr = "مصر",
        latitude = 30.0444,
        longitude = 31.2357,
        elevationMeters = 23,
        timeZoneId = "Africa/Cairo"
    )

    val CITIES: List<PrayerLocation> = listOf(
        DEFAULT_CITY,
        PrayerLocation("giza", "الجيزة", "مصر", 30.0131, 31.2089, 21, "Africa/Cairo"),
        PrayerLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 5, "Africa/Cairo"),
        PrayerLocation("mansoura", "المنصورة", "مصر", 31.0409, 31.3785, 10, "Africa/Cairo"),
        PrayerLocation("tanta", "طنطا", "مصر", 30.7865, 31.0004, 14, "Africa/Cairo"),
        PrayerLocation("zagazig", "الزقازيق", "مصر", 30.5877, 31.5020, 13, "Africa/Cairo"),
        PrayerLocation("damanhour", "دمنهور", "مصر", 31.0341, 30.4682, 8, "Africa/Cairo"),
        PrayerLocation("ismailia", "الإسماعيلية", "مصر", 30.5965, 32.2715, 13, "Africa/Cairo"),
        PrayerLocation("port_said", "بورسعيد", "مصر", 31.2653, 32.3019, 2, "Africa/Cairo"),
        PrayerLocation("suez", "السويس", "مصر", 29.9668, 32.5498, 12, "Africa/Cairo"),
        PrayerLocation("fayoum", "الفيوم", "مصر", 29.3084, 30.8428, 25, "Africa/Cairo"),
        PrayerLocation("beni_suef", "بني سويف", "مصر", 29.0661, 31.0994, 32, "Africa/Cairo"),
        PrayerLocation("minya", "المنيا", "مصر", 28.0871, 30.7618, 43, "Africa/Cairo"),
        PrayerLocation("asyut", "أسيوط", "مصر", 27.1783, 31.1859, 55, "Africa/Cairo"),
        PrayerLocation("sohag", "سوهاج", "مصر", 26.5569, 31.6948, 61, "Africa/Cairo"),
        PrayerLocation("qena", "قنا", "مصر", 26.1551, 32.7160, 74, "Africa/Cairo"),
        PrayerLocation("luxor", "الأقصر", "مصر", 25.6872, 32.6396, 76, "Africa/Cairo"),
        PrayerLocation("aswan", "أسوان", "مصر", 24.0889, 32.8998, 114, "Africa/Cairo"),
        PrayerLocation("hurghada", "الغردقة", "مصر", 27.2579, 33.8116, 14, "Africa/Cairo"),
        PrayerLocation("sharm", "شرم الشيخ", "مصر", 27.9158, 34.3299, 46, "Africa/Cairo"),
        PrayerLocation("marsa_matrouh", "مرسى مطروح", "مصر", 31.3543, 27.2373, 18, "Africa/Cairo"),
        PrayerLocation("new_cairo", "القاهرة الجديدة", "مصر", 30.0074, 31.4913, 265, "Africa/Cairo"),
        PrayerLocation("october_6", "السادس من أكتوبر", "مصر", 29.9285, 30.9188, 170, "Africa/Cairo"),
        PrayerLocation("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 277, "Asia/Riyadh"),
        PrayerLocation("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6112, 608, "Asia/Riyadh"),
        PrayerLocation("jeddah", "جدة", "السعودية", 21.4858, 39.1925, 12, "Asia/Riyadh"),
        PrayerLocation("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 612, "Asia/Riyadh"),
        PrayerLocation("taif", "الطائف", "السعودية", 21.2703, 40.4158, 1500, "Asia/Riyadh"),
        PrayerLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 5, "Asia/Dubai"),
        PrayerLocation("abu_dhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, 6, "Asia/Dubai"),
        PrayerLocation("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 16, "Asia/Kuwait"),
        PrayerLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, 10, "Asia/Qatar"),
        PrayerLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, 777, "Asia/Amman"),
        PrayerLocation("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, 754, "Asia/Jerusalem"),
        PrayerLocation("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 40, "Asia/Beirut"),
        PrayerLocation("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 690, "Asia/Damascus"),
        PrayerLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 34, "Asia/Baghdad"),
        PrayerLocation("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 381, "Africa/Khartoum"),
        PrayerLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, 25, "Africa/Tunis"),
        PrayerLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 24, "Africa/Algiers"),
        PrayerLocation("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, 27, "Africa/Casablanca"),
        PrayerLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 40, "Europe/Istanbul"),
        PrayerLocation("london", "لندن", "بريطانيا", 51.5074, -0.1278, 11, "Europe/London"),
        PrayerLocation("paris", "باريس", "فرنسا", 48.8566, 2.3522, 35, "Europe/Paris"),
        PrayerLocation("berlin", "برلين", "ألمانيا", 52.5200, 13.4050, 34, "Europe/Berlin"),
        PrayerLocation("oslo", "أوسلو", "النرويج", 59.9139, 10.7522, 23, "Europe/Oslo"),
        PrayerLocation("kuala_lumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, 60, "Asia/Kuala_Lumpur"),
        PrayerLocation("cape_town", "كيب تاون", "جنوب أفريقيا", -33.9249, 18.4241, 25, "Africa/Johannesburg"),
        PrayerLocation("new_york", "نيويورك", "أمريكا", 40.7128, -74.0060, 10, "America/New_York")
    )

    fun search(query: String): List<PrayerLocation> {
        val q = query.trim()
        if (q.isEmpty()) return CITIES
        return CITIES.filter {
            it.nameAr.contains(q, ignoreCase = true) ||
                it.countryAr.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true)
        }
    }

    private const val EARTH_RADIUS_KM = 6371.0

    /** Great-circle Haversine distance in kilometers. */
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2.0) * kotlin.math.sin(dLat / 2.0) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2.0) * kotlin.math.sin(dLon / 2.0)
        val c = 2.0 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    fun nearestCity(latitude: Double, longitude: Double): PrayerLocation? =
        nearestCityWithin(latitude, longitude, maxDistanceKm = 25.0)

    fun nearestCityWithin(
        latitude: Double,
        longitude: Double,
        maxDistanceKm: Double
    ): PrayerLocation? {
        return CITIES.minByOrNull { city ->
            distanceKm(latitude, longitude, city.latitude, city.longitude)
        }?.takeIf { city ->
            distanceKm(latitude, longitude, city.latitude, city.longitude) <= maxDistanceKm
        }
    }
}
