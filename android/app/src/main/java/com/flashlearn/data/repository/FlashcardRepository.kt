package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.Flashcard
import com.flashlearn.domain.model.Language

class FlashcardRepository(
    private val api: FlashLearnApi
) {

    suspend fun getFlashcards(from: Language, to: Language, category: Category, dueOnly: Boolean = true): List<Flashcard> {
        return api.getFlashcards(from, to, category, dueOnly).map { it.toDomain() }
    }
}
