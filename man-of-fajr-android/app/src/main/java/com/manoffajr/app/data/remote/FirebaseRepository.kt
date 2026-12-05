package com.manoffajr.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.messaging.FirebaseMessaging
import com.manoffajr.app.data.model.Announcement
import com.manoffajr.app.data.model.NotificationLog
import com.manoffajr.app.data.model.PrayerMessages
import com.manoffajr.app.data.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance()
    private val messaging: FirebaseMessaging = FirebaseMessaging.getInstance()

    companion object {
        const val TOPIC_ALL_MEMBERS = "all_members"
    }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun registerMember(
        name: String,
        email: String,
        password: String,
        city: String,
        language: String
    ): Result<UserProfile> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val uid = result.user?.uid ?: error("User creation failed")
        val profile = UserProfile(
            uid = uid,
            name = name.trim(),
            email = email.trim(),
            city = city.trim().ifEmpty { "Chapai Nawabganj" },
            language = language,
            notificationsSubscribed = true,
            createdAt = System.currentTimeMillis()
        )
        firestore.collection("users").document(uid).set(profile).await()
        messaging.subscribeToTopic(TOPIC_ALL_MEMBERS).await()
        profile
    }

    suspend fun loginMember(email: String, password: String): Result<FirebaseUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        result.user ?: error("Login failed")
    }

    fun logout() {
        auth.signOut()
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val snap = firestore.collection("users").document(uid).get().await()
        return snap.toObject(UserProfile::class.java)
    }

    suspend fun updateSubscriptionStatus(subscribed: Boolean): Result<Unit> = runCatching {
        if (subscribed) {
            messaging.subscribeToTopic(TOPIC_ALL_MEMBERS).await()
        } else {
            messaging.unsubscribeFromTopic(TOPIC_ALL_MEMBERS).await()
        }
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid)
                .update("notificationsSubscribed", subscribed)
                .await()
        }
        Unit
    }

    fun observeAnnouncements(): Flow<List<Announcement>> = callbackFlow {
        val reg = firestore.collection("announcements")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Announcement::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observePrayerMessages(): Flow<PrayerMessages> = callbackFlow {
        val reg = firestore.collection("config").document("prayer_messages")
            .addSnapshotListener { snap, _ ->
                val msgs = snap?.toObject(PrayerMessages::class.java)
                if (msgs != null) trySend(msgs)
            }
        awaitClose { reg.remove() }
    }

    suspend fun verifyAdminPassword(password: String): Result<Boolean> = runCatching {
        val data = hashMapOf("password" to password)
        val result = functions
            .getHttpsCallable("verifyAdminPassword")
            .call(data)
            .await()
        val responseMap = result.getData() as? Map<*, *>
        val customToken = responseMap?.get("customToken") as? String
        val valid = responseMap?.get("valid") as? Boolean ?: false
        if (valid && !customToken.isNullOrBlank()) {
            auth.signInWithCustomToken(customToken).await()
            true
        } else {
            false
        }
    }

    suspend fun sendAdminAnnouncement(
        title: String,
        body: String,
        category: String
    ): Result<Unit> = runCatching {
        val data = hashMapOf(
            "title" to title.trim(),
            "body" to body.trim(),
            "category" to category
        )
        functions.getHttpsCallable("sendAnnouncementToAll").call(data).await()
        Unit
    }

    suspend fun updatePrayerMessages(messages: PrayerMessages): Result<Unit> = runCatching {
        firestore.collection("config").document("prayer_messages").set(messages).await()
        Unit
    }

    suspend fun updateGlobalNotificationSettings(
        announcementsEnabled: Boolean,
        dailyReminderPrefix: String
    ): Result<Unit> = runCatching {
        val payload = mapOf(
            "announcementsEnabled" to announcementsEnabled,
            "dailyReminderPrefix" to dailyReminderPrefix,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection("config").document("notification_settings").set(payload).await()
        Unit
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Result<Boolean> = runCatching {
        val data = hashMapOf(
            "currentPassword" to currentPassword,
            "newPassword" to newPassword
        )
        val result = functions.getHttpsCallable("changeAdminPassword").call(data).await()
        val map = result.getData() as? Map<*, *>
        map?.get("success") as? Boolean ?: false
    }

    suspend fun fetchRegisteredMembers(): Result<List<UserProfile>> = runCatching {
        val snap = firestore.collection("users")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        snap.documents.mapNotNull { it.toObject(UserProfile::class.java) }
    }

    suspend fun fetchNotificationLogs(): Result<List<NotificationLog>> = runCatching {
        val snap = firestore.collection("notification_logs")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .await()
        snap.documents.mapNotNull { it.toObject(NotificationLog::class.java)?.copy(id = it.id) }
    }
}
