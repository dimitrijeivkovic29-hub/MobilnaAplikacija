package com.flashlearn.domain.model

enum class Language {
    EN,
    SR,
    ES,
    DE,
    FR;

    val displayName: String
        get() = when (this) {
            EN -> "English"
            SR -> "Serbian"
            ES -> "Spanish"
            DE -> "German"
            FR -> "French"
        }
}
