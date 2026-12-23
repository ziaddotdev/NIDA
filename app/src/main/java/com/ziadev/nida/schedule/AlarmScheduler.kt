package com.ziadev.nida.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ziadev.nida.MainActivity
import com.ziadev.nida.data.NidaSettings
import com.ziadev.nida.data.ScheduleRepository
import com.ziadev.nida.data.SettingsStore
import com.ziadev.nida.prayer.ArabicFormat
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerEngine
import java.time.Instant
import java.time.LocalDate

/**
 * Schedules a 7-day rolling window of adhan and pre-adhan alarms (§5.1, §5.2).
 * - Uses setAlarmClock for adhan alarms (Doze-immune, wakes screen).
 * - Uses setAlarmClock for pre-alerts when lead < 15 min, setExactAndAllowWhileIdle otherwise.
 * - Uses unique PendingIntent request codes per (prayer x dayOffset) with FLAG_IMMUTABLE.
 */
class AlarmScheduler(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val scheduleRepository: ScheduleRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    suspend fun recomputeAndSchedule(now: Instant = Instant.now()): Boolean {
        val settings = settingsStore.current()
        val loc = settings.effectiveLocation()
        val zone = loc.zoneId()
        val today = now.atZone(zone).toLocalDate()
        val config = settings.calculationConfig()

        // Cache 7 solar days starting yesterday through +6 so Home always has yesterday/today/tomorrow.
        val days = PrayerEngine.calculateRange(loc, today.minusDays(1), 8, config)
        scheduleRepository.replaceSchedule(days, now.toEpochMilli())
        settingsStore.setLastComputedAt(now.toEpochMilli())

        // Cancel existing 7-day slots before re-applying.
        cancelAllSlots()

        if (!settings.adhanMasterEnabled) {
            return true
        }

        val canExact = canScheduleExactAlarms()
        val upcomingDays = days.drop(1) // today .. today + 6

        upcomingDays.forEachIndexed { dayOffset, day ->
            for (prayer in Prayer.OBLIGATORY) {
                if (prayer !in settings.enabledPrayers) continue

                val adhanTrigger = day.exactInstant(prayer)
                    .minusSeconds(settings.safetyMarginMinutes * 60L)
                val displayTime = ArabicFormat.formatTime(
                    day.displayInstant(prayer),
                    zone,
                    settings.useArabicNumerals
                )

                if (adhanTrigger.isAfter(now)) {
                    scheduleAdhanAlarm(
                        requestCode = adhanRequestCode(prayer, dayOffset),
                        triggerAtMs = adhanTrigger.toEpochMilli(),
                        prayer = prayer,
                        displayTime = displayTime,
                        canExact = canExact
                    )
                }

                if (settings.preAdhanLeadMinutes > 0) {
                    val preTrigger = adhanTrigger.minusSeconds(settings.preAdhanLeadMinutes * 60L)
                    if (preTrigger.isAfter(now)) {
                        schedulePreAdhanAlarm(
                            requestCode = preRequestCode(prayer, dayOffset),
                            triggerAtMs = preTrigger.toEpochMilli(),
                            prayer = prayer,
                            leadMinutes = settings.preAdhanLeadMinutes,
                            displayTime = displayTime,
                            canExact = canExact
                        )
                    }
                }
            }
        }

        return canExact
    }

    private fun scheduleAdhanAlarm(
        requestCode: Int,
        triggerAtMs: Long,
        prayer: Prayer,
        displayTime: String,
        canExact: Boolean
    ) {
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            action = ACTION_ADHAN
            putExtra(EXTRA_PRAYER_NAME, prayer.arabicName)
            putExtra(EXTRA_PRAYER_TIME, displayTime)
        }
        val op = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (canExact) {
            val showIntent = PendingIntent.getActivity(
                context,
                9000,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMs, showIntent),
                op
            )
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, op)
        }
    }

    private fun schedulePreAdhanAlarm(
        requestCode: Int,
        triggerAtMs: Long,
        prayer: Prayer,
        leadMinutes: Int,
        displayTime: String,
        canExact: Boolean
    ) {
        val intent = Intent(context, PreAdhanReceiver::class.java).apply {
            action = ACTION_PRE_ADHAN
            putExtra(EXTRA_PRAYER_NAME, prayer.arabicName)
            putExtra(EXTRA_LEAD_MINUTES, leadMinutes)
            putExtra(EXTRA_PRAYER_TIME, displayTime)
        }
        val op = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!canExact) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, op)
        } else if (leadMinutes < 15) {
            // Spec §5.1: avoid 9-minute Doze throttling of setExactAndAllowWhileIdle
            val showIntent = PendingIntent.getActivity(
                context,
                9001,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMs, showIntent),
                op
            )
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, op)
        }
    }

    fun cancelAllSlots() {
        for (dayOffset in 0 until 7) {
            for (prayer in Prayer.OBLIGATORY) {
                val adhanIntent = Intent(context, AdhanReceiver::class.java).apply { action = ACTION_ADHAN }
                PendingIntent.getBroadcast(
                    context,
                    adhanRequestCode(prayer, dayOffset),
                    adhanIntent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )?.let { alarmManager.cancel(it) }

                val preIntent = Intent(context, PreAdhanReceiver::class.java).apply { action = ACTION_PRE_ADHAN }
                PendingIntent.getBroadcast(
                    context,
                    preRequestCode(prayer, dayOffset),
                    preIntent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )?.let { alarmManager.cancel(it) }
            }
        }
    }

    /**
     * Checks whether the device just missed a prayer while off and records a quiet banner (§5.3).
     * Never plays a late catch-up adhan.
     */
    suspend fun updateMissedPrayerNotice(settings: NidaSettings, now: Instant = Instant.now()) {
        val loc = settings.effectiveLocation()
        val zone = loc.zoneId()
        val today = now.atZone(zone).toLocalDate()
        val day = PrayerEngine.calculateDay(loc, today, settings.calculationConfig())
        val last = PrayerEngine.lastElapsedPrayer(now, day) ?: return
        val (prayer, instant) = last
        val elapsedMin = java.time.Duration.between(instant, now).toMinutes()
        if (elapsedMin in 1..25 && prayer in settings.enabledPrayers && settings.adhanMasterEnabled) {
            val timeStr = ArabicFormat.formatTime(day.displayInstant(prayer), zone, settings.useArabicNumerals)
            settingsStore.setMissedPrayer(prayer.arabicName, timeStr)
        } else if (elapsedMin > 25) {
            settingsStore.setMissedPrayer(null, null)
        }
    }

    companion object {
        const val ACTION_ADHAN = "com.ziadev.nida.ALARM_ADHAN"
        const val ACTION_PRE_ADHAN = "com.ziadev.nida.ALARM_PRE_ADHAN"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_LEAD_MINUTES = "extra_lead_minutes"

        private fun adhanRequestCode(prayer: Prayer, dayOffset: Int): Int =
            1000 + dayOffset * 10 + prayer.ordinal

        private fun preRequestCode(prayer: Prayer, dayOffset: Int): Int =
            2000 + dayOffset * 10 + prayer.ordinal
    }
}
