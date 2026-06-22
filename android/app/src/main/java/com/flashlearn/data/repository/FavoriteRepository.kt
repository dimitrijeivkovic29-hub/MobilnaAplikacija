package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.data.dto.FavoriteRequest
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.Language

class FavoriteRepository(
    private val api: FlashLearnApi
) {

    suspend fun addFavorite(wordId: Long) {
        api.addFavorite(FavoriteRequest(wordId))
    }

    suspend fun removeFavorite(wordId: Long) {
        api.removeFavorite(FavoriteRequest(wordId))
    }

    suspend fun getUserFavorites(userId: Long, language: Language): List<FavoriteWord> {
        return api.getUserFavorites(userId, language).map { it.toDomain() }
    }
}
