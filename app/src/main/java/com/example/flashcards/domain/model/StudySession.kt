package com.example.flashcards.domain.model

data class StudySession(
    val id: Long = 0,
    val groupId: Long,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val averageScore: Float = 0f
) {
    val isCompleted: Boolean get() = completedAt != null
    val scorePercent: Float get() = if (totalQuestions > 0) (correctAnswers.toFloat() / totalQuestions) * 100f else 0f
}
