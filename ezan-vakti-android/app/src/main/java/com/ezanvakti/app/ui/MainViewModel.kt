package com.ezanvakti.app.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ezanvakti.app.R
import com.ezanvakti.app.alarm.AlarmScheduler
import com.ezanvakti.app.data.local.IslamicContent
import com.ezanvakti.app.data.local.PreferencesRepository
import com.ezanvakti.app.data.local.TurkeyCityLoader
import com.ezanvakti.app.data.model.DailyPrayerTimes
import com.ezanvakti.app.data.model.PrayerType
import com.ezanvakti.app.data.model.Province
import com.ezanvakti.app.data.model.UserPreferences
import com.ezanvakti.app.data.remote.AlAdhanApi
import com.ezanvakti.app.data.repository.PrayerTimesRepository
import com.ezanvakti.app.service.AdhanPlaybackService
import com.ezanvakti.app.util.QiblaCompassHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class MainUiState(
    val clockText: String = "00:00:00",
    val gregorianDateText: String = "",
    val hijriDateText: String = "",
    val preferences: UserPreferences = UserPreferences(),
    val prayerTimes: DailyPrayerTimes? = null,
    val activePrayer: PrayerType? = null,
    val nextPrayer: PrayerType = PrayerType.SABAH,
    val nextPrayerTimeText: String = "--:--",
    val countdownText: String = "--:--:--",
    val isLoading: Boolean = true,
    val statusNotice: String? = null,
    val isOfflineFallback: Boolean = false,
    val provinces: List<Province> = emptyList(),
    val qiblaBearing: Float = 151.0f,
    val isPreviewPlaying: Boolean = false,
    val canScheduleExactAlarms: Boolean = true,
    val isBatteryOptimized: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val prefsRepo = PreferencesRepository(context)
    private val repository = PrayerTimesRepository(AlAdhanApi.create(), prefsRepo)
    private val alarmScheduler = AlarmScheduler(context)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val isServiceAdhanPlaying: StateFlow<Boolean> = AdhanPlaybackService.isPlaying
    val playingAdhanLabel: StateFlow<String> = AdhanPlaybackService.playingLabel

    private var previewPlayer: MediaPlayer? = null

    init {
        val provinces = TurkeyCityLoader.loadAll(context)
        _uiState.update { it.copy(provinces = provinces) }

        observePreferences()
        observeCachedTimes()
        startClockTicker()
        refreshSystemStatus()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collectLatest { prefs ->
                val bearing = QiblaCompassHelper.calculateQiblaBearing(prefs.latitude, prefs.longitude)
                _uiState.update {
                    it.copy(
                        preferences = prefs,
                        qiblaBearing = bearing
                    )
                }
                _uiState.value.prayerTimes?.let { times ->
                    alarmScheduler.scheduleAll(times, prefs)
                }
                fetchTimesIfNeeded(prefs.province, prefs.district, force = false)
            }
        }
    }

    private fun observeCachedTimes() {
        viewModelScope.launch {
            prefsRepo.cachedPrayerTimesFlow.collectLatest { cached ->
                if (cached != null) {
                    _uiState.update {
                        it.copy(
                            prayerTimes = cached,
                            gregorianDateText = cached.gregorianReadable,
                            hijriDateText = cached.hijriReadable,
                            isLoading = false
                        )
                    }
                    recalculateCountdown(LocalDateTime.now())
                }
            }
        }
    }

    private fun startClockTicker() {
        val timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss")
        val trLocale = Locale("tr", "TR")
        viewModelScope.launch {
            while (true) {
                val now = LocalDateTime.now()
                val fallbackDate = formatTurkishFallbackDate(now.toLocalDate(), trLocale)
                _uiState.update { state ->
                    state.copy(
                        clockText = now.format(timeFmt),
                        gregorianDateText = state.prayerTimes?.gregorianReadable?.takeIf { it.isNotBlank() }
                            ?: fallbackDate
                    )
                }
                recalculateCountdown(now)
                delay(1000L)
            }
        }
    }

    private fun formatTurkishFallbackDate(date: LocalDate, locale: Locale): String {
        val month = IslamicContent.gregorianMonthNamesTr[date.monthValue] ?: ""
        val dayOfWeek = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
            .replaceFirstChar { it.titlecase(locale) }
        return "${date.dayOfMonth} $month ${date.year} · $dayOfWeek"
    }

    private fun recalculateCountdown(now: LocalDateTime) {
        val times = _uiState.value.prayerTimes ?: return
        val today = now.toLocalDate()
        val ordered = PrayerType.entries

        val parsedToday = ordered.mapNotNull { type ->
            val lt = parseHHmm(times.timeFor(type)) ?: return@mapNotNull null
            type to LocalDateTime.of(today, lt)
        }
        if (parsedToday.isEmpty()) return

        var active: PrayerType? = null
        var nextPair: Pair<PrayerType, LocalDateTime>? = null

        for (i in parsedToday.indices) {
            val (type, dt) = parsedToday[i]
            if (!dt.isAfter(now)) {
                active = type
            } else {
                nextPair = type to dt
                break
            }
        }

        if (nextPair == null) {
            // After Yatsı: active is Yatsı, next is tomorrow's Sabah
            active = PrayerType.YATSI
            val sabahPair = parsedToday.first()
            nextPair = sabahPair.first to sabahPair.second.plusDays(1)
        }

        val remaining = Duration.between(now, nextPair.second).coerceAtLeast(Duration.ZERO)
        val hours = remaining.toHours()
        val minutes = (remaining.toMinutes() % 60)
        val seconds = (remaining.seconds % 60)
        val countdownStr = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

        _uiState.update {
            it.copy(
                activePrayer = active,
                nextPrayer = nextPair.first,
                nextPrayerTimeText = times.timeFor(nextPair.first),
                countdownText = countdownStr
            )
        }
    }

    fun fetchTimesIfNeeded(province: String, district: String, force: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.prayerTimes == null, statusNotice = null) }
            when (val res = repository.getPrayerTimes(province, district, forceRefresh = force)) {
                is PrayerTimesRepository.FetchResult.Success -> {
                    alarmScheduler.scheduleAll(res.times, _uiState.value.preferences)
                    _uiState.update {
                        it.copy(
                            prayerTimes = res.times,
                            gregorianDateText = res.times.gregorianReadable,
                            hijriDateText = res.times.hijriReadable,
                            isLoading = false,
                            isOfflineFallback = false,
                            statusNotice = if (force) "Vakitler Diyanet yöntemine göre güncellendi." else null
                        )
                    }
                    recalculateCountdown(LocalDateTime.now())
                }
                is PrayerTimesRepository.FetchResult.Failure -> {
                    res.cachedTimes?.let { cached ->
                        alarmScheduler.scheduleAll(cached, _uiState.value.preferences)
                    }
                    _uiState.update {
                        it.copy(
                            prayerTimes = res.cachedTimes ?: it.prayerTimes,
                            isLoading = false,
                            isOfflineFallback = true,
                            statusNotice = res.message
                        )
                    }
                }
            }
        }
    }

    fun selectLocation(province: Province, district: String) {
        viewModelScope.launch {
            prefsRepo.setLocation(province.name, district, province.lat, province.lng)
            fetchTimesIfNeeded(province.name, district, force = true)
        }
    }

    fun togglePrayerAlarm(type: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerEnabled(type, enabled)
        }
    }

    fun selectSound(soundId: String, customUri: String? = null) {
        viewModelScope.launch {
            prefsRepo.setSoundSelection(soundId, customUri)
        }
    }

    fun updateVolume(volume: Float) {
        viewModelScope.launch {
            prefsRepo.setVolume(volume)
            previewPlayer?.setVolume(volume, volume)
        }
    }

    fun incrementTasbih() {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            val next = if (prefs.tasbihTarget > 0 && prefs.tasbihCount >= prefs.tasbihTarget) {
                1
            } else {
                prefs.tasbihCount + 1
            }
            prefsRepo.saveTasbihState(next, prefs.tasbihTarget, prefs.tasbihZikirIndex)
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            prefsRepo.saveTasbihState(0, prefs.tasbihTarget, prefs.tasbihZikirIndex)
        }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            prefsRepo.saveTasbihState(0, target, prefs.tasbihZikirIndex)
        }
    }

    fun setTasbihZikir(index: Int) {
        viewModelScope.launch {
            val prefs = _uiState.value.preferences
            prefsRepo.saveTasbihState(0, prefs.tasbihTarget, index)
        }
    }

    fun togglePreviewSound() {
        if (_uiState.value.isPreviewPlaying) {
            stopPreviewSound()
            return
        }
        val prefs = _uiState.value.preferences
        val rawResId = when (prefs.selectedSoundId) {
            "sabah" -> R.raw.ezan_sabah
            "mekke" -> R.raw.ezan_mekke
            else -> R.raw.ezan_klasik
        }
        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setVolume(prefs.volume, prefs.volume)
            setOnCompletionListener {
                stopPreviewSound()
            }
            setOnErrorListener { _, _, _ ->
                stopPreviewSound()
                true
            }
        }
        try {
            if (prefs.selectedSoundId == "custom" && prefs.customSoundUri.isNotBlank()) {
                player.setDataSource(context, Uri.parse(prefs.customSoundUri))
            } else {
                val afd = context.resources.openRawResourceFd(rawResId)
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            }
            player.prepare()
            player.start()
            previewPlayer = player
            _uiState.update { it.copy(isPreviewPlaying = true) }
        } catch (_: Exception) {
            player.release()
            _uiState.update {
                it.copy(
                    isPreviewPlaying = false,
                    statusNotice = "Seçilen ses dosyası çalınamadı."
                )
            }
        }
    }

    fun stopPreviewSound() {
        try {
            previewPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            previewPlayer = null
            _uiState.update { it.copy(isPreviewPlaying = false) }
        }
    }

    fun stopActiveServiceAdhan() {
        val stopIntent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_STOP_ADHAN
        }
        context.startService(stopIntent)
    }

    fun refreshSystemStatus() {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val ignoringBattery = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } else {
            true
        }
        _uiState.update {
            it.copy(
                canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
                isBatteryOptimized = !ignoringBattery
            )
        }
    }

    private fun parseHHmm(raw: String): LocalTime? {
        return try {
            val parts = raw.trim().take(5).split(":")
            LocalTime.of(parts[0].toInt(), parts[1].toInt())
        } catch (_: Exception) {
            null
        }
    }

    override fun onCleared() {
        stopPreviewSound()
        super.onCleared()
    }
}
