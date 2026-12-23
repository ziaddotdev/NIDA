package com.ziadev.nida.schedule

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.ziadev.nida.R

/**
 * Immutable notification channels created in Application.onCreate (§5.4).
 */
object NotificationChannels {
    const val PRE_ADHAN = "pre_adhan_v1"
    const val ADHAN = "adhan_v1"
    const val QUIET = "quiet_v1"

    fun createAll(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val preSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val preChannel = NotificationChannel(
            PRE_ADHAN,
            context.getString(R.string.notif_channel_pre_adhan),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(
                preSoundUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
        }

        // Silent channel: adhan audio comes from AdhanService, not the channel (§5.4)
        val adhanChannel = NotificationChannel(
            ADHAN,
            context.getString(R.string.notif_channel_adhan),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }

        val quietChannel = NotificationChannel(
            QUIET,
            context.getString(R.string.notif_channel_quiet),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }

        nm.createNotificationChannels(listOf(preChannel, adhanChannel, quietChannel))
    }
}
