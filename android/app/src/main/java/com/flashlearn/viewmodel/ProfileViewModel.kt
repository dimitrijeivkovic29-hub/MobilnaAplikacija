package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.AuthRepository
import com.flashlearn.data.repository.StudyRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.User
import com.flashlearn.domain.model.UserStats
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileFormState(
    val username: String = "",
    val email: String = "",
    val newPassword: String = "",
    val language: Language = Language.SR,
    val favoriteCount: Long = 0,
    val dailyGoal: Int = 10
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<UiState<User>>(UiState.Loading)
    val userState: StateFlow<UiState<User>> = _userState.asStateFlow()

    private val _statsState = MutableStateFlow<UiState<UserStats>?>(null)
    val statsState: StateFlow<UiState<UserStats>?> = _statsState.asStateFlow()

    private val _formState = MutableStateFlow(ProfileFormState())
    val formState: StateFlow<ProfileFormState> = _formState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<User>?>(null)
    val saveState: StateFlow<UiState<User>?> = _saveState.asStateFlow()

    private val _goalState = MutableStateFlow<UiState<UserStats>?>(null)
    val goalState: StateFlow<UiState<UserStats>?> = _goalState.asStateFlow()

    private val _logoutComplete = MutableStateFlow(false)
    val logoutComplete: StateFlow<Boolean> = _logoutComplete.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _userState.value = UiState.Loading
            _saveState.value = null
            try {
                val user = userRepository.getCurrentUser()
                val stats = studyRepository.getStats()
                _userState.value = UiState.Success(user)
                _statsState.value = UiState.Success(stats)
                _formState.value = ProfileFormState(
                    username = user.username,
                    email = user.email,
                    newPassword = "",
                    language = user.selectedLanguage ?: Language.SR,
                    favoriteCount = user.favoriteCount,
                    dailyGoal = stats.dailyGoal
                )
            } catch (e: Exception) {
                _userState.value = UiState.Error(e.message ?: "Failed to load profile")
            }
        }
    }

    fun updateUsername(value: String) {
        _formState.value = _formState.value.copy(username = value)
    }

    fun updateEmail(value: String) {
        _formState.value = _formState.value.copy(email = value)
    }

    fun updateNewPassword(value: String) {
        _formState.value = _formState.value.copy(newPassword = value)
    }

    fun updateLanguage(language: Language) {
        _formState.value = _formState.value.copy(language = language)
    }

    fun updateDailyGoal(goal: Int) {
        _formState.value = _formState.value.copy(dailyGoal = goal)
    }

    fun saveDailyGoal() {
        val goal = _formState.value.dailyGoal
        viewModelScope.launch {
            try {
                val stats = studyRepository.updateDailyGoal(goal)
                _goalState.value = UiState.Success(stats)
                _statsState.value = UiState.Success(stats)
            } catch (e: Exception) {
                _goalState.value = UiState.Error(e.message ?: "Failed to update goal")
            }
        }
    }

    fun saveProfile() {
        val form = _formState.value
        if (form.username.isBlank() || form.email.isBlank()) {
            _saveState.value = UiState.Error("Username and email are required")
            return
        }
        if (form.newPassword.isNotBlank() && form.newPassword.length < 6) {
            _saveState.value = UiState.Error("Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _saveState.value = UiState.Loading
            try {
                val user = userRepository.updateProfile(
                    username = form.username.trim(),
                    email = form.email.trim(),
                    language = form.language,
                    newPassword = form.newPassword.takeIf { it.isNotBlank() }
                )
                studyRepository.updateDailyGoal(form.dailyGoal)
                val stats = studyRepository.getStats()
                _saveState.value = UiState.Success(user)
                _userState.value = UiState.Success(user)
                _statsState.value = UiState.Success(stats)
                _formState.value = _formState.value.copy(
                    username = user.username,
                    email = user.email,
                    newPassword = "",
                    language = user.selectedLanguage ?: form.language,
                    favoriteCount = user.favoriteCount,
                    dailyGoal = stats.dailyGoal
                )
            } catch (e: Exception) {
                _saveState.value = UiState.Error(parseError(e))
            }
        }
    }

    fun clearSaveState() {
        _saveState.value = null
        _goalState.value = null
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _logoutComplete.value = true
        }
    }

    private fun parseError(e: Exception): String {
        val msg = e.message ?: "Update failed"
        return when {
            msg.contains("409") || msg.contains("Conflict") ->
                "Username or email already in use"
            else -> msg
        }
    }
}
