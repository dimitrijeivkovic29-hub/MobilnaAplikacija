package com.flashlearn.domain.model

data class Flashcard(
    val wordId: Long,
    val frontText: String,
    val backText: String,
    val category: Category,
    val masteryLevel: String = "NEW"
)
