package com.flashlearn.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LANGUAGE_SELECTION = "language_selection"
    const val HOME = "home"
    const val FLASHCARDS = "flashcards/{category}"
    const val FAVORITES = "favorites"
    const val MARKED_WORDS = "marked_words"
    const val PROFILE = "profile"
    const val SEARCH = "search"

    fun flashcards(category: String) = "flashcards/$category"
}
