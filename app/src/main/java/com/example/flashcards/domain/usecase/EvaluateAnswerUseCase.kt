package com.example.flashcards.domain.usecase

import com.example.flashcards.data.ai.AIServiceFactory
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.data.preferences.AIPreferencesManager
import com.example.flashcards.util.AppResult
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class EvaluateAnswerUseCase @Inject constructor(
    private val aiServiceFactory: AIServiceFactory,
    private val preferencesManager: AIPreferencesManager
) {
    suspend operator fun invoke(
        question: String,
        correctAnswer: String,
        userAnswer: String
    ): AppResult<EvaluationResult> {
        if (userAnswer.isBlank()) {
            return AppResult.Success(
                EvaluationResult(score = 0, correct = false, feedback = "Nu ai introdus niciun răspuns.")
            )
        }
        return try {
            val config = preferencesManager.observeAIConfig().first()
            val evaluator = aiServiceFactory.createAnswerEvaluator(config)
            evaluator.evaluate(question, correctAnswer, userAnswer)
        } catch (e: Exception) {
            AppResult.Error(
                e.message ?: "A apărut o eroare la evaluarea răspunsului.",
                e
            )
        }
    }
}
