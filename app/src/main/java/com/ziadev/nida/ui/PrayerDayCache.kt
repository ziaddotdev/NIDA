package com.ziadev.nida.ui

import com.ziadev.nida.prayer.CalculationConfig
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerEngine
import com.ziadev.nida.prayer.PrayerLocation
import java.time.LocalDate

/**
 * Keeps the prayer days that have already been calculated.
 *
 * A day's prayer times are a pure function of the city, the calculation config and the date, so
 * they cannot change while those three stay the same. [NidaViewModel] rebuilds NidaUiState on every
 * minute tick to move the countdown, and that rebuild used to recalculate the three days around
 * today plus the whole selected month (up to 31 days) on Dispatchers.Default every minute, even
 * while the settings screen was open and nothing on screen used them.
 *
 * With this cache a tick re-derives only the next-prayer status from days it already has. A day is
 * recalculated when the city, the method or the date changes, which is exactly when its result
 * would come out different.
 *
 * Every entry is dropped when the location or the config changes, because it was computed with the
 * old one, and the map keeps at most [maxEntries] days so flipping through months cannot grow it
 * without limit.
 */
internal class PrayerDayCache(private val maxEntries: Int = 256) {

    private val lock = Any()
    private var context: Pair<PrayerLocation, CalculationConfig>? = null
    private val days = object : LinkedHashMap<LocalDate, PrayerDay>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<LocalDate, PrayerDay>): Boolean =
            size > maxEntries
    }

    fun day(location: PrayerLocation, config: CalculationConfig, date: LocalDate): PrayerDay {
        val key = location to config
        synchronized(lock) {
            if (key != context) {
                context = key
                days.clear()
            }
            days[date]?.let { return it }
        }
        val computed = PrayerEngine.calculateDay(location, date, config)
        synchronized(lock) {
            if (context == key) days[date] = computed
        }
        return computed
    }

    /** The [count] days starting at [start], calculating only the days that are not cached yet. */
    fun range(
        location: PrayerLocation,
        config: CalculationConfig,
        start: LocalDate,
        count: Int
    ): List<PrayerDay> = (0 until count).map { offset ->
        day(location, config, start.plusDays(offset.toLong()))
    }
}
