package com.example.flashcards.domain.model

data class Flashcard(
    val id: Long = 0,
    val groupId: Long,
    val question: String,
    val answer: String,
    val createdAt: Long = System.currentTimeMillis(),
    val orderIndex: Int = 0,
    val status: String = "UNSOLVED",
    val lastScore: Int? = null,
    val incorrectCount: Int = 0,
    val hint: String? = null
)
