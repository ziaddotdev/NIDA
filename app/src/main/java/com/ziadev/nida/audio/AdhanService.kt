package com.ziadev.nida.audio

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.ziadev.nida.MainActivity
import com.ziadev.nida.NidaApp
import com.ziadev.nida.R
import com.ziadev.nida.download.AdhanSources
import com.ziadev.nida.schedule.NotificationChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Foreground service (type=mediaPlayback) that plays the adhan audio with wake lock,
 * audio focus, USAGE_ALARM routing, hard duration cap (+5s), and Stop action (§5.5).
 */
class AdhanService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var focusRequest: AudioFocusRequest? = null
    private var stopRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
        val prayerTime = intent?.getStringExtra(EXTRA_PRAYER_TIME) ?: ""

        val notification = buildPlayingNotification(prayerName, prayerTime)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        _activePrayerName.value = prayerName

        scope.launch {
            startAdhanPlayback(prayerName, prayerTime)
        }

        return START_NOT_STICKY
    }

    private suspend fun startAdhanPlayback(prayerName: String, prayerTime: String) {
        stopMediaOnly()
        val container = (applicationContext as NidaApp).container
        val settings = container.settingsStore.current()
        val preferredUrl = when (settings.selectedSourceId) {
            AdhanSources.CUSTOM_URL_ID -> settings.customSourceUrl.takeIf { it.isNotBlank() }
            AdhanSources.LOCAL_FILE_ID -> null
            else -> AdhanSources.findById(settings.selectedSourceId)?.url
        }
        val cachedFile = container.adhanCache.resolvePlayableFile(preferredUrl)

        val usage = if (settings.playWhenSilent) {
            AudioAttributes.USAGE_ALARM
        } else {
            AudioAttributes.USAGE_NOTIFICATION
        }
        val attrs = AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS) {
                    stopPlaybackAndSelf()
                }
            }
            .build()
        focusRequest = focus
        audioManager.requestAudioFocus(focus)

        val started = tryStartMediaPlayer(attrs, cachedFile?.absolutePath, isRawFallback = false)
        if (!started) {
            val fallbackStarted = tryStartMediaPlayer(attrs, null, isRawFallback = true)
            if (!fallbackStarted) {
                postQuietFallbackNotification(prayerName, prayerTime)
                stopPlaybackAndSelf()
            }
        }
    }

    private fun tryStartMediaPlayer(
        attrs: AudioAttributes,
        filePath: String?,
        isRawFallback: Boolean
    ): Boolean {
        return try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setWakeMode(this@AdhanService, PowerManager.PARTIAL_WAKE_LOCK)
                if (!isRawFallback && filePath != null) {
                    setDataSource(filePath)
                } else {
                    val rawUri = Uri.parse("android.resource://$packageName/${R.raw.takbir_fallback}")
                    setDataSource(this@AdhanService, rawUri)
                }
                setOnCompletionListener { stopPlaybackAndSelf() }
                setOnErrorListener { _, _, _ ->
                    stopPlaybackAndSelf()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp

            // Spec §5.5: cap playback at file length + 5 seconds so it can never hang
            val capMs = (mp.duration.takeIf { it > 0 } ?: 180_000).toLong() + 5_000L
            val runnable = Runnable { stopPlaybackAndSelf() }
            stopRunnable = runnable
            handler.postDelayed(runnable, capMs)
            true
        } catch (_: Exception) {
            stopMediaOnly()
            false
        }
    }

    private fun buildPlayingNotification(prayerName: String, prayerTime: String): Notification {
        // Direct activity PendingIntent (no notification trampoline per Android 12+)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanService::class.java).apply { action = ACTION_STOP }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = if (prayerTime.isNotBlank()) {
            getString(R.string.notif_adhan_body, prayerTime)
        } else {
            getString(R.string.notif_adhan_stop)
        }
        val stopAction = NotificationCompat.Action.Builder(
            R.drawable.ic_stop_adhan,
            getString(R.string.notif_adhan_stop),
            stopPi
        ).build()

        val builder = NotificationCompat.Builder(this, NotificationChannels.ADHAN)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(getString(R.string.notif_adhan_title, prayerName))
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true) // Audio comes from MediaPlayer, not channel
            .setContentIntent(contentPi)
            .setDeleteIntent(stopPi)
            .addAction(stopAction)

        // Optional full-screen intent only if system allows it (§5.6)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val canFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            nm.canUseFullScreenIntent()
        } else true
        if (canFullScreen) {
            builder.setFullScreenIntent(contentPi, true)
        }

        return builder.build()
    }

    private fun postQuietFallbackNotification(prayerName: String, prayerTime: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notif = NotificationCompat.Builder(this, NotificationChannels.QUIET)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(getString(R.string.notif_adhan_title, prayerName))
            .setContentText(getString(R.string.notif_audio_fallback, prayerTime))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()
        nm.notify(FALLBACK_NOTIFICATION_ID, notif)
    }

    private fun stopMediaOnly() {
        stopRunnable?.let { handler.removeCallbacks(it) }
        stopRunnable = null
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        focusRequest?.let {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            runCatching { am.abandonAudioFocusRequest(it) }
        }
        focusRequest = null
    }

    private fun stopPlaybackAndSelf() {
        stopMediaOnly()
        _activePrayerName.value = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopMediaOnly()
        _activePrayerName.value = null
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.ziadev.nida.ACTION_PLAY_ADHAN"
        const val ACTION_STOP = "com.ziadev.nida.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        private const val NOTIFICATION_ID = 4001
        private const val FALLBACK_NOTIFICATION_ID = 4002

        private val _activePrayerName = MutableStateFlow<String?>(null)
        val activePrayerName: StateFlow<String?> = _activePrayerName.asStateFlow()

        fun startPlay(context: Context, prayerName: String, prayerTime: String) {
            val intent = Intent(context, AdhanService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_PRAYER_TIME, prayerTime)
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AdhanService::class.java).apply { action = ACTION_STOP }
            context.startService(intent)
        }
    }
}
