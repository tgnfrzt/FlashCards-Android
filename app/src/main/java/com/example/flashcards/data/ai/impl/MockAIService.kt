package com.example.flashcards.data.ai.impl

import com.example.flashcards.data.ai.AnswerEvaluator
import com.example.flashcards.data.ai.FlashcardGenerator
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.util.AppResult
import kotlinx.coroutines.delay

/**
 * Mock implementation that returns deterministic fake data.
 * Used for UI development, testing, and when no AI service is configured.
 */
class MockAIService : FlashcardGenerator, AnswerEvaluator {

    override suspend fun generateFlashcards(text: String): AppResult<List<GeneratedFlashcard>> {
        delay(1500) // Simulate network latency
        val cards = listOf(
            GeneratedFlashcard(
                question = "Ce este fotosinteza?",
                answer = "Fotosinteza este procesul prin care plantele convertesc energia luminii solare în energie chimică (glucoză), folosind dioxid de carbon și apă."
            ),
            GeneratedFlashcard(
                question = "Unde are loc fotosinteza?",
                answer = "Fotosinteza are loc în principal în cloroplaste, organite prezente în celulele vegetale care conțin clorofilă."
            ),
            GeneratedFlashcard(
                question = "Care este ecuația generală a fotosintezei?",
                answer = "6CO₂ + 6H₂O + energie luminoasă → C₆H₁₂O₆ + 6O₂"
            ),
            GeneratedFlashcard(
                question = "Ce este clorofila?",
                answer = "Clorofila este pigmentul verde din plante care absoarbe energia luminii și o folosește în procesul de fotosinteză."
            ),
            GeneratedFlashcard(
                question = "Ce sunt cloroplastele?",
                answer = "Cloroplastele sunt organite celulare din celulele plantelor și algelor, locul unde se desfășoară fotosinteza."
            )
        )
        return AppResult.Success(cards)
    }

    override suspend fun evaluate(
        question: String,
        correctAnswer: String,
        userAnswer: String
    ): AppResult<EvaluationResult> {
        delay(800)
        if (userAnswer.isBlank()) {
            return AppResult.Success(
                EvaluationResult(
                    score = 0,
                    correct = false,
                    feedback = "Nu ai introdus niciun răspuns."
                )
            )
        }
        // Simple heuristic for mock: check word overlap
        val correctWords = correctAnswer.lowercase().split(Regex("\\W+")).filter { it.length > 3 }.toSet()
        val userWords = userAnswer.lowercase().split(Regex("\\W+")).filter { it.length > 3 }.toSet()
        val overlap = correctWords.intersect(userWords)
        val score = if (correctWords.isEmpty()) 70
                    else ((overlap.size.toFloat() / correctWords.size) * 100).toInt().coerceIn(0, 100)
        return AppResult.Success(
            EvaluationResult(
                score = score,
                correct = score >= 70,
                feedback = when {
                    score >= 90 -> "Răspuns excelent! Ai identificat corect conceptele principale."
                    score >= 70 -> "Răspuns bun, ai surprins ideea principală."
                    score >= 40 -> "Răspuns parțial corect. Îți lipsesc câteva detalii importante."
                    else        -> "Răspuns incorect sau incomplet. Revizuiește materialul."
                }
            )
        )
    }
}
