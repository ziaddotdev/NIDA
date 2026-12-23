package com.ziadev.nida

import android.app.Application
import com.ziadev.nida.di.AppContainer
import com.ziadev.nida.download.AdhanDownloadWorker
import com.ziadev.nida.schedule.NotificationChannels
import com.ziadev.nida.schedule.RescheduleWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NidaApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationChannels.createAll(this)
        RescheduleWorker.scheduleDaily(this)
        AdhanDownloadWorker.scheduleDailyRefresh(this)

        appScope.launch {
            container.scheduleRepository.ensureCitiesSeeded()
        }
    }
}
