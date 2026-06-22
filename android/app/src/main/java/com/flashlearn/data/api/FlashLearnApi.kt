package com.flashlearn.data.api

import com.flashlearn.data.dto.AuthResponse
import com.flashlearn.data.dto.FavoriteRequest
import com.flashlearn.data.dto.FavoriteWordDto
import com.flashlearn.data.dto.FlashcardDto
import com.flashlearn.data.dto.DailyGoalRequest
import com.flashlearn.data.dto.LanguageUpdateRequest
import com.flashlearn.data.dto.ReviewRequest
import com.flashlearn.data.dto.StudySessionRequest
import com.flashlearn.data.dto.UpdateUserRequest
import com.flashlearn.data.dto.UserStatsDto
import com.flashlearn.data.dto.WordSearchResultDto
import com.flashlearn.data.dto.LoginRequest
import com.flashlearn.data.dto.RegisterRequest
import com.flashlearn.data.dto.UserResponse
import com.flashlearn.domain.model.Category
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.ReviewDifficulty
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FlashLearnApi {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/users/me")
    suspend fun getCurrentUser(): UserResponse

    @PUT("api/users/language")
    suspend fun updateLanguage(@Body request: LanguageUpdateRequest): UserResponse

    @PUT("api/users/me")
    suspend fun updateProfile(@Body request: UpdateUserRequest): UserResponse

    @GET("api/flashcards")
    suspend fun getFlashcards(
        @Query("from") from: Language,
        @Query("to") to: Language,
        @Query("category") category: Category,
        @Query("due") due: Boolean = true
    ): List<FlashcardDto>

    @GET("api/users/me/stats")
    suspend fun getStats(): UserStatsDto

    @POST("api/study/session")
    suspend fun recordSession(@Body request: StudySessionRequest): UserStatsDto

    @PUT("api/users/me/goal")
    suspend fun updateDailyGoal(@Body request: DailyGoalRequest): UserStatsDto

    @POST("api/study/review")
    suspend fun submitReview(@Body request: ReviewRequest)

    @GET("api/study/marked")
    suspend fun getMarkedWords(
        @Query("difficulty") difficulty: ReviewDifficulty,
        @Query("language") language: Language
    ): List<FavoriteWordDto>

    @GET("api/words/search")
    suspend fun searchWords(
        @Query("q") query: String,
        @Query("language") language: Language
    ): List<WordSearchResultDto>

    @POST("api/favorites/add")
    suspend fun addFavorite(@Body request: FavoriteRequest)

    @POST("api/favorites/remove")
    suspend fun removeFavorite(@Body request: FavoriteRequest)

    @GET("api/favorites/user/{userId}")
    suspend fun getUserFavorites(
        @Path("userId") userId: Long,
        @Query("language") language: Language
    ): List<FavoriteWordDto>
}
