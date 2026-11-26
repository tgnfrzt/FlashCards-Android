package com.example.flashcards.domain.model

data class AnswerResult(
    val id: Long = 0,
    val sessionId: Long,
    val flashcardId: Long,
    val userAnswer: String,
    val score: Int,         // 0–100
    val isCorrect: Boolean,
    val feedback: String?,
    val answeredAt: Long = System.currentTimeMillis()
) {
    val scoreCategory: ScoreCategory get() = ScoreCategory.fromScore(score)
}

enum class ScoreCategory(val label: String, val range: IntRange) {
    CORRECT("Corect", 90..100),
    MOSTLY_CORRECT("Aproape corect", 70..89),
    PARTIAL("Parțial corect", 40..69),
    INCORRECT("Greșit", 0..39);

    companion object {
        fun fromScore(score: Int): ScoreCategory = when (score) {
            in 90..100 -> CORRECT
            in 70..89  -> MOSTLY_CORRECT
            in 40..69  -> PARTIAL
            else       -> INCORRECT
        }
    }
}
