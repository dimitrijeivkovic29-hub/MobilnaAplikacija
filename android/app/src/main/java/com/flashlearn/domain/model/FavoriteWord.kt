package com.flashlearn.domain.model

data class FavoriteWord(
    val wordId: Long,
    val text: String,
    val englishText: String? = null,
    val category: Category
)
