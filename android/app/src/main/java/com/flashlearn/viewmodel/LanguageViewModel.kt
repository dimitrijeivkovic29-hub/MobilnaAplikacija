package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.User
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LanguageViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<User>?>(null)
    val state: StateFlow<UiState<User>?> = _state.asStateFlow()

    fun selectLanguage(language: Language) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val user = userRepository.updateLanguage(language)
                _state.value = UiState.Success(user)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to update language")
            }
        }
    }
}
