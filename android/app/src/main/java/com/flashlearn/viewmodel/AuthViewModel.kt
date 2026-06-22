package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.AuthRepository
import com.flashlearn.domain.model.User
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<User>?>(null)
    val loginState: StateFlow<UiState<User>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<User>?>(null)
    val registerState: StateFlow<UiState<User>?> = _registerState.asStateFlow()

    fun resetLoginState() {
        _loginState.value = null
    }

    fun login(usernameOrEmail: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            try {
                val user = authRepository.login(usernameOrEmail, password)
                _loginState.value = UiState.Success(user)
            } catch (e: Exception) {
                _loginState.value = UiState.Error(parseError(e))
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            try {
                val user = authRepository.register(username, email, password)
                _registerState.value = UiState.Success(user)
            } catch (e: Exception) {
                _registerState.value = UiState.Error(parseError(e))
            }
        }
    }

    fun clearRegisterState() {
        _registerState.value = null
    }

    private fun parseError(e: Exception): String {
        val msg = e.message ?: "Request failed"
        val type = e.javaClass.simpleName
        return when {
            type.contains("Timeout", ignoreCase = true) ||
                msg.contains("timeout", ignoreCase = true) ->
                "Connection timed out. On a real phone use your PC IP in android/local.properties " +
                    "(API_BASE_URL=http://192.168.x.x:8080/), rebuild the app, and start the backend."
            type.contains("Connect", ignoreCase = true) ||
                msg.contains("Failed to connect", ignoreCase = true) ||
                msg.contains("Connection refused", ignoreCase = true) ->
                "Cannot reach server. Start backend (mvn spring-boot:run) and check API_BASE_URL + same Wi-Fi."
            msg.contains("409") || msg.contains("Conflict") ->
                "Username or email already exists"
            msg.contains("401") ->
                "Invalid credentials"
            else -> msg
        }
    }
}
