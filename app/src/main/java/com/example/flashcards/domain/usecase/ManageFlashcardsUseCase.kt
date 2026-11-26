package com.example.flashcards.domain.usecase

import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.util.AppResult
import javax.inject.Inject

/**
 * Handles manual CRUD operations on individual flashcards.
 */
class ManageFlashcardsUseCase @Inject constructor(
    private val flashcardRepository: FlashcardRepository
) {
    suspend fun addCard(groupId: Long, question: String, answer: String): AppResult<Long> =
        AppResult.ofSuspend {
            flashcardRepository.add(
                Flashcard(
                    groupId = groupId,
                    question = question.trim(),
                    answer = answer.trim()
                )
            )
        }

    suspend fun updateCard(flashcard: Flashcard): AppResult<Unit> =
        AppResult.ofSuspend {
            flashcardRepository.update(flashcard.copy(
                question = flashcard.question.trim(),
                answer = flashcard.answer.trim()
            ))
        }

    suspend fun deleteCard(id: Long): AppResult<Unit> =
        AppResult.ofSuspend { flashcardRepository.delete(id) }
}
