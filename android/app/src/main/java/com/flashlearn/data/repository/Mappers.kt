package com.flashlearn.data.repository

import com.flashlearn.data.dto.FlashcardDto
import com.flashlearn.data.dto.UserResponse
import com.flashlearn.data.dto.FavoriteWordDto
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.Flashcard
import com.flashlearn.domain.model.FavoriteWord
import com.flashlearn.domain.model.User

fun UserResponse.toDomain(): User = User(
    id = id,
    username = username,
    email = email,
    selectedLanguage = selectedLanguage,
    favoriteCount = favoriteCount
)

fun FlashcardDto.toDomain(): Flashcard = Flashcard(
    wordId = wordId,
    frontText = frontText,
    backText = backText,
    category = Category.valueOf(category),
    masteryLevel = masteryLevel ?: "NEW"
)

fun com.flashlearn.data.dto.UserStatsDto.toDomain(): com.flashlearn.domain.model.UserStats =
    com.flashlearn.domain.model.UserStats(
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        wordsStudiedToday = wordsStudiedToday,
        dailyGoal = dailyGoal,
        totalCardsReviewed = totalCardsReviewed,
        favoriteCount = favoriteCount,
        wordsMastered = wordsMastered,
        wordsLearning = wordsLearning,
        dueCardsToday = dueCardsToday,
        hardMarkedCount = hardMarkedCount,
        goodMarkedCount = goodMarkedCount,
        easyMarkedCount = easyMarkedCount,
        last7Days = last7Days.map {
            com.flashlearn.domain.model.DailyActivity(
                dateLabel = it.date,
                cardsReviewed = it.cardsReviewed
            )
        },
        categoryProgress = categoryProgress?.mapKeys { Category.valueOf(it.key) }
            ?.mapValues {
                com.flashlearn.domain.model.CategoryProgress(
                    totalWords = it.value.totalWords,
                    mastered = it.value.mastered,
                    learning = it.value.learning
                )
            } ?: emptyMap()
    )

fun com.flashlearn.data.dto.WordSearchResultDto.toDomain(): FavoriteWord = toFavoriteWord()

fun FavoriteWordDto.toDomain(): FavoriteWord = toFavoriteWord()

private fun com.flashlearn.data.dto.WordSearchResultDto.toFavoriteWord(): FavoriteWord =
    FavoriteWord(
        wordId = wordId,
        text = text,
        englishText = englishText,
        category = Category.valueOf(category)
    )

private fun FavoriteWordDto.toFavoriteWord(): FavoriteWord =
    FavoriteWord(
        wordId = wordId,
        text = text,
        englishText = englishText,
        category = Category.valueOf(category)
    )
