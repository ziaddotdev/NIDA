package com.ziadev.nida.schedule

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.ziadev.nida.MainActivity
import com.ziadev.nida.NidaApp
import com.ziadev.nida.R
import com.ziadev.nida.audio.AdhanService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fired by AlarmManager at exact adhan instant. Starts mediaPlayback foreground service.
 */
class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val prayerTime = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_TIME) ?: ""
        runCatching {
            AdhanService.startPlay(context, prayerName, prayerTime)
        }.onFailure {
            // Post high-visibility notification with open action if FGS launch fails on restrictive OEM
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val openPi = PendingIntent.getActivity(
                context,
                4011,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val stopIntent = Intent(context, AdhanService::class.java).apply {
                action = AdhanService.ACTION_STOP
            }
            val stopPi = PendingIntent.getService(
                context,
                4012,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, NotificationChannels.ADHAN)
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle(context.getString(R.string.notif_adhan_title, prayerName))
                .setContentText(context.getString(R.string.notif_audio_fallback, prayerTime))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(openPi)
                .addAction(
                    R.drawable.ic_stop_adhan,
                    context.getString(R.string.notif_adhan_stop),
                    stopPi
                )
                .setAutoCancel(true)
                .build()
            nm.notify(4010, notif)
        }
    }
}

/**
 * Fired by AlarmManager at (adhanInstant - leadMinutes). Posts heads-up pre-adhan notification.
 */
class PreAdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val leadMin = intent.getIntExtra(AlarmScheduler.EXTRA_LEAD_MINUTES, 15)
        val prayerTime = intent.getStringExtra(AlarmScheduler.EXTRA_PRAYER_TIME) ?: ""

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            3001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notif = NotificationCompat.Builder(context, NotificationChannels.PRE_ADHAN)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(context.getString(R.string.notif_pre_adhan_title, prayerName))
            .setContentText(context.getString(R.string.notif_pre_adhan_body, leadMin, prayerTime))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        nm.notify(3000 + prayerName.hashCode(), notif)
    }
}

/**
 * Reschedule-only receiver for boot, app update, time/timezone/date change, and exact alarm permission changes.
 * Never starts a foreground service on boot (Android 15 requirement, §5.3).
 */
class BootAndTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as NidaApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.alarmScheduler.recomputeAndSchedule()
                RescheduleWorker.scheduleDaily(app)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
