package com.manoffajr.app.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class ManOfFajrMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "MAN OF FAJR"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Pray on Time • Remember Allah"

        NotificationHelper.showAnnouncementNotification(
            context = applicationContext,
            title = title,
            body = body
        )
    }
}
