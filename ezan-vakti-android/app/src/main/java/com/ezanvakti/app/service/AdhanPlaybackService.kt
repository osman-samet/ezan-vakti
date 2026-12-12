package com.ezanvakti.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.ezanvakti.app.EzanVaktiApplication
import com.ezanvakti.app.MainActivity
import com.ezanvakti.app.R
import com.ezanvakti.app.alarm.StopAdhanReceiver
import com.ezanvakti.app.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdhanPlaybackService : Service() {

    companion object {
        const val ACTION_START_ADHAN = "com.ezanvakti.app.ACTION_START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.ezanvakti.app.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_TITLE = "extra_prayer_title"
        const val EXTRA_TIME_TEXT = "extra_time_text"
        const val EXTRA_CITY_LABEL = "extra_city_label"
        private const val NOTIFICATION_ID = 9001

        private val _isPlaying = MutableStateFlow(false)
        val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

        private val _playingLabel = MutableStateFlow("")
        val playingLabel: StateFlow<String> = _playingLabel.asStateFlow()
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopAdhanAndSelf()
            return START_NOT_STICKY
        }

        val prayerTitle = intent?.getStringExtra(EXTRA_PRAYER_TITLE) ?: "Namaz"
        val timeText = intent?.getStringExtra(EXTRA_TIME_TEXT) ?: ""
        val cityLabel = intent?.getStringExtra(EXTRA_CITY_LABEL) ?: "Türkiye"

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(prayerTitle, timeText, cityLabel),
            fgsType
        )
        acquireWakeLock()

        serviceScope.launch {
            val prefs = PreferencesRepository(applicationContext).getPreferences()
            startAudioPlayback(
                soundId = prefs.selectedSoundId,
                customUri = prefs.customSoundUri,
                volume = prefs.volume,
                label = "$prayerTitle Vakti ($timeText)"
            )
        }

        return START_NOT_STICKY
    }

    private fun startAudioPlayback(
        soundId: String,
        customUri: String,
        volume: Float,
        label: String
    ) {
        releasePlayer()

        val rawResId = when (soundId) {
            "sabah" -> R.raw.ezan_sabah
            "mekke" -> R.raw.ezan_mekke
            else -> R.raw.ezan_klasik
        }

        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = MediaPlayer().apply {
            setAudioAttributes(alarmAttrs)
            setVolume(volume, volume)
            setOnCompletionListener {
                stopAdhanAndSelf()
            }
            setOnErrorListener { _, _, _ ->
                stopAdhanAndSelf()
                true
            }
        }

        try {
            if (soundId == "custom" && customUri.isNotBlank()) {
                player.setDataSource(applicationContext, Uri.parse(customUri))
            } else {
                val afd = resources.openRawResourceFd(rawResId)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            }
            player.prepare()
            player.start()
            mediaPlayer = player
            _isPlaying.value = true
            _playingLabel.value = label
        } catch (_: Exception) {
            // Fallback to built-in classic MP3 if custom URI fails
            try {
                player.reset()
                player.setAudioAttributes(alarmAttrs)
                player.setVolume(volume, volume)
                val afd = resources.openRawResourceFd(R.raw.ezan_klasik)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                player.prepare()
                player.start()
                mediaPlayer = player
                _isPlaying.value = true
                _playingLabel.value = label
            } catch (_: Exception) {
                stopAdhanAndSelf()
            }
        }
    }

    private fun buildNotification(prayerTitle: String, timeText: String, cityLabel: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            this,
            1,
            Intent(this, StopAdhanReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeSuffix = if (timeText.isNotBlank()) " · $timeText" else ""

        return NotificationCompat.Builder(this, EzanVaktiApplication.CHANNEL_ADHAN_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$prayerTitle Ezanı Okunuyor$timeSuffix")
            .setContentText("$cityLabel — Ezanı durdurmak için dokunun")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(
                android.R.drawable.ic_media_pause,
                "Ezanı Durdur",
                stopIntent
            )
            .build()
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "EzanVakti:AdhanPlaybackWakeLock")
            .apply { acquire(5 * 60 * 1000L) }
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    private fun stopAdhanAndSelf() {
        releasePlayer()
        _isPlaying.value = false
        _playingLabel.value = ""
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        _isPlaying.value = false
        _playingLabel.value = ""
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        serviceScope.cancel()
        super.onDestroy()
    }
}
