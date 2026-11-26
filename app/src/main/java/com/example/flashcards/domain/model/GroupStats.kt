package com.example.flashcards.domain.model

data class GroupStats(
    val groupId: Long,
    val groupName: String,
    val totalCards: Int,
    val sessionsCompleted: Int,
    val averageScore: Float?,
    val lastStudiedAt: Long?
) {
    val hasBeenStudied: Boolean get() = sessionsCompleted > 0
    val displayScore: String get() = averageScore?.let { "%.0f%%".format(it) } ?: "—"
}
