package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.data.repository.WordSearchRepository
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.Language
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val wordSearchRepository: WordSearchRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _results = MutableStateFlow<UiState<List<FavoriteWord>>>(UiState.Success(emptyList()))
    val results: StateFlow<UiState<List<FavoriteWord>>> = _results.asStateFlow()

    private var searchJob: Job? = null
    private var language: Language = Language.SR

    fun loadLanguage() {
        viewModelScope.launch {
            try {
                language = userRepository.getCurrentUser().selectedLanguage ?: Language.SR
            } catch (_: Exception) {
            }
        }
    }

    fun search(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _results.value = UiState.Success(emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            _results.value = UiState.Loading
            try {
                val list = wordSearchRepository.search(query, language)
                _results.value = UiState.Success(list)
            } catch (e: Exception) {
                _results.value = UiState.Error(e.message ?: "Search failed")
            }
        }
    }
}
