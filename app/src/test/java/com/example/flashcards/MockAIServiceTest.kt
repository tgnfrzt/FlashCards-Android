package com.example.flashcards

import com.example.flashcards.data.ai.impl.MockAIService
import com.example.flashcards.util.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class MockAIServiceTest {

    private val service = MockAIService()

    // ── Flashcard generation ──────────────────────────────────────────────────

    @Test
    fun `generateFlashcards returns non-empty list`() = runTest {
        val result = service.generateFlashcards("some study text")
        assertTrue(result.isSuccess)
        val cards = (result as AppResult.Success).data
        assertTrue(cards.isNotEmpty())
    }

    @Test
    fun `generateFlashcards returns cards with non-blank question and answer`() = runTest {
        val result = service.generateFlashcards("text")
        val cards = (result as AppResult.Success).data
        cards.forEach { card ->
            assertTrue("Question should not be blank", card.question.isNotBlank())
            assertTrue("Answer should not be blank", card.answer.isNotBlank())
        }
    }

    // ── Answer evaluation ─────────────────────────────────────────────────────

    @Test
    fun `evaluate blank answer returns score 0`() = runTest {
        val result = service.evaluate("Q", "Correct answer", "")
        assertTrue(result.isSuccess)
        val eval = (result as AppResult.Success).data
        assertEquals(0, eval.score)
        assertFalse(eval.correct)
    }

    @Test
    fun `evaluate identical answer returns high score`() = runTest {
        val answer = "Fotosinteza are loc în cloroplaste"
        val result = service.evaluate("Unde are loc fotosinteza?", answer, answer)
        assertTrue(result.isSuccess)
        val eval = (result as AppResult.Success).data
        assertTrue("Score should be >= 70 for identical answer, was ${eval.score}", eval.score >= 70)
    }

    @Test
    fun `evaluate totally wrong answer returns low score`() = runTest {
        val result = service.evaluate(
            question = "Ce este fotosinteza?",
            correctAnswer = "Fotosinteza este procesul prin care plantele convertesc lumina soarelui",
            userAnswer = "Nu știu"
        )
        assertTrue(result.isSuccess)
        val eval = (result as AppResult.Success).data
        // "Nu știu" shares no significant words with correct answer
        assertTrue("Score should be < 70 for wrong answer, was ${eval.score}", eval.score < 70)
    }

    @Test
    fun `evaluate returns non-blank feedback`() = runTest {
        val result = service.evaluate("Q", "A", "some answer")
        val eval = (result as AppResult.Success).data
        assertTrue(eval.feedback.isNotBlank())
    }

    @Test
    fun `evaluate score is in 0-100 range`() = runTest {
        val result = service.evaluate("Q", "A long answer with multiple words", "partial answer")
        val eval = (result as AppResult.Success).data
        assertTrue(eval.score in 0..100)
    }
}
