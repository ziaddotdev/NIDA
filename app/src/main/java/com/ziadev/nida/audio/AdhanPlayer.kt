package com.ziadev.nida.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import com.ziadev.nida.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Preview playback helper for the Adhan screen («جرّب الأذان»).
 * Always uses local cached file or bundled 4-second fallback tone.
 */
class AdhanPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var focusRequest: AudioFocusRequest? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playingLabel = MutableStateFlow<String?>(null)
    val playingLabel: StateFlow<String?> = _playingLabel.asStateFlow()

    fun playPreview(cachedFile: File?, label: String) {
        stop()
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                    stop()
                }
            }
            .build()
        focusRequest = focus
        audioManager.requestAudioFocus(focus)

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                if (cachedFile != null && cachedFile.exists() && cachedFile.length() > 0L) {
                    setDataSource(cachedFile.absolutePath)
                } else {
                    val rawUri = Uri.parse("android.resource://${context.packageName}/${R.raw.takbir_fallback}")
                    setDataSource(context, rawUri)
                }
                setOnCompletionListener { stop() }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            _isPlaying.value = true
            _playingLabel.value = label
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        focusRequest?.let { runCatching { audioManager.abandonAudioFocusRequest(it) } }
        focusRequest = null
        _isPlaying.value = false
        _playingLabel.value = null
    }
}
