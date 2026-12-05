package com.manoffajr.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.manoffajr.app.data.local.UserPreferencesRepository
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.prayer.PrayerTimeCalculator
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.Date

object PrayerAlarmScheduler {

    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    suspend fun scheduleNextPrayers(context: Context) {
        val prefs = UserPreferencesRepository(context).settingsFlow.first()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        val todayPrayers = PrayerTimeCalculator.calculatePrayersForDate(
            date = Date(),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            methodOption = prefs.calculationMethod,
            madhabOption = prefs.madhab,
            enabledMap = prefs.enabledPrayers,
            language = prefs.language
        )

        val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowPrayers = PrayerTimeCalculator.calculatePrayersForDate(
            date = tomorrowCal.time,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            methodOption = prefs.calculationMethod,
            madhabOption = prefs.madhab,
            enabledMap = prefs.enabledPrayers,
            language = prefs.language
        )

        todayPrayers.forEachIndexed { index, item ->
            val prayer = item.prayer
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val existingPending = PendingIntent.getBroadcast(
                context,
                prayer.requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!item.reminderEnabled) {
                alarmManager.cancel(existingPending)
                return@forEachIndexed
            }

            val triggerMillis = if (item.timeMillis > now + 5_000L) {
                item.timeMillis
            } else {
                tomorrowPrayers[index].timeMillis
            }

            val title = if (prefs.language == AppLanguage.BENGALI) {
                "MAN OF FAJR • ${prayer.bnName} নামাজ"
            } else {
                "MAN OF FAJR • ${prayer.enName} Prayer"
            }
            val message = prefs.prayerMessages.messageFor(prayer)

            val alarmIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, prayer.key)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_MESSAGE, message)
                putExtra(EXTRA_NOTIF_ID, prayer.requestCode)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                prayer.requestCode,
                alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }

            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        }
    }
}
