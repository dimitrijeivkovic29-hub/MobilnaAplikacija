package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.FavoriteRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<FavoriteWord>>>(UiState.Loading)
    val state: StateFlow<UiState<List<FavoriteWord>>> = _state.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val user = userRepository.getCurrentUser()
                val language = user.selectedLanguage
                if (language == null) {
                    _state.value = UiState.Success(emptyList())
                    return@launch
                }
                val favorites = favoriteRepository.getUserFavorites(user.id, language)
                _state.value = UiState.Success(favorites)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load favorites")
            }
        }
    }

    fun removeFavorite(wordId: Long) {
        viewModelScope.launch {
            try {
                favoriteRepository.removeFavorite(wordId)
                val current = (_state.value as? UiState.Success)?.data ?: return@launch
                _state.value = UiState.Success(current.filter { it.wordId != wordId })
            } catch (_: Exception) {
            }
        }
    }
}
