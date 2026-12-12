package com.ezanvakti.app.data.repository

import com.ezanvakti.app.data.local.IslamicContent
import com.ezanvakti.app.data.local.PreferencesRepository
import com.ezanvakti.app.data.model.DailyPrayerTimes
import com.ezanvakti.app.data.remote.AlAdhanApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PrayerTimesRepository(
    private val api: AlAdhanApi,
    private val prefsRepo: PreferencesRepository
) {
    sealed class FetchResult {
        data class Success(val times: DailyPrayerTimes, val fromCache: Boolean) : FetchResult()
        data class Failure(val cachedTimes: DailyPrayerTimes?, val message: String) : FetchResult()
    }

    suspend fun getPrayerTimes(
        province: String,
        district: String,
        forceRefresh: Boolean = false
    ): FetchResult = withContext(Dispatchers.IO) {
        val todayKey = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val cached = prefsRepo.getCachedPrayerTimes()

        if (!forceRefresh && cached != null &&
            cached.dateKey == todayKey &&
            cached.province == province &&
            cached.district == district
        ) {
            return@withContext FetchResult.Success(cached, fromCache = true)
        }

        // Try district + province first, then fallback to province only if AlAdhan cannot geocode a small district.
        val queries = buildList {
            if (district != "Merkez") {
                add("$district, $province")
            }
            add(province)
            add(normalizeTurkish(province))
        }.distinct()

        for (cityQuery in queries) {
            try {
                val response = api.getTimingsByCity(city = cityQuery, country = "Turkey", method = 13)
                val data = response.data
                if (response.code == 200 && data != null) {
                    val gMonthTr = IslamicContent.gregorianMonthNamesTr[data.date.gregorian.month.number]
                        ?: data.date.gregorian.month.en
                    val hMonthTr = IslamicContent.hijriMonthNamesTr[data.date.hijri.month.number]
                        ?: data.date.hijri.month.en

                    val parsed = DailyPrayerTimes(
                        dateKey = todayKey,
                        gregorianReadable = "${data.date.gregorian.day} $gMonthTr ${data.date.gregorian.year}",
                        hijriReadable = "${data.date.hijri.day} $hMonthTr ${data.date.hijri.year}",
                        province = province,
                        district = district,
                        sabah = sanitizeTime(data.timings.fajr),
                        gunes = sanitizeTime(data.timings.sunrise),
                        ogle = sanitizeTime(data.timings.dhuhr),
                        ikindi = sanitizeTime(data.timings.asr),
                        aksam = sanitizeTime(data.timings.maghrib),
                        yatsi = sanitizeTime(data.timings.isha)
                    )
                    prefsRepo.saveCachedPrayerTimes(parsed)
                    return@withContext FetchResult.Success(parsed, fromCache = false)
                }
            } catch (_: Exception) {
                // Continue to fallback query or cached response without crashing
            }
        }

        return@withContext if (cached != null) {
            FetchResult.Failure(
                cachedTimes = cached,
                message = "İnternet bağlantısı yok. Kayıtlı vakitler gösteriliyor."
            )
        } else {
            FetchResult.Failure(
                cachedTimes = null,
                message = "Vakitler alınamadı. İnternet bağlantınızı kontrol edip Yenile'ye basın."
            )
        }
    }

    private fun sanitizeTime(raw: String): String {
        // AlAdhan sometimes appends " (+03)" or " (EET)"; keep strict HH:mm
        return raw.trim().take(5)
    }

    private fun normalizeTurkish(input: String): String {
        return input
            .replace("İ", "I")
            .replace("ı", "i")
            .replace("Ş", "S")
            .replace("ş", "s")
            .replace("Ğ", "G")
            .replace("ğ", "g")
            .replace("Ü", "U")
            .replace("ü", "u")
            .replace("Ö", "O")
            .replace("ö", "o")
            .replace("Ç", "C")
            .replace("ç", "c")
    }
}
