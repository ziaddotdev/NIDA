package com.ziadev.nida.di

import android.content.Context
import com.ziadev.nida.audio.AdhanPlayer
import com.ziadev.nida.data.NidaDatabase
import com.ziadev.nida.data.ScheduleRepository
import com.ziadev.nida.data.SettingsStore
import com.ziadev.nida.download.AdhanCache
import com.ziadev.nida.download.AdhanDownloader
import com.ziadev.nida.location.LocationProvider
import com.ziadev.nida.schedule.AlarmScheduler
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
