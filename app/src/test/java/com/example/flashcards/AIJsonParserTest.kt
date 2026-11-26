package com.example.flashcards

import com.example.flashcards.data.ai.impl.AIJsonParser
import org.junit.Assert.*
import org.junit.Test

class AIJsonParserTest {

    // ── Flashcard parsing ─────────────────────────────────────────────────────

    @Test
    fun `parseFlashcards returns cards from valid json`() {
        val json = """{"cards":[{"question":"Ce este fotosinteza?","answer":"Conversia luminii în energie."}]}"""
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
        assertEquals("Ce este fotosinteza?", cards[0].question)
        assertEquals("Conversia luminii în energie.", cards[0].answer)
    }

    @Test
    fun `parseFlashcards handles multiple cards`() {
        val json = """{"cards":[
            {"question":"Q1","answer":"A1"},
            {"question":"Q2","answer":"A2"},
            {"question":"Q3","answer":"A3"}
        ]}"""
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(3, cards.size)
    }

    @Test
    fun `parseFlashcards strips markdown fences`() {
        val json = "```json\n{\"cards\":[{\"question\":\"Q\",\"answer\":\"A\"}]}\n```"
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
        assertEquals("Q", cards[0].question)
    }

    @Test
    fun `parseFlashcards strips leading prose`() {
        val json = "Sure! Here are the flashcards:\n{\"cards\":[{\"question\":\"Q\",\"answer\":\"A\"}]}"
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
    }

    @Test
    fun `parseFlashcards filters cards with blank fields`() {
        val json = """{"cards":[
            {"question":"","answer":"A1"},
            {"question":"Q2","answer":""},
            {"question":"Q3","answer":"A3"}
        ]}"""
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
        assertEquals("Q3", cards[0].question)
    }

    @Test(expected = IllegalStateException::class)
    fun `parseFlashcards throws on completely invalid json`() {
        AIJsonParser.parseFlashcards("this is not json at all")
    }

    @Test
    fun `parseFlashcards returns empty list for empty cards array`() {
        val json = """{"cards":[]}"""
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(0, cards.size)
    }

    // ── Evaluation parsing ────────────────────────────────────────────────────

    @Test
    fun `parseEvaluation returns correct result`() {
        val json = """{"score":87,"correct":true,"feedback":"Good answer!"}"""
        val result = AIJsonParser.parseEvaluation(json)
        assertEquals(87, result.score)
        assertTrue(result.correct)
        assertEquals("Good answer!", result.feedback)
    }

    @Test
    fun `parseEvaluation clamps score above 100`() {
        val json = """{"score":150,"correct":true,"feedback":"Too high"}"""
        val result = AIJsonParser.parseEvaluation(json)
        assertEquals(100, result.score)
    }

    @Test
    fun `parseEvaluation clamps score below 0`() {
        val json = """{"score":-10,"correct":false,"feedback":"Too low"}"""
        val result = AIJsonParser.parseEvaluation(json)
        assertEquals(0, result.score)
    }

    @Test
    fun `parseEvaluation handles markdown fences`() {
        val json = "```\n{\"score\":75,\"correct\":true,\"feedback\":\"OK\"}\n```"
        val result = AIJsonParser.parseEvaluation(json)
        assertEquals(75, result.score)
    }

    @Test(expected = IllegalStateException::class)
    fun `parseEvaluation throws on invalid json`() {
        AIJsonParser.parseEvaluation("not json")
    }
}
