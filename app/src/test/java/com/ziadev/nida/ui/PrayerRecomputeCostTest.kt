package com.ziadev.nida.ui

import com.ziadev.nida.prayer.CalculationConfig
import com.ziadev.nida.prayer.PrayerEngine
import com.ziadev.nida.prayer.PrayerLocation
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

/**
 * What one minute tick costs, before and after [PrayerDayCache], measured on the JVM.
 *
 * NidaUiState is rebuilt on every minute tick. Before the cache that rebuild recalculated the three
 * days around today plus the whole selected month (34 days) on Dispatchers.Default, every minute,
 * on every screen. The "before" path below is exactly that work; the "after" path is what the view
 * model does now: read the days it already has.
 *
 * The numbers are written to app/build/recompute-cost.txt so CI can print them next to the build.
 */
class PrayerRecomputeCostTest {

    private val cairo = PrayerLocation(
        id = "cairo",
        nameAr = "القاهرة",
        countryAr = "مصر",
        latitude = 30.0444,
        longitude = 31.2357,
        elevationMeters = 23,
        timeZoneId = "Africa/Cairo"
    )
    private val config = CalculationConfig()
    private val today: LocalDate = LocalDate.of(2026, 12, 23)
    private val month: YearMonth = YearMonth.from(today)

    /** The work a single tick did before the cache. */
    private fun oldTick() {
        PrayerEngine.calculateDay(cairo, today.minusDays(1), config)
        PrayerEngine.calculateDay(cairo, today, config)
        PrayerEngine.calculateDay(cairo, today.plusDays(1), config)
        PrayerEngine.calculateRange(cairo, month.atDay(1), month.lengthOfMonth(), config)
    }

    /** The work a single tick does now: everything it needs is already calculated. */
    private fun newTick(cache: PrayerDayCache) {
        cache.day(cairo, config, today.minusDays(1))
        cache.day(cairo, config, today)
        cache.day(cairo, config, today.plusDays(1))
        cache.range(cairo, config, month.atDay(1), month.lengthOfMonth())
    }

    @Test
    fun aTickCostsLessWithTheCache() {
        val runs = 30
        repeat(3) { oldTick() }
        val before = (1..runs).map { millis { oldTick() } }

        val cache = PrayerDayCache()
        newTick(cache)
        val after = (1..runs).map { millis { newTick(cache) } }

        val beforeMedian = before.sorted()[before.size / 2]
        val afterMedian = after.sorted()[after.size / 2]
        val report = buildString {
            appendLine("prayer recompute cost per minute tick (JVM, ${runs} runs)")
            appendLine("before, month + three days recalculated: median ${fmt(beforeMedian)} ms (min ${fmt(before.min())}, max ${fmt(before.max())})")
            appendLine("after, days read from the cache:        median ${fmt(afterMedian)} ms (min ${fmt(after.min())}, max ${fmt(after.max())})")
            appendLine("days recalculated per tick: before 34, after 0")
        }
        println(report)
        File("build/recompute-cost.txt").apply { parentFile?.mkdirs() }.writeText(report)

        assertTrue(
            "a tick with the cache should be faster than one that recalculates the month",
            afterMedian < beforeMedian
        )
    }

    private fun millis(block: () -> Unit): Double {
        val start = System.nanoTime()
        block()
        return (System.nanoTime() - start) / 1_000_000.0
    }

    private fun fmt(value: Double): String = String.format("%.2f", value)
}
