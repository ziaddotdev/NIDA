package com.ziadev.nida.schedule

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ziadev.nida.NidaApp
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Daily 00:05 local WorkManager job that tops up the 7-day alarm schedule (§5.2).
 */
class RescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as NidaApp).container
        container.alarmScheduler.recomputeAndSchedule()
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "nida_daily_reschedule"

        fun scheduleDaily(context: Context) {
            val now = LocalDateTime.now()
            var nextRun = now.toLocalDate().atTime(LocalTime.of(0, 5))
            if (!nextRun.isAfter(now)) nextRun = nextRun.plusDays(1)
            val delayMin = Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)

            val req = PeriodicWorkRequestBuilder<RescheduleWorker>(24L, TimeUnit.HOURS)
                .setInitialDelay(delayMin, TimeUnit.MINUTES)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    UNIQUE_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    req
                )
            }
        }
    }
}
