package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.data.dto.DailyGoalRequest
import com.flashlearn.data.dto.ReviewRequest
import com.flashlearn.data.dto.StudySessionRequest
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.ReviewDifficulty
import com.flashlearn.domain.model.UserStats

class StudyRepository(
    private val api: FlashLearnApi
) {

    suspend fun getStats(): UserStats = api.getStats().toDomain()

    suspend fun recordSession(cardsReviewed: Int, category: Category? = null): UserStats {
        return api.recordSession(StudySessionRequest(cardsReviewed, category)).toDomain()
    }

    suspend fun updateDailyGoal(dailyGoal: Int): UserStats {
        return api.updateDailyGoal(DailyGoalRequest(dailyGoal)).toDomain()
    }

    suspend fun submitReview(wordId: Long, difficulty: ReviewDifficulty) {
        api.submitReview(ReviewRequest(wordId, difficulty))
    }

    suspend fun getMarkedWords(difficulty: ReviewDifficulty, language: Language): List<FavoriteWord> {
        return api.getMarkedWords(difficulty, language).map { it.toDomain() }
    }
}
