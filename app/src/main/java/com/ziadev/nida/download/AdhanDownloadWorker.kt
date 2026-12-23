package com.ziadev.nida.download

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ziadev.nida.NidaApp
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Background adhan download job with NetworkType.CONNECTED, 3 retries with backoff,
 * and silent failure handling (§6.3).
 */
class AdhanDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as NidaApp).container
        val explicitUrl = inputData.getString(KEY_URL)
        val settings = container.settingsStore.current()
        val targetUrl = explicitUrl ?: when (settings.selectedSourceId) {
            AdhanSources.CUSTOM_URL_ID -> settings.customSourceUrl.takeIf { it.isNotBlank() }
            AdhanSources.LOCAL_FILE_ID -> return Result.success()
            else -> AdhanSources.findById(settings.selectedSourceId)?.url
        } ?: return Result.success()

        return when (container.adhanDownloader.downloadAndVerify(targetUrl)) {
            is DownloadOutcome.Verified -> Result.success()
            is DownloadOutcome.Failed -> {
                if (runAttemptCount < 3) Result.retry() else Result.success()
            }
        }
    }

    companion object {
        const val KEY_URL = "url"
        private const val PERIODIC_NAME = "nida_daily_adhan_refresh"

        fun enqueueNow(context: Context, url: String) {
            val workName = "nida_dl_${AdhanCache.sha1Hex(url).take(12)}"
            val request = OneTimeWorkRequestBuilder<AdhanDownloadWorker>()
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setInputData(workDataOf(KEY_URL to url))
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10L, TimeUnit.SECONDS)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniqueWork(
                    workName,
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
        }

        fun scheduleDailyRefresh(context: Context) {
            val now = LocalDateTime.now()
            var nextRun = now.toLocalDate().atTime(LocalTime.of(3, 0))
            if (!nextRun.isAfter(now)) nextRun = nextRun.plusDays(1)
            val delayMin = Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)

            val request = PeriodicWorkRequestBuilder<AdhanDownloadWorker>(24L, TimeUnit.HOURS)
                .setInitialDelay(delayMin, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 60L, TimeUnit.SECONDS)
                .build()
            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    PERIODIC_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }
        }
    }
}
