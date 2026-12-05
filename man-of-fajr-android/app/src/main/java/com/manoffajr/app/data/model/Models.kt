package com.manoffajr.app.data.model

enum class PrayerName(
    val key: String,
    val enName: String,
    val bnName: String,
    val defaultEnMessage: String,
    val defaultBnMessage: String,
    val requestCode: Int
) {
    FAJR(
        key = "fajr",
        enName = "Fajr",
        bnName = "ফজর",
        defaultEnMessage = "Wake up for Fajr! Prayer is better than sleep.",
        defaultBnMessage = "ফজরের সময় হয়েছে! ঘুমের চেয়ে নামাজ উত্তম।",
        requestCode = 1001
    ),
    DHUHR(
        key = "dhuhr",
        enName = "Dhuhr",
        bnName = "যোহর",
        defaultEnMessage = "It is time for Dhuhr prayer. Pause and remember Allah.",
        defaultBnMessage = "যোহরের ওয়াক্ত হয়েছে। ব্যস্ততা থামিয়ে আল্লাহর সামনে দাঁড়ান।",
        requestCode = 1002
    ),
    ASR(
        key = "asr",
        enName = "Asr",
        bnName = "আসর",
        defaultEnMessage = "Asr prayer time has begun. Guard your middle prayer.",
        defaultBnMessage = "আসরের সময় হয়েছে। মধ্যবর্তী নামাজের হিফাজত করুন।",
        requestCode = 1003
    ),
    MAGHRIB(
        key = "maghrib",
        enName = "Maghrib",
        bnName = "মাগরিব",
        defaultEnMessage = "Maghrib time! Thank Allah for another blessed day.",
        defaultBnMessage = "মাগরিবের সময় হয়েছে! আরেকটি সুন্দর দিনের জন্য আল্লাহর শুকরিয়া আদায় করুন।",
        requestCode = 1004
    ),
    ISHA(
        key = "isha",
        enName = "Isha",
        bnName = "ইশা",
        defaultEnMessage = "Isha prayer time. End your day in peace with Allah.",
        defaultBnMessage = "ইশার সময় হয়েছে। আল্লাহর স্মরণে প্রশান্তির সাথে দিন শেষ করুন।",
        requestCode = 1005
    )
}

enum class AppLanguage(val code: String, val label: String) {
    BENGALI("bn", "বাংলা"),
    ENGLISH("en", "English")
}

enum class CalculationMethodOption(val id: String, val enName: String, val bnName: String) {
    KARACHI("karachi", "University of Islamic Sciences, Karachi", "করাচি (বাংলাদেশ ও উপমহাদেশ)"),
    MWL("mwl", "Muslim World League", "মুসলিম ওয়ার্ল্ড লিগ"),
    ISNA("isna", "ISNA (North America)", "ইসনা (উত্তর আমেরিকা)"),
    EGYPTIAN("egyptian", "Egyptian General Authority", "মিশরীয় জেনারেল অথরিটি"),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura University, Makkah", "উম্মুল কুরা, মক্কা")
}

enum class MadhabOption(val id: String, val enName: String, val bnName: String) {
    HANAFI("hanafi", "Hanafi (Standard in BD)", "হানাফি"),
    SHAFI("shafi", "Shafi / Standard", "শাফেয়ী / সাধারণ")
}

enum class SoundOption(val id: String, val enName: String, val bnName: String) {
    DEFAULT_ALARM("default", "Default Prayer Chime", "ডিফল্ট সাউন্ড"),
    VIBRATE_ONLY("vibrate", "Vibrate Only", "শুধু ভাইব্রেশন"),
    SILENT("silent", "Silent Banner", "নীরব নোটিফিকেশন")
}

data class PrayerTimeItem(
    val prayer: PrayerName,
    val timeMillis: Long,
    val formattedTime: String,
    val isNext: Boolean = false,
    val isPassed: Boolean = false,
    val reminderEnabled: Boolean = true
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val city: String = "Chapai Nawabganj",
    val language: String = "bn",
    val notificationsSubscribed: Boolean = true,
    val createdAt: Long = 0L
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "General",
    val createdAt: Long = 0L,
    val sentBy: String = "Admin"
)

data class NotificationLog(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "announcement",
    val sentAt: Long = 0L,
    val status: String = "sent"
)

data class PrayerMessages(
    val fajr: String = PrayerName.FAJR.defaultBnMessage,
    val dhuhr: String = PrayerName.DHUHR.defaultBnMessage,
    val asr: String = PrayerName.ASR.defaultBnMessage,
    val maghrib: String = PrayerName.MAGHRIB.defaultBnMessage,
    val isha: String = PrayerName.ISHA.defaultBnMessage
) {
    fun messageFor(prayer: PrayerName): String = when (prayer) {
        PrayerName.FAJR -> fajr
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

data class DailyReminder(
    val enText: String,
    val bnText: String,
    val source: String
)
