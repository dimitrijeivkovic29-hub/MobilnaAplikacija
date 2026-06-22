package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashlearn.data.repository.FavoriteRepository
import com.flashlearn.data.repository.FlashcardRepository
import com.flashlearn.data.repository.StudyRepository
import com.flashlearn.data.repository.UserRepository
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.Flashcard
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.ReviewDifficulty
import com.flashlearn.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FlashcardsUiData(
    val cards: List<Flashcard>,
    val favoriteIds: Set<Long>,
    val currentIndex: Int = 0,
    val reviewedThisSession: Int = 0
)

class FlashcardsViewModel(
    private val flashcardRepository: FlashcardRepository,
    private val favoriteRepository: FavoriteRepository,
    private val userRepository: UserRepository,
    private val studyRepository: StudyRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<FlashcardsUiData>>(UiState.Loading)
    val state: StateFlow<UiState<FlashcardsUiData>> = _state.asStateFlow()

    private var category: Category = Category.FOOD
    private var sessionReviewed = 0

    fun loadFlashcards(category: Category) {
        this.category = category
        sessionReviewed = 0
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val user = userRepository.getCurrentUser()
                val toLanguage = user.selectedLanguage ?: Language.SR
                val cards = flashcardRepository.getFlashcards(Language.EN, toLanguage, category, dueOnly = true)
                val favorites = favoriteRepository.getUserFavorites(user.id, toLanguage)
                val favoriteIds = favorites.map { it.wordId }.toSet()
                _state.value = UiState.Success(FlashcardsUiData(cards, favoriteIds))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Failed to load flashcards")
            }
        }
    }

    fun submitReview(difficulty: ReviewDifficulty) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        val card = current.cards.getOrNull(current.currentIndex) ?: return
        viewModelScope.launch {
            try {
                studyRepository.submitReview(card.wordId, difficulty)
                sessionReviewed++
                _state.value = UiState.Success(
                    current.copy(reviewedThisSession = sessionReviewed)
                )
                nextCard()
            } catch (_: Exception) {
            }
        }
    }

    fun flushSession() {
        if (sessionReviewed <= 0) return
        val count = sessionReviewed
        sessionReviewed = 0
        viewModelScope.launch {
            try {
                studyRepository.recordSession(count, category)
            } catch (_: Exception) {
                sessionReviewed = count
            }
        }
    }

    fun nextCard() {
        val current = (_state.value as? UiState.Success)?.data ?: return
        if (current.cards.isEmpty()) return
        val next = (current.currentIndex + 1) % current.cards.size
        _state.value = UiState.Success(current.copy(currentIndex = next))
    }

    fun previousCard() {
        val current = (_state.value as? UiState.Success)?.data ?: return
        if (current.cards.isEmpty()) return
        val prev = if (current.currentIndex == 0) current.cards.size - 1 else current.currentIndex - 1
        _state.value = UiState.Success(current.copy(currentIndex = prev))
    }

    fun toggleFavorite() {
        val current = (_state.value as? UiState.Success)?.data ?: return
        val card = current.cards.getOrNull(current.currentIndex) ?: return
        viewModelScope.launch {
            try {
                val isFavorite = current.favoriteIds.contains(card.wordId)
                if (isFavorite) {
                    favoriteRepository.removeFavorite(card.wordId)
                } else {
                    favoriteRepository.addFavorite(card.wordId)
                }
                val updatedFavorites = if (isFavorite) {
                    current.favoriteIds - card.wordId
                } else {
                    current.favoriteIds + card.wordId
                }
                _state.value = UiState.Success(current.copy(favoriteIds = updatedFavorites))
            } catch (_: Exception) {
            }
        }
    }

    override fun onCleared() {
        flushSession()
        super.onCleared()
    }
}
