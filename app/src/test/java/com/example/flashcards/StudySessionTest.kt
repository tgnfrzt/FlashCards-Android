package com.example.flashcards

import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.model.ScoreCategory
import com.example.flashcards.domain.model.StudySession
import org.junit.Assert.*
import org.junit.Test

class StudySessionTest {

    @Test
    fun `session with no questions has zero scorePercent`() {
        val session = StudySession(groupId = 1, totalQuestions = 0, correctAnswers = 0, averageScore = 0f)
        assertEquals(0f, session.scorePercent, 0.01f)
    }

    @Test
    fun `session with all correct has 100 percent`() {
        val session = StudySession(groupId = 1, totalQuestions = 10, correctAnswers = 10, averageScore = 0f)
        assertEquals(100f, session.scorePercent, 0.01f)
    }

    @Test
    fun `session with half correct has 50 percent`() {
        val session = StudySession(groupId = 1, totalQuestions = 10, correctAnswers = 5, averageScore = 0f)
        assertEquals(50f, session.scorePercent, 0.01f)
    }

    @Test
    fun `session is not completed without completedAt`() {
        val session = StudySession(groupId = 1, completedAt = null)
        assertFalse(session.isCompleted)
    }

    @Test
    fun `session is completed with completedAt set`() {
        val session = StudySession(groupId = 1, completedAt = System.currentTimeMillis())
        assertTrue(session.isCompleted)
    }

    @Test
    fun `average score calculation from results`() {
        val results = listOf(
            makeResult(score = 80),
            makeResult(score = 60),
            makeResult(score = 100)
        )
        val avg = results.sumOf { it.score }.toFloat() / results.size
        assertEquals(80f, avg, 0.01f)
    }

    @Test
    fun `correct count from results`() {
        val results = listOf(
            makeResult(score = 95, isCorrect = true),
            makeResult(score = 75, isCorrect = true),
            makeResult(score = 30, isCorrect = false),
            makeResult(score = 50, isCorrect = false)
        )
        val correct = results.count { it.isCorrect }
        assertEquals(2, correct)
    }

    @Test
    fun `answer result scoreCategory matches score`() {
        val result = makeResult(score = 85)
        assertEquals(ScoreCategory.MOSTLY_CORRECT, result.scoreCategory)
    }

    private fun makeResult(score: Int, isCorrect: Boolean = score >= 70) = AnswerResult(
        sessionId = 1L,
        flashcardId = 1L,
        userAnswer = "test",
        score = score,
        isCorrect = isCorrect,
        feedback = null
    )
}
