package com.example.flashcards.domain.usecase

import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.util.AppResult
import javax.inject.Inject

class SaveImportedFlashcardsUseCase @Inject constructor(
    private val groupRepository: FlashcardGroupRepository,
    private val flashcardRepository: FlashcardRepository
) {
    /**
     * Creates a new group and saves the (reviewed) list of cards.
     * @return the new group id
     */
    suspend operator fun invoke(
        groupName: String,
        cards: List<GeneratedFlashcard>,
        sourceFileName: String? = null
    ): AppResult<Long> = AppResult.ofSuspend {
        val groupId = groupRepository.create(
            name = groupName.ifBlank { "Grup nou" },
            sourceFileName = sourceFileName
        )
        val flashcards = cards.mapIndexed { index, card ->
            Flashcard(
                groupId = groupId,
                question = card.question.trim(),
                answer = card.answer.trim(),
                hint = card.hint?.trim()?.takeIf { it.isNotBlank() },
                orderIndex = index
            )
        }
        flashcardRepository.addAll(flashcards)
        groupId
    }
}
