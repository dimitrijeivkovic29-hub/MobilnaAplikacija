package com.flashlearn.domain.model

data class UserStats(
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
    val last7Days: List<DailyActivity>,
    val categoryProgress: Map<Category, CategoryProgress>
)

data class DailyActivity(
    val dateLabel: String,
    val cardsReviewed: Int
)

data class CategoryProgress(
    val totalWords: Int,
    val mastered: Int,
    val learning: Int
)
