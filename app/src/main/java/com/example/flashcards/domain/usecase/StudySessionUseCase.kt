package com.example.flashcards.domain.usecase

import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.domain.repository.StudyRepository
import com.example.flashcards.util.AppResult
import javax.inject.Inject

class StudySessionUseCase @Inject constructor(
    private val studyRepository: StudyRepository,
    private val flashcardRepository: FlashcardRepository,
    private val groupRepository: FlashcardGroupRepository
) {
    /** Start a new session and return its id */
    suspend fun startSession(groupId: Long): AppResult<Long> =
        AppResult.ofSuspend { studyRepository.startSession(groupId) }

    /** Record the result of answering one card */
    suspend fun recordAnswer(result: AnswerResult): AppResult<Unit> =
        AppResult.ofSuspend { studyRepository.saveAnswerResult(result) }

    /** Finish the session and persist aggregate stats */
    suspend fun finishSession(
        sessionId: Long,
        groupId: Long,
        results: List<AnswerResult>
    ): AppResult<Unit> = AppResult.ofSuspend {
        val total = results.size
        val correct = results.count { it.isCorrect }
        val avgScore = if (total > 0) results.sumOf { it.score }.toFloat() / total else 0f

        studyRepository.completeSession(sessionId, total, correct, avgScore)
        groupRepository.updateLastStudied(groupId)
    }

    suspend fun getFlashcardsForGroup(groupId: Long) =
        flashcardRepository.getByGroup(groupId).shuffled()

    suspend fun getFlashcardsForGroups(groupIds: List<Long>) =
        groupIds.flatMap { groupId ->
            flashcardRepository.getByGroup(groupId)
        }.shuffled()

    suspend fun finishSessionForGroups(
        sessionId: Long,
        groupIds: List<Long>,
        results: List<AnswerResult>
    ): AppResult<Unit> = AppResult.ofSuspend {
        val total = results.size
        val correct = results.count { it.isCorrect }
        val avgScore = if (total > 0) results.sumOf { it.score }.toFloat() / total else 0f

        studyRepository.completeSession(sessionId, total, correct, avgScore)
        groupIds.forEach { groupRepository.updateLastStudied(it) }
    }
}
