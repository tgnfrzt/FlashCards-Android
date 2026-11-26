package com.example.flashcards.data.ai

import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.util.AppResult

/**
 * Semantically compares a student's answer with the official answer for a given question.
 * Returns a structured score and feedback rather than doing simple string comparison.
 */
interface AnswerEvaluator {
    /**
     * @param question     The original question shown to the user.
     * @param correctAnswer The official/expected answer stored on the flashcard.
     * @param userAnswer   The text typed by the user.
     */
    suspend fun evaluate(
        question: String,
        correctAnswer: String,
        userAnswer: String
    ): AppResult<EvaluationResult>
}
