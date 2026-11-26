package com.example.flashcards.data

import com.example.flashcards.data.ai.model.GeneratedFlashcard
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Temporary in-memory holder for the AI-generated cards pending user review.
 * Exists only between the Import screen and the Review screen — cleared after save.
 * This avoids encoding potentially large card lists into navigation args.
 */
@Singleton
class ImportStateHolder @Inject constructor() {
    var pendingCards: List<GeneratedFlashcard> = emptyList()
    var suggestedGroupName: String = ""
    var wasTextTruncated: Boolean = false

    fun set(cards: List<GeneratedFlashcard>, groupName: String, truncated: Boolean) {
        pendingCards = cards
        suggestedGroupName = groupName
        wasTextTruncated = truncated
    }

    fun clear() {
        pendingCards = emptyList()
        suggestedGroupName = ""
        wasTextTruncated = false
    }
}
