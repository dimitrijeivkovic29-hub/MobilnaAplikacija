package com.flashlearn.domain.model

data class User(
    val id: Long,
    val username: String,
    val email: String,
    val selectedLanguage: Language?,
    val favoriteCount: Long = 0
)
