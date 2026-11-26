package com.example.flashcards.domain.model

data class FlashcardGroup(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val lastStudiedAt: Long? = null,
    val sourceFileName: String? = null,
    // Derived / aggregated — populated by repository
    val cardCount: Int = 0,
    val averageScore: Float? = null,
    val completedSessionCount: Int = 0
)
