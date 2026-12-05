package com.manoffajr.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.manoffajr.app.MainActivity
import com.manoffajr.app.data.model.SoundOption

object NotificationHelper {

    const val CHANNEL_PRAYER_DEFAULT = "man_of_fajr_prayer_default"
    const val CHANNEL_PRAYER_VIBRATE = "man_of_fajr_prayer_vibrate"
    const val CHANNEL_PRAYER_SILENT = "man_of_fajr_prayer_silent"
    const val CHANNEL_ANNOUNCEMENTS = "man_of_fajr_announcements"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val defaultPrayer = NotificationChannel(
            CHANNEL_PRAYER_DEFAULT,
            "Prayer Reminders (Sound)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily 5 prayer time notifications with sound"
            setSound(alarmSound, audioAttrs)
            enableVibration(true)
        }

        val vibratePrayer = NotificationChannel(
            CHANNEL_PRAYER_VIBRATE,
            "Prayer Reminders (Vibrate)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily 5 prayer time notifications with vibration only"
            setSound(null, null)
            enableVibration(true)
        }

        val silentPrayer = NotificationChannel(
            CHANNEL_PRAYER_SILENT,
            "Prayer Reminders (Silent)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent prayer time reminders"
            setSound(null, null)
            enableVibration(false)
        }

        val announcements = NotificationChannel(
            CHANNEL_ANNOUNCEMENTS,
            "Islamic Announcements",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Official announcements and reminders from MAN OF FAJR"
            enableVibration(true)
        }

        manager.createNotificationChannels(
            listOf(defaultPrayer, vibratePrayer, silentPrayer, announcements)
        )
    }

    fun showPrayerNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        soundOption: SoundOption
    ) {
        if (!hasNotificationPermission(context)) return

        val channelId = when (soundOption) {
            SoundOption.DEFAULT_ALARM -> CHANNEL_PRAYER_DEFAULT
            SoundOption.VIBRATE_ONLY -> CHANNEL_PRAYER_VIBRATE
            SoundOption.SILENT -> CHANNEL_PRAYER_SILENT
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    fun showAnnouncementNotification(context: Context, title: String, body: String) {
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            9001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ANNOUNCEMENTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        NotificationManagerCompat.from(context)
            .notify((System.currentTimeMillis() % 100000).toInt(), builder.build())
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
