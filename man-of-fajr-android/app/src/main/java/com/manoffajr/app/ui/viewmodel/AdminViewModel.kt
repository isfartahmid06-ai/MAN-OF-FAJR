package com.manoffajr.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manoffajr.app.data.model.NotificationLog
import com.manoffajr.app.data.model.PrayerMessages
import com.manoffajr.app.data.model.UserProfile
import com.manoffajr.app.data.remote.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class AdminUiState(
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val members: List<UserProfile> = emptyList(),
    val logs: List<NotificationLog> = emptyList(),
    val prayerMessages: PrayerMessages = PrayerMessages()
)

class AdminViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observePrayerMessages().collectLatest { msgs ->
                _uiState.value = _uiState.value.copy(prayerMessages = msgs)
            }
        }
    }

    fun loginWithPassword(password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, statusMessage = null)
            val result = repo.verifyAdminPassword(password)
            result.fold(
                onSuccess = { valid ->
                    if (valid) {
                        _uiState.value = _uiState.value.copy(
                            isAuthenticated = true,
                            isLoading = false,
                            statusMessage = "Admin verified"
                        )
                        refreshDashboardData()
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            statusMessage = "Incorrect admin password"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        statusMessage = err.localizedMessage ?: "Verification failed"
                    )
                }
            )
        }
    }

    fun refreshDashboardData() {
        viewModelScope.launch {
            val members = repo.fetchRegisteredMembers().getOrDefault(emptyList())
            val logs = repo.fetchNotificationLogs().getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(members = members, logs = logs)
        }
    }

    fun sendAnnouncement(title: String, body: String, category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, statusMessage = null)
            val res = repo.sendAdminAnnouncement(title, body, category)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                statusMessage = res.fold(
                    onSuccess = { "Push notification sent to all subscribed members!" },
                    onFailure = { it.localizedMessage ?: "Failed to send notification" }
                )
            )
            refreshDashboardData()
        }
    }

    fun savePrayerMessages(messages: PrayerMessages) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val res = repo.updatePrayerMessages(messages)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                statusMessage = res.fold(
                    onSuccess = { "Prayer reminder messages updated!" },
                    onFailure = { it.localizedMessage ?: "Update failed" }
                )
            )
        }
    }

    fun saveGlobalSettings(announcementsEnabled: Boolean, prefix: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val res = repo.updateGlobalNotificationSettings(announcementsEnabled, prefix)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                statusMessage = res.fold(
                    onSuccess = { "Global notification settings saved!" },
                    onFailure = { it.localizedMessage ?: "Update failed" }
                )
            )
        }
    }

    fun changePassword(currentPass: String, newPass: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val res = repo.changeAdminPassword(currentPass, newPass)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                statusMessage = res.fold(
                    onSuccess = { ok -> if (ok) "Admin password changed!" else "Current password mismatch" },
                    onFailure = { it.localizedMessage ?: "Password change failed" }
                )
            )
        }
    }

    fun logoutAdmin() {
        repo.logout()
        _uiState.value = AdminUiState()
    }
}
