package com.example.flashcards

import com.example.flashcards.data.ai.impl.LocalAnswerEvaluator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class LocalAnswerEvaluatorTest {

    private val evaluator = LocalAnswerEvaluator()

    @Test
    fun `exact match scores 100 percent`() = runTest {
        val result = evaluator.evaluate(
            question = "Ce este fotosinteza?",
            correctAnswer = "Fotosinteza este procesul prin care plantele produc oxigen.",
            userAnswer = "Fotosinteza este procesul prin care plantele produc oxigen."
        )
        assertTrue(result.isSuccess)
        val eval = result.getOrNull()
        assertNotNull(eval)
        assertEquals(100, eval!!.score)
        assertTrue(eval.correct)
    }

    @Test
    fun `case diacritics and punctuation ignored in match`() = runTest {
        val result = evaluator.evaluate(
            question = "Ce este fotosinteza?",
            correctAnswer = "Fotosinteza este procesul prin care plantele produc oxigen.",
            userAnswer = "fotosinteza este procesul prin care plantele produc oxigen"
        )
        assertTrue(result.isSuccess)
        val eval = result.getOrNull()
        assertNotNull(eval)
        assertEquals(100, eval!!.score)
        assertTrue(eval.correct)
    }

    @Test
    fun `semantic key terms match scores high`() = runTest {
        val result = evaluator.evaluate(
            question = "Ce este mitocondria?",
            correctAnswer = "Mitocondria este organitul celular responsabil cu producerea de energie ATP.",
            userAnswer = "organit celular care produce energie ATP"
        )
        assertTrue(result.isSuccess)
        val eval = result.getOrNull()
        assertNotNull(eval)
        assertTrue(eval!!.score >= 65)
        assertTrue(eval.correct)
    }

    @Test
    fun `incorrect answer scores low`() = runTest {
        val result = evaluator.evaluate(
            question = "Ce este fotosinteza?",
            correctAnswer = "Procesul de producere a glucozei si oxigenului in plante.",
            userAnswer = "Miscare de rotatie a Pamantului in jurul Soarelui."
        )
        assertTrue(result.isSuccess)
        val eval = result.getOrNull()
        assertNotNull(eval)
        assertTrue(eval!!.score < 40)
        assertFalse(eval.correct)
    }
}
