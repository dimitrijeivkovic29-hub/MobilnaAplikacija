package com.flashlearn.data.dto

import com.flashlearn.domain.model.Language

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val usernameOrEmail: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val selectedLanguage: Language?
)

data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val selectedLanguage: Language?,
    val createdAt: String?,
    val favoriteCount: Long
)

data class LanguageUpdateRequest(
    val language: Language
)

data class UpdateUserRequest(
    val username: String,
    val email: String,
    val newPassword: String? = null,
    val language: Language
)

data class FavoriteRequest(
    val wordId: Long
)

data class FlashcardDto(
    val wordId: Long,
    val frontText: String,
    val backText: String,
    val category: String,
    val masteryLevel: String? = null
)

data class FavoriteWordDto(
    val wordId: Long,
    val text: String,
    val englishText: String? = null,
    val category: String
)

data class ErrorResponse(
    val message: String?
)
