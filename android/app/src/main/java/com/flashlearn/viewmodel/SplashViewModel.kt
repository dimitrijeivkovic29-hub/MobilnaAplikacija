package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.AuthRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.User
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SplashDestination {
    data object Login : SplashDestination()
    data object LanguageSelection : SplashDestination()
    data object Home : SplashDestination()
}

class SplashViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<SplashDestination>>(UiState.Loading)
    val state: StateFlow<UiState<SplashDestination>> = _state.asStateFlow()

    fun resolveDestination() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                if (!authRepository.hasToken()) {
                    _state.value = UiState.Success(SplashDestination.Login)
                    return@launch
                }
                val user = userRepository.getCurrentUser()
                _state.value = UiState.Success(resolveFromUser(user))
            } catch (e: Exception) {
                authRepository.logout()
                _state.value = UiState.Success(SplashDestination.Login)
            }
        }
    }

    private fun resolveFromUser(user: User): SplashDestination {
        return when (user.selectedLanguage) {
            null -> SplashDestination.LanguageSelection
            else -> SplashDestination.Home
        }
    }
}
