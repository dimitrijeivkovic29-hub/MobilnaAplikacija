package com.flashlearn.domain.model

enum class Category {
    FOOD,
    TRAVEL,
    ANIMALS,
    DAILY_LIFE,
    BUSINESS;

    val displayName: String
        get() = name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}
