package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.StudyRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.ReviewDifficulty
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MarkedWordsViewModel(
    private val studyRepository: StudyRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(ReviewDifficulty.HARD)
    val selectedTab: StateFlow<ReviewDifficulty> = _selectedTab.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<FavoriteWord>>>(UiState.Loading)
    val state: StateFlow<UiState<List<FavoriteWord>>> = _state.asStateFlow()

    fun selectTab(difficulty: ReviewDifficulty) {
        if (_selectedTab.value == difficulty) return
        _selectedTab.value = difficulty
        loadMarked()
    }

    fun loadMarked() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val user = userRepository.getCurrentUser()
                val language = user.selectedLanguage
                if (language == null) {
                    _state.value = UiState.Success(emptyList())
                    return@launch
                }
                val words = studyRepository.getMarkedWords(_selectedTab.value, language)
                _state.value = UiState.Success(words)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load marked words")
            }
        }
    }
}
