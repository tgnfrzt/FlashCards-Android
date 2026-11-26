package com.example.flashcards.domain.repository

import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.model.StudySession
import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    suspend fun startSession(groupId: Long): Long
    suspend fun saveAnswerResult(result: AnswerResult)
    suspend fun completeSession(
        sessionId: Long,
        totalQuestions: Int,
        correctAnswers: Int,
        averageScore: Float
    )
    suspend fun getSession(sessionId: Long): StudySession?
    suspend fun getResultsForSession(sessionId: Long): List<AnswerResult>
    fun observeSessionsForGroup(groupId: Long): Flow<List<StudySession>>
    suspend fun getSessionsForGroup(groupId: Long): List<StudySession>
    suspend fun getAverageScoreForGroup(groupId: Long): Float?
}
