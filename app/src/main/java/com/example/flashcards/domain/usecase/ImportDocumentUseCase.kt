package com.example.flashcards.domain.usecase

import android.net.Uri
import com.example.flashcards.data.ai.AIServiceFactory
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.data.document.DocumentParserFactory
import com.example.flashcards.data.preferences.AIPreferencesManager
import com.example.flashcards.util.AppResult
import com.example.flashcards.util.Constants
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Orchestrates the full import pipeline:
 * 1. Extract text from the document
 * 2. Optionally truncate if too large
 * 3. Send to AI for flashcard generation
 * 4. Return generated cards for user review
 *
 * Saving to the database is handled separately so the user can review/edit first.
 */
class ImportDocumentUseCase @Inject constructor(
    private val parserFactory: DocumentParserFactory,
    private val aiServiceFactory: AIServiceFactory,
    private val preferencesManager: AIPreferencesManager
) {
    data class ImportResult(
        val extractedText: String,
        val generatedCards: List<GeneratedFlashcard>,
        val wasTextTruncated: Boolean
    )

    suspend operator fun invoke(uri: Uri, fileName: String): AppResult<ImportResult> {
        // Step 1: Extract text
        val textResult = parserFactory.extractText(uri, fileName)
        if (textResult.isError) {
            return AppResult.Error(
                (textResult as AppResult.Error).message,
                textResult.cause
            )
        }
        val text = (textResult as AppResult.Success).data

        // Step 2 & 3: Get AI config and build generator
        return try {
            val config = preferencesManager.observeAIConfig().first()
            val generator = aiServiceFactory.createFlashcardGenerator(config)

            val chunks = splitIntoChunks(text, chunkSize = Constants.AI_MAX_TEXT_LENGTH)
            val allCards = mutableListOf<GeneratedFlashcard>()

            for (chunk in chunks) {
                val cardsResult = generator.generateFlashcards(chunk)
                if (cardsResult.isSuccess) {
                    allCards.addAll((cardsResult as AppResult.Success).data)
                } else if (chunks.size == 1) {
                    return AppResult.Error(
                        (cardsResult as AppResult.Error).message,
                        cardsResult.cause
                    )
                }
            }

            val deduplicated = allCards.distinctBy { it.question.trim().lowercase() }

            if (deduplicated.isEmpty()) {
                return AppResult.Error("AI-ul nu a putut extrage flashcarduri din document.")
            }

            AppResult.Success(
                ImportResult(
                    extractedText = text,
                    generatedCards = deduplicated,
                    wasTextTruncated = false
                )
            )
        } catch (e: Exception) {
            AppResult.Error(
                e.message ?: "A apărut o eroare la generarea flashcardurilor.",
                e
            )
        }
    }

    private fun splitIntoChunks(text: String, chunkSize: Int = 8000): List<String> {
        if (text.length <= chunkSize) return listOf(text)

        val chunks = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            var end = minOf(start + chunkSize, text.length)
            if (end < text.length) {
                val lastBreak = text.lastIndexOf("\n", end)
                if (lastBreak > start + chunkSize / 2) {
                    end = lastBreak + 1
                }
            }
            val chunk = text.substring(start, end).trim()
            if (chunk.isNotBlank()) {
                chunks.add(chunk)
            }
            start = end
        }
        return chunks
    }
}
