package com.manoffajr.app.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.manoffajr.app.data.local.UserPreferencesRepository
import com.manoffajr.app.data.local.UserSettings
import com.manoffajr.app.data.model.Announcement
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.CalculationMethodOption
import com.manoffajr.app.data.model.MadhabOption
import com.manoffajr.app.data.model.PrayerName
import com.manoffajr.app.data.model.PrayerTimeItem
import com.manoffajr.app.data.model.SoundOption
import com.manoffajr.app.data.model.UserProfile
import com.manoffajr.app.data.prayer.PrayerTimeCalculator
import com.manoffajr.app.data.remote.FirebaseRepository
import com.manoffajr.app.notifications.PrayerAlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val englishDate: String = "",
    val bengaliDate: String = "",
    val nextPrayer: PrayerName = PrayerName.FAJR,
    val countdownText: String = "00:00:00",
    val prayers: List<PrayerTimeItem> = emptyList(),
    val dailyReminderEn: String = "",
    val dailyReminderBn: String = "",
    val dailyReminderSource: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val firebaseRepo = FirebaseRepository()

    val settings: StateFlow<UserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _announcements = MutableStateFlow<List<Announcement>>(emptyList())
    val announcements: StateFlow<List<Announcement>> = _announcements.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    init {
        startCountdownTicker()
        observeRemoteData()
        observeAuth()
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val s = settings.value
                val prayers = PrayerTimeCalculator.calculatePrayersForDate(
                    date = Date(),
                    latitude = s.latitude,
                    longitude = s.longitude,
                    methodOption = s.calculationMethod,
                    madhabOption = s.madhab,
                    enabledMap = s.enabledPrayers,
                    language = s.language
                )
                val (nextPrayer, remaining) = PrayerTimeCalculator.getNextPrayerCountdown(
                    latitude = s.latitude,
                    longitude = s.longitude,
                    methodOption = s.calculationMethod,
                    madhabOption = s.madhab
                )
                val reminder = PrayerTimeCalculator.getDailyReminder()
                _homeState.value = HomeUiState(
                    englishDate = PrayerTimeCalculator.getEnglishDate(),
                    bengaliDate = PrayerTimeCalculator.getBengaliDate(),
                    nextPrayer = nextPrayer,
                    countdownText = PrayerTimeCalculator.formatCountdown(remaining),
                    prayers = prayers,
                    dailyReminderEn = reminder.enText,
                    dailyReminderBn = reminder.bnText,
                    dailyReminderSource = reminder.source
                )
                delay(1000L)
            }
        }
    }

    private fun observeRemoteData() {
        viewModelScope.launch {
            firebaseRepo.observeAnnouncements().collectLatest {
                _announcements.value = it
            }
        }
        viewModelScope.launch {
            firebaseRepo.observePrayerMessages().collectLatest { remoteMsgs ->
                prefsRepo.updatePrayerMessages(remoteMsgs)
                PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
            }
        }
    }

    private fun observeAuth() {
        viewModelScope.launch {
            firebaseRepo.observeAuthState().collectLatest { user ->
                if (user != null && !user.isAnonymous) {
                    _userProfile.value = firebaseRepo.getUserProfile(user.uid)
                } else {
                    _userProfile.value = null
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshGpsLocation() {
        viewModelScope.launch {
            try {
                val client = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
                val loc = client.lastLocation.await() ?: return@launch
                val cityName = withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION")
                        val addresses = Geocoder(getApplication(), Locale.getDefault())
                            .getFromLocation(loc.latitude, loc.longitude, 1)
                        val addr = addresses?.firstOrNull()
                        listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.countryName)
                            .joinToString(", ")
                            .ifBlank { "${String.format(Locale.US, "%.3f", loc.latitude)}, ${String.format(Locale.US, "%.3f", loc.longitude)}" }
                    } catch (_: Exception) {
                        "${String.format(Locale.US, "%.3f", loc.latitude)}, ${String.format(Locale.US, "%.3f", loc.longitude)}"
                    }
                }
                prefsRepo.setLocation(loc.latitude, loc.longitude, cityName)
                PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
            } catch (_: Exception) {
                // Keep existing/default location if GPS unavailable
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(lang)
            PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
        }
    }

    fun setCalculationMethod(method: CalculationMethodOption) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
            PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
        }
    }

    fun setMadhab(madhab: MadhabOption) {
        viewModelScope.launch {
            prefsRepo.setMadhab(madhab)
            PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
        }
    }

    fun setSoundOption(sound: SoundOption) {
        viewModelScope.launch {
            prefsRepo.setSoundOption(sound)
        }
    }

    fun togglePrayerReminder(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerEnabled(prayer, enabled)
            PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
        }
    }

    fun toggleAnnouncementSubscription(subscribed: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSubscribedToAnnouncements(subscribed)
            firebaseRepo.updateSubscriptionStatus(subscribed)
        }
    }

    fun register(name: String, email: String, pass: String, city: String) {
        viewModelScope.launch {
            val res = firebaseRepo.registerMember(name, email, pass, city, settings.value.language.code)
            _authMessage.value = res.fold(
                onSuccess = {
                    _userProfile.value = it
                    "Account created & subscribed!"
                },
                onFailure = { it.localizedMessage ?: "Registration failed" }
            )
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            val res = firebaseRepo.loginMember(email, pass)
            _authMessage.value = res.fold(
                onSuccess = { "Logged in successfully" },
                onFailure = { it.localizedMessage ?: "Login failed" }
            )
        }
    }

    fun logout() {
        firebaseRepo.logout()
        _userProfile.value = null
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    fun rescheduleAlarmsNow() {
        viewModelScope.launch {
            PrayerAlarmScheduler.scheduleNextPrayers(getApplication())
        }
    }
}
