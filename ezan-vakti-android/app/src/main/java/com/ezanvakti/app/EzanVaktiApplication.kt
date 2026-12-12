package com.ezanvakti.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ezanvakti.app.worker.DailySyncWorker
import java.util.concurrent.TimeUnit

class EzanVaktiApplication : Application() {

    companion object {
        const val CHANNEL_ADHAN_ALARM = "adhan_alarm_channel"
        const val CHANNEL_PRAYER_INFO = "prayer_info_channel"
        const val WORK_DAILY_SYNC = "ezan_vakti_daily_sync"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        scheduleDailySync()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            // Notification sound is null because AdhanPlaybackService plays the selected
            // offline MP3 through MediaPlayer on USAGE_ALARM audio stream with volume control.
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN_ALARM,
                "Ezan Vakti Alarmları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Beş vakit namaz için otomatik ezan ve durdurma bildirimi"
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            val infoChannel = NotificationChannel(
                CHANNEL_PRAYER_INFO,
                "Vakit Güncelleme Bildirimleri",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Günlük namaz vakitleri senkronizasyon durumu"
            }

            manager.createNotificationChannel(adhanChannel)
            manager.createNotificationChannel(infoChannel)
        }
    }

    private fun scheduleDailySync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<DailySyncWorker>(12, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WORK_DAILY_SYNC,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
