package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.Language

class WordSearchRepository(
    private val api: FlashLearnApi
) {

    suspend fun search(query: String, language: Language): List<FavoriteWord> {
        if (query.isBlank()) return emptyList()
        return api.searchWords(query.trim(), language).map { it.toDomain() }
    }
}
