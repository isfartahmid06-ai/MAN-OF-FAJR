package com.manoffajr.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.CalculationMethodOption
import com.manoffajr.app.data.model.MadhabOption
import com.manoffajr.app.data.model.PrayerMessages
import com.manoffajr.app.data.model.PrayerName
import com.manoffajr.app.data.model.SoundOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "man_of_fajr_prefs")

data class UserSettings(
    val language: AppLanguage = AppLanguage.BENGALI,
    val latitude: Double = 24.5965,   // Default: Chapai Nawabganj, BD
    val longitude: Double = 88.2775,
    val locationName: String = "Chapai Nawabganj, Bangladesh",
    val calculationMethod: CalculationMethodOption = CalculationMethodOption.KARACHI,
    val madhab: MadhabOption = MadhabOption.HANAFI,
    val soundOption: SoundOption = SoundOption.DEFAULT_ALARM,
    val subscribedToAnnouncements: Boolean = true,
    val enabledPrayers: Map<PrayerName, Boolean> = PrayerName.entries.associateWith { true },
    val prayerMessages: PrayerMessages = PrayerMessages()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val MADHAB = stringPreferencesKey("madhab")
        val SOUND = stringPreferencesKey("sound_option")
        val SUBSCRIBED = booleanPreferencesKey("subscribed_announcements")
        val FAJR_ON = booleanPreferencesKey("prayer_fajr")
        val DHUHR_ON = booleanPreferencesKey("prayer_dhuhr")
        val ASR_ON = booleanPreferencesKey("prayer_asr")
        val MAGHRIB_ON = booleanPreferencesKey("prayer_maghrib")
        val ISHA_ON = booleanPreferencesKey("prayer_isha")
        val MSG_FAJR = stringPreferencesKey("msg_fajr")
        val MSG_DHUHR = stringPreferencesKey("msg_dhuhr")
        val MSG_ASR = stringPreferencesKey("msg_asr")
        val MSG_MAGHRIB = stringPreferencesKey("msg_maghrib")
        val MSG_ISHA = stringPreferencesKey("msg_isha")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.BENGALI.code
        val lang = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.BENGALI
        val calcId = prefs[Keys.CALC_METHOD] ?: CalculationMethodOption.KARACHI.id
        val calc = CalculationMethodOption.entries.firstOrNull { it.id == calcId } ?: CalculationMethodOption.KARACHI
        val madhabId = prefs[Keys.MADHAB] ?: MadhabOption.HANAFI.id
        val madhab = MadhabOption.entries.firstOrNull { it.id == madhabId } ?: MadhabOption.HANAFI
        val soundId = prefs[Keys.SOUND] ?: SoundOption.DEFAULT_ALARM.id
        val sound = SoundOption.entries.firstOrNull { it.id == soundId } ?: SoundOption.DEFAULT_ALARM

        UserSettings(
            language = lang,
            latitude = prefs[Keys.LATITUDE] ?: 24.5965,
            longitude = prefs[Keys.LONGITUDE] ?: 88.2775,
            locationName = prefs[Keys.LOCATION_NAME] ?: "Chapai Nawabganj, Bangladesh",
            calculationMethod = calc,
            madhab = madhab,
            soundOption = sound,
            subscribedToAnnouncements = prefs[Keys.SUBSCRIBED] ?: true,
            enabledPrayers = mapOf(
                PrayerName.FAJR to (prefs[Keys.FAJR_ON] ?: true),
                PrayerName.DHUHR to (prefs[Keys.DHUHR_ON] ?: true),
                PrayerName.ASR to (prefs[Keys.ASR_ON] ?: true),
                PrayerName.MAGHRIB to (prefs[Keys.MAGHRIB_ON] ?: true),
                PrayerName.ISHA to (prefs[Keys.ISHA_ON] ?: true)
            ),
            prayerMessages = PrayerMessages(
                fajr = prefs[Keys.MSG_FAJR] ?: PrayerName.FAJR.defaultBnMessage,
                dhuhr = prefs[Keys.MSG_DHUHR] ?: PrayerName.DHUHR.defaultBnMessage,
                asr = prefs[Keys.MSG_ASR] ?: PrayerName.ASR.defaultBnMessage,
                maghrib = prefs[Keys.MSG_MAGHRIB] ?: PrayerName.MAGHRIB.defaultBnMessage,
                isha = prefs[Keys.MSG_ISHA] ?: PrayerName.ISHA.defaultBnMessage
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setLocation(lat: Double, lon: Double, name: String) {
        context.dataStore.edit {
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.LOCATION_NAME] = name
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethodOption) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setMadhab(madhab: MadhabOption) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.id }
    }

    suspend fun setSoundOption(sound: SoundOption) {
        context.dataStore.edit { it[Keys.SOUND] = sound.id }
    }

    suspend fun setSubscribedToAnnouncements(subscribed: Boolean) {
        context.dataStore.edit { it[Keys.SUBSCRIBED] = subscribed }
    }

    suspend fun setPrayerEnabled(prayer: PrayerName, enabled: Boolean) {
        val key = when (prayer) {
            PrayerName.FAJR -> Keys.FAJR_ON
            PrayerName.DHUHR -> Keys.DHUHR_ON
            PrayerName.ASR -> Keys.ASR_ON
            PrayerName.MAGHRIB -> Keys.MAGHRIB_ON
            PrayerName.ISHA -> Keys.ISHA_ON
        }
        context.dataStore.edit { it[key] = enabled }
    }

    suspend fun updatePrayerMessages(messages: PrayerMessages) {
        context.dataStore.edit {
            it[Keys.MSG_FAJR] = messages.fajr
            it[Keys.MSG_DHUHR] = messages.dhuhr
            it[Keys.MSG_ASR] = messages.asr
            it[Keys.MSG_MAGHRIB] = messages.maghrib
            it[Keys.MSG_ISHA] = messages.isha
        }
    }
}
