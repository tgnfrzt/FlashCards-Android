package com.example.flashcards

import com.example.flashcards.data.ai.impl.AIJsonParser
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for the DOCX XML parsing logic.
 * Since DocxParser requires an Android Context, we extract the XML parsing
 * logic directly here by testing the regex patterns it uses.
 */
class DocxXmlParsingTest {

    @Test
    fun `xml entity decoding works`() {
        val input = "photosynthesis &amp; light &lt;energy&gt;"
        val decoded = input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
        assertEquals("photosynthesis & light <energy>", decoded)
    }

    @Test
    fun `xml tag stripping removes tags`() {
        val xml = "<w:p><w:r><w:t>Hello World</w:t></w:r></w:p>"
        val stripped = xml.replace(Regex("<[^>]+>"), "")
        assertEquals("Hello World", stripped)
    }

    @Test
    fun `multiple blank lines collapse to two`() {
        val text = "Line 1\n\n\n\n\nLine 2"
        val collapsed = text.replace(Regex("\n{3,}"), "\n\n")
        assertEquals("Line 1\n\nLine 2", collapsed)
    }

    @Test
    fun `paragraph boundaries are preserved`() {
        val xml = "<w:p><w:t>First paragraph</w:t></w:p><w:p><w:t>Second paragraph</w:t></w:p>"
        val withBreaks = xml.replace(Regex("<w:p[ >]"), "\n<w:p ").replace("</w:p>", "\n")
        val stripped = withBreaks.replace(Regex("<[^>]+>"), "")
        assertTrue(stripped.contains("First paragraph"))
        assertTrue(stripped.contains("Second paragraph"))
    }
}

/**
 * Tests for AI JSON parsing — edge cases that could come from real AI outputs.
 */
class AIOutputEdgeCasesTest {

    @Test
    fun `json with extra whitespace is parsed correctly`() {
        val json = """
            {
                "cards" : [
                    {
                        "question" : "What is X?",
                        "answer"   : "X is Y."
                    }
                ]
            }
        """
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
        assertEquals("What is X?", cards[0].question)
    }

    @Test
    fun `json embedded in explanation text is extracted`() {
        val response = "Here are the flashcards as requested:\n\n" +
            "{\"cards\":[{\"question\":\"Q1\",\"answer\":\"A1\"}]}\n\n" +
            "I hope these are helpful!"
        val cards = AIJsonParser.parseFlashcards(response)
        assertEquals(1, cards.size)
    }

    @Test
    fun `evaluation json with trailing text is parsed`() {
        val response = "{\"score\":85,\"correct\":true,\"feedback\":\"Good.\"} (end)"
        val result = AIJsonParser.parseEvaluation(response)
        assertEquals(85, result.score)
    }

    @Test
    fun `cards with unicode characters are preserved`() {
        val json = """{"cards":[{"question":"Ce este ATP?","answer":"Adenozin trifosfat — molecula energetică a celulei."}]}"""
        val cards = AIJsonParser.parseFlashcards(json)
        assertEquals(1, cards.size)
        assertTrue(cards[0].answer.contains("trifosfat"))
    }

    @Test
    fun `parseFlashcards handles 20 cards without issue`() {
        val cards = (1..20).map { i -> """{"question":"Q$i","answer":"A$i"}""" }
        val json = """{"cards":[${cards.joinToString(",")}]}"""
        val parsed = AIJsonParser.parseFlashcards(json)
        assertEquals(20, parsed.size)
    }
}
