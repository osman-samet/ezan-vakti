package com.ezanvakti.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ezanvakti.app.data.model.DailyPrayerTimes
import com.ezanvakti.app.data.model.PrayerType
import com.ezanvakti.app.data.model.UserPreferences
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ezan_vakti_prefs")

class PreferencesRepository(private val context: Context) {

    private val gson = Gson()

    private object Keys {
        val PROVINCE = stringPreferencesKey("province")
        val DISTRICT = stringPreferencesKey("district")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val SABAH_ENABLED = booleanPreferencesKey("sabah_enabled")
        val OGLE_ENABLED = booleanPreferencesKey("ogle_enabled")
        val IKINDI_ENABLED = booleanPreferencesKey("ikindi_enabled")
        val AKSAM_ENABLED = booleanPreferencesKey("aksam_enabled")
        val YATSI_ENABLED = booleanPreferencesKey("yatsi_enabled")
        val SOUND_ID = stringPreferencesKey("sound_id")
        val CUSTOM_SOUND_URI = stringPreferencesKey("custom_sound_uri")
        val VOLUME = floatPreferencesKey("volume")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_ZIKIR_INDEX = intPreferencesKey("tasbih_zikir_index")
        val CACHED_TIMES_JSON = stringPreferencesKey("cached_times_json")
        val LAST_PLAYED_KEY = stringPreferencesKey("last_played_key")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            province = prefs[Keys.PROVINCE] ?: "İstanbul",
            district = prefs[Keys.DISTRICT] ?: "Fatih",
            latitude = prefs[Keys.LATITUDE] ?: 41.0082,
            longitude = prefs[Keys.LONGITUDE] ?: 28.9784,
            sabahEnabled = prefs[Keys.SABAH_ENABLED] ?: true,
            ogleEnabled = prefs[Keys.OGLE_ENABLED] ?: true,
            ikindiEnabled = prefs[Keys.IKINDI_ENABLED] ?: true,
            aksamEnabled = prefs[Keys.AKSAM_ENABLED] ?: true,
            yatsiEnabled = prefs[Keys.YATSI_ENABLED] ?: true,
            selectedSoundId = prefs[Keys.SOUND_ID] ?: "klasik",
            customSoundUri = prefs[Keys.CUSTOM_SOUND_URI] ?: "",
            volume = prefs[Keys.VOLUME] ?: 0.85f,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihZikirIndex = prefs[Keys.TASBIH_ZIKIR_INDEX] ?: 0
        )
    }

    suspend fun getPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setLocation(province: String, district: String, lat: Double, lng: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROVINCE] = province
            prefs[Keys.DISTRICT] = district
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lng
        }
    }

    suspend fun setPrayerEnabled(type: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (type) {
                PrayerType.SABAH -> prefs[Keys.SABAH_ENABLED] = enabled
                PrayerType.OGLE -> prefs[Keys.OGLE_ENABLED] = enabled
                PrayerType.IKINDI -> prefs[Keys.IKINDI_ENABLED] = enabled
                PrayerType.AKSAM -> prefs[Keys.AKSAM_ENABLED] = enabled
                PrayerType.YATSI -> prefs[Keys.YATSI_ENABLED] = enabled
                PrayerType.GUNES -> Unit
            }
        }
    }

    suspend fun setSoundSelection(soundId: String, customUri: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOUND_ID] = soundId
            if (customUri != null) {
                prefs[Keys.CUSTOM_SOUND_URI] = customUri
            }
        }
    }

    suspend fun setVolume(volume: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOLUME] = volume.coerceIn(0.05f, 1.0f)
        }
    }

    suspend fun saveTasbihState(count: Int, target: Int, zikirIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBIH_COUNT] = count
            prefs[Keys.TASBIH_TARGET] = target
            prefs[Keys.TASBIH_ZIKIR_INDEX] = zikirIndex
        }
    }

    suspend fun saveCachedPrayerTimes(times: DailyPrayerTimes) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHED_TIMES_JSON] = gson.toJson(times)
        }
    }

    suspend fun getCachedPrayerTimes(): DailyPrayerTimes? {
        val raw = context.dataStore.data.first()[Keys.CACHED_TIMES_JSON] ?: return null
        return try {
            gson.fromJson(raw, DailyPrayerTimes::class.java)
        } catch (_: Exception) {
            null
        }
    }

    val cachedPrayerTimesFlow: Flow<DailyPrayerTimes?> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CACHED_TIMES_JSON] ?: return@map null
        try {
            gson.fromJson(raw, DailyPrayerTimes::class.java)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Prevents the exact same prayer on the same date from playing twice even if
     * device time adjusts or system restarts within the same minute.
     */
    suspend fun markAdhanPlayedIfNew(playKey: String): Boolean {
        var shouldPlay = false
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_PLAYED_KEY]
            if (last != playKey) {
                prefs[Keys.LAST_PLAYED_KEY] = playKey
                shouldPlay = true
            }
        }
        return shouldPlay
    }
}
