package com.ezanvakti.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ezanvakti.app.alarm.AlarmScheduler
import com.ezanvakti.app.data.local.PreferencesRepository
import com.ezanvakti.app.data.remote.AlAdhanApi
import com.ezanvakti.app.data.repository.PrayerTimesRepository

class DailySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefsRepo = PreferencesRepository(applicationContext)
        val prefs = prefsRepo.getPreferences()
        val repository = PrayerTimesRepository(AlAdhanApi.create(), prefsRepo)

        return when (val result = repository.getPrayerTimes(prefs.province, prefs.district, forceRefresh = true)) {
            is PrayerTimesRepository.FetchResult.Success -> {
                AlarmScheduler(applicationContext).scheduleAll(result.times, prefs)
                Result.success()
            }
            is PrayerTimesRepository.FetchResult.Failure -> {
                result.cachedTimes?.let { cached ->
                    AlarmScheduler(applicationContext).scheduleAll(cached, prefs)
                }
                Result.retry()
            }
        }
    }
}
