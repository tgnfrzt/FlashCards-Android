package com.example.flashcards.data.ai

import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.util.AppResult

/**
 * Converts raw study-material text into a list of question/answer flashcards.
 * The implementation is responsible for calling an AI service and parsing the response.
 * The rest of the application depends only on this interface.
 */
interface FlashcardGenerator {
    /**
     * @param text Raw text extracted from a study document.
     * @return [AppResult.Success] with generated cards, or [AppResult.Error] with a user-friendly message.
     */
    suspend fun generateFlashcards(text: String): AppResult<List<GeneratedFlashcard>>
}
