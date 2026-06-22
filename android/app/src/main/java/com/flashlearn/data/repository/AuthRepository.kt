package com.flashlearn.data.repository

import com.flashlearn.data.api.FlashLearnApi
import com.flashlearn.data.dto.LoginRequest
import com.flashlearn.data.dto.RegisterRequest
import com.flashlearn.data.local.TokenDataStore
import com.flashlearn.domain.model.User

class AuthRepository(
    private val api: FlashLearnApi,
    private val tokenDataStore: TokenDataStore
) {

    suspend fun register(username: String, email: String, password: String): User {
        val response = api.register(RegisterRequest(username, email, password))
        tokenDataStore.saveSession(response.token, response.userId, response.username)
        return User(
            id = response.userId,
            username = response.username,
            email = email,
            selectedLanguage = response.selectedLanguage
        )
    }

    suspend fun login(usernameOrEmail: String, password: String): User {
        val response = api.login(LoginRequest(usernameOrEmail, password))
        tokenDataStore.saveSession(response.token, response.userId, response.username)
        return User(
            id = response.userId,
            username = response.username,
            email = usernameOrEmail,
            selectedLanguage = response.selectedLanguage
        )
    }

    suspend fun hasToken(): Boolean = !tokenDataStore.getToken().isNullOrBlank()

    suspend fun logout() {
        tokenDataStore.clear()
    }
}
