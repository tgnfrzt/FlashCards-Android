package com.example.flashcards.domain.usecase

import com.example.flashcards.data.local.database.dao.FlashcardDao
import com.example.flashcards.data.local.database.dao.StudySessionDao
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Returns a live flow of all flashcard groups enriched with card count and average score.
 * Queries the DB for derived stats to avoid stale denormalised data.
 */
class GetGroupsWithStatsUseCase @Inject constructor(
    private val groupRepository: FlashcardGroupRepository,
    private val flashcardDao: FlashcardDao,
    private val sessionDao: StudySessionDao
) {
    operator fun invoke(): Flow<List<FlashcardGroup>> =
        groupRepository.observeAll().map { groups ->
            groups.map { group ->
                group.copy(
                    cardCount = flashcardDao.countInGroup(group.id),
                    averageScore = sessionDao.getAverageScoreForGroup(group.id),
                    completedSessionCount = sessionDao.countCompletedForGroup(group.id)
                )
            }
        }
}
