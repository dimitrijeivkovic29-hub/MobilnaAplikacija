package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.StudyRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.User
import com.flashlearn.domain.model.UserStats
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiData(
    val user: User,
    val stats: UserStats?
)

class HomeViewModel(
    private val userRepository: UserRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<HomeUiData>>(UiState.Loading)
    val state: StateFlow<UiState<HomeUiData>> = _state.asStateFlow()

    fun loadHome() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val user = userRepository.getCurrentUser()
                val stats = try {
                    studyRepository.getStats()
                } catch (_: Exception) {
                    null
                }
                _state.value = UiState.Success(HomeUiData(user, stats))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load")
            }
        }
    }
}
