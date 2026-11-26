package com.example.flashcards.data.ai.impl

import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.data.ai.model.GeneratedFlashcardsResponse
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

/**
 * Centralised, defensive JSON parser for all AI responses.
 * Tries multiple strategies to extract valid JSON from potentially messy AI output.
 */
internal object AIJsonParser {

    private val gson = Gson()

    fun parseFlashcards(raw: String): List<GeneratedFlashcard> {
        val cleaned = extractJson(raw)
        return try {
            val response = gson.fromJson(cleaned, GeneratedFlashcardsResponse::class.java)
            response?.cards
                ?.filter { it.question.isNotBlank() && it.answer.isNotBlank() }
                ?: emptyList()
        } catch (e: JsonSyntaxException) {
            throw IllegalStateException("Răspunsul AI nu este JSON valid: ${e.message}")
        } catch (e: Exception) {
            throw IllegalStateException("Nu s-a putut parsa răspunsul AI: ${e.message}")
        }
    }

    fun parseEvaluation(raw: String): EvaluationResult {
        val cleaned = extractJson(raw)
        return try {
            val result = gson.fromJson(cleaned, EvaluationResult::class.java)
                ?: throw IllegalStateException("Răspuns AI gol")
            // Clamp score to valid range
            result.copy(score = result.score.coerceIn(0, 100))
        } catch (e: JsonSyntaxException) {
            throw IllegalStateException("Evaluarea AI nu este JSON valid: ${e.message}")
        } catch (e: Exception) {
            throw IllegalStateException("Nu s-a putut parsa evaluarea AI: ${e.message}")
        }
    }

    /**
     * Strips markdown fences and extracts the first JSON object/array from the string.
     */
    private fun extractJson(raw: String): String {
        var text = raw.trim()
        // Strip ```json ... ``` markdown fences
        text = text.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        // Find first { or [ and last matching } or ]
        val start = text.indexOfFirst { it == '{' || it == '[' }
        val end = text.indexOfLast { it == '}' || it == ']' }
        if (start == -1 || end == -1 || end < start) return text
        return text.substring(start, end + 1)
    }
}
