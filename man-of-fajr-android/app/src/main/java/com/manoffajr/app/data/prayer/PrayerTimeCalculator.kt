package com.manoffajr.app.data.prayer

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.CalculationMethodOption
import com.manoffajr.app.data.model.DailyReminder
import com.manoffajr.app.data.model.MadhabOption
import com.manoffajr.app.data.model.PrayerName
import com.manoffajr.app.data.model.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object PrayerTimeCalculator {

    private fun toAdhanMethod(option: CalculationMethodOption): CalculationMethod = when (option) {
        CalculationMethodOption.KARACHI -> CalculationMethod.KARACHI
        CalculationMethodOption.MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE
        CalculationMethodOption.ISNA -> CalculationMethod.NORTH_AMERICA
        CalculationMethodOption.EGYPTIAN -> CalculationMethod.EGYPTIAN
        CalculationMethodOption.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
    }

    private fun toAdhanMadhab(option: MadhabOption): Madhab = when (option) {
        MadhabOption.HANAFI -> Madhab.HANAFI
        MadhabOption.SHAFI -> Madhab.SHAFI
    }

    fun calculatePrayersForDate(
        date: Date,
        latitude: Double,
        longitude: Double,
        methodOption: CalculationMethodOption,
        madhabOption: MadhabOption,
        enabledMap: Map<PrayerName, Boolean>,
        language: AppLanguage
    ): List<PrayerTimeItem> {
        val coords = Coordinates(latitude, longitude)
        val dateComponents = DateComponents.from(date)
        val params = toAdhanMethod(methodOption).parameters.apply {
            madhab = toAdhanMadhab(madhabOption)
        }
        val adhanTimes = PrayerTimes(coords, dateComponents, params)
        val now = System.currentTimeMillis()
        val nextAdhanPrayer = adhanTimes.nextPrayer(Date(now))

        val locale = if (language == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
        val timeFmt = SimpleDateFormat("hh:mm a", locale)

        val rawList = listOf(
            PrayerName.FAJR to adhanTimes.fajr.time,
            PrayerName.DHUHR to adhanTimes.dhuhr.time,
            PrayerName.ASR to adhanTimes.asr.time,
            PrayerName.MAGHRIB to adhanTimes.maghrib.time,
            PrayerName.ISHA to adhanTimes.isha.time
        )

        val nextTarget = when (nextAdhanPrayer) {
            Prayer.FAJR -> PrayerName.FAJR
            Prayer.DHUHR -> PrayerName.DHUHR
            Prayer.ASR -> PrayerName.ASR
            Prayer.MAGHRIB -> PrayerName.MAGHRIB
            Prayer.ISHA -> PrayerName.ISHA
            else -> null
        }

        return rawList.map { (prayerName, millis) ->
            PrayerTimeItem(
                prayer = prayerName,
                timeMillis = millis,
                formattedTime = timeFmt.format(Date(millis)),
                isNext = (prayerName == nextTarget),
                isPassed = millis < now,
                reminderEnabled = enabledMap[prayerName] ?: true
            )
        }
    }

    fun getNextPrayerCountdown(
        latitude: Double,
        longitude: Double,
        methodOption: CalculationMethodOption,
        madhabOption: MadhabOption
    ): Pair<PrayerName, Long> {
        val now = Date()
        val coords = Coordinates(latitude, longitude)
        val params = toAdhanMethod(methodOption).parameters.apply {
            madhab = toAdhanMadhab(madhabOption)
        }
        val todayTimes = PrayerTimes(coords, DateComponents.from(now), params)
        val next = todayTimes.nextPrayer(now)

        return when (next) {
            Prayer.FAJR -> PrayerName.FAJR to (todayTimes.fajr.time - now.time).coerceAtLeast(0L)
            Prayer.SUNRISE, Prayer.DHUHR -> PrayerName.DHUHR to (todayTimes.dhuhr.time - now.time).coerceAtLeast(0L)
            Prayer.ASR -> PrayerName.ASR to (todayTimes.asr.time - now.time).coerceAtLeast(0L)
            Prayer.MAGHRIB -> PrayerName.MAGHRIB to (todayTimes.maghrib.time - now.time).coerceAtLeast(0L)
            Prayer.ISHA -> PrayerName.ISHA to (todayTimes.isha.time - now.time).coerceAtLeast(0L)
            else -> {
                val cal = Calendar.getInstance().apply {
                    time = now
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                val tomorrowTimes = PrayerTimes(coords, DateComponents.from(cal.time), params)
                PrayerName.FAJR to (tomorrowTimes.fajr.time - now.time).coerceAtLeast(0L)
            }
        }
    }

    fun formatCountdown(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun getEnglishDate(): String {
        val fmt = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH)
        return fmt.format(Date())
    }

    fun getBengaliDate(): String {
        val fmt = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("bn", "BD"))
        return fmt.format(Date())
    }

    fun getDailyReminder(): DailyReminder {
        val reminders = listOf(
            DailyReminder(
                enText = "Verily, in the remembrance of Allah do hearts find rest.",
                bnText = "জেনে রেখো, আল্লাহর স্মরণেই হৃদয় প্রশান্তি লাভ করে।",
                source = "Surah Ar-Ra'd 13:28"
            ),
            DailyReminder(
                enText = "The closest a servant comes to his Lord is when he is prostrating.",
                bnText = "বান্দা তার রবের সবচেয়ে নিকটবর্তী হয় যখন সে সিজদায় থাকে।",
                source = "Sahih Muslim"
            ),
            DailyReminder(
                enText = "Establish prayer at the two ends of the day and at the approach of the night.",
                bnText = "দিনের দুই প্রান্তে এবং রাতের কিছু অংশে নামাজ কায়েম করো।",
                source = "Surah Hud 11:114"
            ),
            DailyReminder(
                enText = "Whoever prays Fajr in congregation is under the protection of Allah.",
                bnText = "যে ব্যক্তি ফজরের নামাজ জামাতে আদায় করে, সে আল্লাহর জিম্মায় থাকে।",
                source = "Sahih Muslim"
            ),
            DailyReminder(
                enText = "So remember Me; I will remember you. And be grateful to Me.",
                bnText = "সুতরাং তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব।",
                source = "Surah Al-Baqarah 2:152"
            )
        )
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % reminders.size
        return reminders[dayIndex]
    }
}
