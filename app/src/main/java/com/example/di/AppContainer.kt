package com.example.di

import android.content.Context
import com.example.audio.AdhanPlayer
import com.example.data.NidaDatabase
import com.example.data.ScheduleRepository
import com.example.data.SettingsStore
import com.example.download.AdhanCache
import com.example.download.AdhanDownloader
import com.example.location.LocationProvider
import com.example.schedule.AlarmScheduler
import java.time.Clock

/**
 * Small manual object graph — no Hilt needed at this size (§12).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    /** Single system clock instance for the entire app (NIDA-Fix-05 §1). */
    val clock: Clock = Clock.systemUTC()

    val database: NidaDatabase = NidaDatabase.getInstance(appContext)
    val scheduleRepository: ScheduleRepository = ScheduleRepository(
        database.scheduleDao(),
        database.cityDao()
    )
    val settingsStore: SettingsStore = SettingsStore(appContext)
    val locationProvider: LocationProvider = LocationProvider(appContext, clock)
    val adhanCache: AdhanCache = AdhanCache(appContext)
    val adhanDownloader: AdhanDownloader = AdhanDownloader(adhanCache)
    val adhanPlayer: AdhanPlayer = AdhanPlayer(appContext)
    val alarmScheduler: AlarmScheduler = AlarmScheduler(
        appContext,
        settingsStore,
        scheduleRepository
    )
}
