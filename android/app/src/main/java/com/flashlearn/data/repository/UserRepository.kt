package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.data.dto.LanguageUpdateRequest
import com.flashlearn.data.dto.UpdateUserRequest
import com.flashlearn.domain.model.Language
import com.flashlearn.domain.model.User

class UserRepository(
    private val api: FlashLearnApi
) {

    suspend fun getCurrentUser(): User {
        return api.getCurrentUser().toDomain()
    }

    suspend fun updateLanguage(language: Language): User {
        return api.updateLanguage(LanguageUpdateRequest(language)).toDomain()
    }

    suspend fun updateProfile(
        username: String,
        email: String,
        language: Language,
        newPassword: String? = null
    ): User {
        return api.updateProfile(
            UpdateUserRequest(
                username = username,
                email = email,
                newPassword = newPassword?.takeIf { it.isNotBlank() },
                language = language
            )
        ).toDomain()
    }
}
