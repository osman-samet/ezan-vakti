package com.ezanvakti.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ezanvakti.app.MainActivity
import com.ezanvakti.app.data.model.DailyPrayerTimes
import com.ezanvakti.app.data.model.PrayerType
import com.ezanvakti.app.data.model.UserPreferences
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAll(times: DailyPrayerTimes, prefs: UserPreferences) {
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()

        for (prayer in PrayerType.alarmPrayers()) {
            val requestCode = 4000 + prayer.ordinal
            if (!prefs.isPrayerEnabled(prayer)) {
                cancelPrayer(requestCode)
                continue
            }

            val parsedTime = parseHHmm(times.timeFor(prayer)) ?: continue
            var targetDateTime = LocalDateTime.of(today, parsedTime)
            if (!targetDateTime.isAfter(now.plusSeconds(5))) {
                targetDateTime = targetDateTime.plusDays(1)
            }

            val triggerAtMillis = targetDateTime.atZone(zone).toInstant().toEpochMilli()
            val targetDateKey = targetDateTime.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)

            val alarmIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_KEY, prayer.key)
                putExtra(PrayerAlarmReceiver.EXTRA_DATE_KEY, targetDateKey)
                putExtra(PrayerAlarmReceiver.EXTRA_TIME_TEXT, times.timeFor(prayer))
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val showAppIntent = PendingIntent.getActivity(
                context,
                requestCode + 100,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                if (canScheduleExactAlarms()) {
                    // setAlarmClock ensures the system wakes reliably from Doze mode
                    // even when the screen is off or the app is completely closed.
                    val alarmInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showAppIntent)
                    alarmManager.setAlarmClock(alarmInfo, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    private fun cancelPrayer(requestCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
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
}
