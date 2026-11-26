package com.example.flashcards.data.repository

import com.example.flashcards.data.local.database.dao.AnswerResultDao
import com.example.flashcards.data.local.database.dao.StudySessionDao
import com.example.flashcards.data.local.database.entities.AnswerResultEntity
import com.example.flashcards.data.local.database.entities.StudySessionEntity
import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.model.StudySession
import com.example.flashcards.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepositoryImpl @Inject constructor(
    private val sessionDao: StudySessionDao,
    private val answerResultDao: AnswerResultDao
) : StudyRepository {

    override suspend fun startSession(groupId: Long): Long =
        sessionDao.insert(StudySessionEntity(groupId = groupId))

    override suspend fun saveAnswerResult(result: AnswerResult) {
        answerResultDao.insert(result.toEntity())
    }

    override suspend fun completeSession(
        sessionId: Long,
        totalQuestions: Int,
        correctAnswers: Int,
        averageScore: Float
    ) {
        val session = sessionDao.getById(sessionId) ?: return
        sessionDao.update(
            session.copy(
                completedAt = System.currentTimeMillis(),
                totalQuestions = totalQuestions,
                correctAnswers = correctAnswers,
                averageScore = averageScore
            )
        )
    }

    override suspend fun getSession(sessionId: Long): StudySession? =
        sessionDao.getById(sessionId)?.toDomain()

    override suspend fun getResultsForSession(sessionId: Long): List<AnswerResult> =
        answerResultDao.getBySession(sessionId).map { it.toDomain() }

    override fun observeSessionsForGroup(groupId: Long): Flow<List<StudySession>> =
        sessionDao.observeByGroup(groupId).map { list -> list.map { it.toDomain() } }

    override suspend fun getSessionsForGroup(groupId: Long): List<StudySession> =
        sessionDao.getByGroup(groupId).map { it.toDomain() }

    override suspend fun getAverageScoreForGroup(groupId: Long): Float? =
        sessionDao.getAverageScoreForGroup(groupId)

    // ── Mapping ───────────────────────────────────────────────────────────────

    private fun StudySessionEntity.toDomain() = StudySession(
        id = id,
        groupId = groupId,
        startedAt = startedAt,
        completedAt = completedAt,
        totalQuestions = totalQuestions,
        correctAnswers = correctAnswers,
        averageScore = averageScore
    )

    private fun AnswerResultEntity.toDomain() = AnswerResult(
        id = id,
        sessionId = sessionId,
        flashcardId = flashcardId,
        userAnswer = userAnswer,
        score = score,
        isCorrect = isCorrect,
        feedback = feedback,
        answeredAt = answeredAt
    )

    private fun AnswerResult.toEntity() = AnswerResultEntity(
        id = id,
        sessionId = sessionId,
        flashcardId = flashcardId,
        userAnswer = userAnswer,
        score = score,
        isCorrect = isCorrect,
        feedback = feedback,
        answeredAt = answeredAt
    )
}
