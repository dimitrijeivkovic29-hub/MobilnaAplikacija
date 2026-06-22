package com.flashlearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.flashlearn.AppContainer

class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel(container.authRepository, container.userRepository) as T
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(LanguageViewModel::class.java) ->
                LanguageViewModel(container.userRepository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.userRepository, container.studyRepository) as T
            modelClass.isAssignableFrom(FlashcardsViewModel::class.java) ->
                FlashcardsViewModel(
                    container.flashcardRepository,
                    container.favoriteRepository,
                    container.userRepository,
                    container.studyRepository
                ) as T
            modelClass.isAssignableFrom(FavoritesViewModel::class.java) ->
                FavoritesViewModel(container.favoriteRepository, container.userRepository) as T
            modelClass.isAssignableFrom(MarkedWordsViewModel::class.java) ->
                MarkedWordsViewModel(container.studyRepository, container.userRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(
                    container.userRepository,
                    container.authRepository,
                    container.studyRepository
                ) as T
            modelClass.isAssignableFrom(SearchViewModel::class.java) ->
                SearchViewModel(container.wordSearchRepository, container.userRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
