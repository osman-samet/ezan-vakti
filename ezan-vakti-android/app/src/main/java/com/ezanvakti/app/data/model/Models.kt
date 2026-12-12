package com.ezanvakti.app.data.model

import com.google.gson.annotations.SerializedName

data class Province(
    val plate: Int,
    val name: String,
    val lat: Double,
    val lng: Double,
    val districts: List<String>
)

enum class PrayerType(
    val key: String,
    val titleTr: String,
    val alAdhanField: String,
    val hasAdhanAlarm: Boolean
) {
    SABAH("sabah", "Sabah", "Fajr", true),
    GUNES("gunes", "Güneş", "Sunrise", false),
    OGLE("ogle", "Öğle", "Dhuhr", true),
    IKINDI("ikindi", "İkindi", "Asr", true),
    AKSAM("aksam", "Akşam", "Maghrib", true),
    YATSI("yatsi", "Yatsı", "Isha", true);

    companion object {
        fun alarmPrayers(): List<PrayerType> = entries.filter { it.hasAdhanAlarm }
        fun fromKey(key: String?): PrayerType? = entries.firstOrNull { it.key == key }
    }
}

data class DailyPrayerTimes(
    val dateKey: String,          // yyyy-MM-dd
    val gregorianReadable: String,
    val hijriReadable: String,
    val province: String,
    val district: String,
    val sabah: String,            // HH:mm
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun timeFor(type: PrayerType): String = when (type) {
        PrayerType.SABAH -> sabah
        PrayerType.GUNES -> gunes
        PrayerType.OGLE -> ogle
        PrayerType.IKINDI -> ikindi
        PrayerType.AKSAM -> aksam
        PrayerType.YATSI -> yatsi
    }
}

data class AdhanSoundOption(
    val id: String,
    val title: String,
    val subtitle: String
)

val BUILTIN_ADHAN_SOUNDS = listOf(
    AdhanSoundOption("klasik", "İstanbul Hicaz Makamı", "Klasik ve huzurlu okuyuş"),
    AdhanSoundOption("sabah", "Sabah Saba Makamı", "Seher vaktine uygun yumuşak ton"),
    AdhanSoundOption("mekke", "Mekke Rast Esintisi", "Derin ve berrak yankılı okuyuş"),
    AdhanSoundOption("custom", "Telefondan Özel MP3", "Kendi seçtiğiniz ses dosyası")
)

data class UserPreferences(
    val province: String = "İstanbul",
    val district: String = "Fatih",
    val latitude: Double = 41.0082,
    val longitude: Double = 28.9784,
    val sabahEnabled: Boolean = true,
    val ogleEnabled: Boolean = true,
    val ikindiEnabled: Boolean = true,
    val aksamEnabled: Boolean = true,
    val yatsiEnabled: Boolean = true,
    val selectedSoundId: String = "klasik",
    val customSoundUri: String = "",
    val volume: Float = 0.85f,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihZikirIndex: Int = 0
) {
    fun isPrayerEnabled(type: PrayerType): Boolean = when (type) {
        PrayerType.SABAH -> sabahEnabled
        PrayerType.GUNES -> false
        PrayerType.OGLE -> ogleEnabled
        PrayerType.IKINDI -> ikindiEnabled
        PrayerType.AKSAM -> aksamEnabled
        PrayerType.YATSI -> yatsiEnabled
    }
}

// AlAdhan API DTOs
data class AlAdhanResponse(
    val code: Int,
    val status: String,
    val data: AlAdhanData?
)

data class AlAdhanData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDate
)

data class AlAdhanTimings(
    @SerializedName("Fajr") val fajr: String,
    @SerializedName("Sunrise") val sunrise: String,
    @SerializedName("Dhuhr") val dhuhr: String,
    @SerializedName("Asr") val asr: String,
    @SerializedName("Maghrib") val maghrib: String,
    @SerializedName("Isha") val isha: String
)

data class AlAdhanDate(
    val gregorian: AlAdhanGregorian,
    val hijri: AlAdhanHijri
)

data class AlAdhanGregorian(
    val date: String,
    val day: String,
    val month: AlAdhanMonth,
    val year: String
)

data class AlAdhanHijri(
    val date: String,
    val day: String,
    val month: AlAdhanMonth,
    val year: String
)

data class AlAdhanMonth(
    val number: Int,
    val en: String,
    val ar: String? = null
)

data class DuaItem(
    val title: String,
    val occasion: String,
    val arabic: String,
    val pronunciation: String,
    val meaning: String
)

data class HijriHoliday(
    val name: String,
    val hijriDate: String,
    val gregorianDate: String,
    val description: String
)
