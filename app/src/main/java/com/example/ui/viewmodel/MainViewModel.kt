package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesManager
import com.example.data.local.ReminderSettings
import com.example.data.local.UserProfileEntity
import com.example.data.repository.AuthRepository
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class MainViewModel(
    private val authRepository: AuthRepository,
    private val prefs: PreferencesManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    val currentUser: StateFlow<UserProfileEntity?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val themeMode: StateFlow<ThemeMode> = prefs.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.DARK)

    val reminderSettings: StateFlow<ReminderSettings> = prefs.reminderSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReminderSettings())

    init {
        viewModelScope.launch {
            delay(1350L)
            _showSplash.value = false
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
        }
    }

    fun signUp(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = authRepository.signUp(fullName, email, password)
            _authUiState.value = result.fold(
                onSuccess = { AuthUiState(isLoading = false, errorMessage = null) },
                onFailure = { AuthUiState(isLoading = false, errorMessage = it.localizedMessage ?: "Sign up failed.") }
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = authRepository.login(email, password)
            _authUiState.value = result.fold(
                onSuccess = { AuthUiState(isLoading = false, errorMessage = null) },
                onFailure = { AuthUiState(isLoading = false, errorMessage = it.localizedMessage ?: "Login failed.") }
            )
        }
    }

    fun quickStartAthleteProfile() {
        viewModelScope.launch {
            _authUiState.value = AuthUiState(isLoading = true)
            val result = authRepository.continueWithLocalAthleteProfile()
            _authUiState.value = result.fold(
                onSuccess = { AuthUiState(isLoading = false, errorMessage = null) },
                onFailure = { AuthUiState(isLoading = false, errorMessage = it.localizedMessage ?: "Could not start profile.") }
            )
        }
    }

    fun clearAuthError() {
        _authUiState.value = _authUiState.value.copy(errorMessage = null)
    }

    fun updateProfile(updated: UserProfileEntity) {
        viewModelScope.launch {
            authRepository.updateProfile(updated)
        }
    }

    fun updateWorkoutReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val next = reminderSettings.value.copy(
                workoutReminderEnabled = enabled,
                workoutHour = hour,
                workoutMinute = minute
            )
            prefs.updateReminderSettings(next)
            reminderScheduler.scheduleDailyWorkoutReminder(enabled, hour, minute)
        }
    }

    fun updateHydrationReminder(enabled: Boolean) {
        viewModelScope.launch {
            val next = reminderSettings.value.copy(hydrationReminderEnabled = enabled)
            prefs.updateReminderSettings(next)
            reminderScheduler.scheduleHydrationReminder(enabled)
        }
    }

    fun sendTestNotification() {
        reminderScheduler.triggerImmediateTestReminder()
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val prefs: PreferencesManager,
        private val reminderScheduler: ReminderScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(authRepository, prefs, reminderScheduler) as T
        }
    }
}
