package com.manoffajr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.manoffajr.app.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TITLE) ?: "MAN OF FAJR"
        val message = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_MESSAGE) ?: "Pray on Time • Remember Allah"
        val notifId = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_NOTIF_ID, 1001)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = UserPreferencesRepository(context).settingsFlow.first()
                NotificationHelper.showPrayerNotification(
                    context = context,
                    notificationId = notifId,
                    title = title,
                    message = message,
                    soundOption = settings.soundOption
                )
                PrayerAlarmScheduler.scheduleNextPrayers(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
