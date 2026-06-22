package com.flashlearn.data.dto

import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.ReviewDifficulty

data class StudySessionRequest(
    val cardsReviewed: Int,
    val category: Category? = null,
    val durationSeconds: Int? = null
)

data class ReviewRequest(
    val wordId: Long,
    val difficulty: ReviewDifficulty
)

data class DailyGoalRequest(
    val dailyGoal: Int
)

data class DailyActivityDto(
    val date: String,
    val cardsReviewed: Int
)

data class CategoryProgressDto(
    val totalWords: Int,
    val mastered: Int,
    val learning: Int
)

data class UserStatsDto(
    val currentStreak: Int,
    val longestStreak: Int,
    val wordsStudiedToday: Int,
    val dailyGoal: Int,
    val totalCardsReviewed: Long,
    val favoriteCount: Long,
    val wordsMastered: Long,
    val wordsLearning: Long,
    val dueCardsToday: Int,
    val hardMarkedCount: Long = 0,
    val goodMarkedCount: Long = 0,
    val easyMarkedCount: Long = 0,
    val last7Days: List<DailyActivityDto>,
    val categoryProgress: Map<String, CategoryProgressDto>?
)

data class WordSearchResultDto(
    val wordId: Long,
    val text: String,
    val englishText: String? = null,
    val category: String
)
