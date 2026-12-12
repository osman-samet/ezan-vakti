package com.ezanvakti.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.ezanvakti.app.data.local.PreferencesRepository
import com.ezanvakti.app.data.model.PrayerType
import com.ezanvakti.app.service.AdhanPlaybackService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_TIME_TEXT = "extra_time_text"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: return
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: ""
        val timeText = intent.getStringExtra(EXTRA_TIME_TEXT) ?: ""
        val prayer = PrayerType.fromKey(prayerKey) ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefsRepo = PreferencesRepository(context)
                val prefs = prefsRepo.getPreferences()

                if (prefs.isPrayerEnabled(prayer)) {
                    val uniquePlayKey = "${dateKey}_${prayer.key}"
                    val isNewPlay = prefsRepo.markAdhanPlayedIfNew(uniquePlayKey)
                    if (isNewPlay) {
                        val serviceIntent = Intent(context, AdhanPlaybackService::class.java).apply {
                            action = AdhanPlaybackService.ACTION_START_ADHAN
                            putExtra(AdhanPlaybackService.EXTRA_PRAYER_TITLE, prayer.titleTr)
                            putExtra(AdhanPlaybackService.EXTRA_TIME_TEXT, timeText)
                            putExtra(AdhanPlaybackService.EXTRA_CITY_LABEL, "${prefs.district}, ${prefs.province}")
                        }
                        ContextCompat.startForegroundService(context, serviceIntent)
                    }
                }

                // Re-schedule alarms for tomorrow / remaining prayers
                val cachedTimes = prefsRepo.getCachedPrayerTimes()
                if (cachedTimes != null) {
                    AlarmScheduler(context).scheduleAll(cachedTimes, prefs)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
