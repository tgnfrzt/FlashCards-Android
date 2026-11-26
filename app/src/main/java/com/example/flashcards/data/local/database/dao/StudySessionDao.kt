package com.example.flashcards.data.local.database.dao

import androidx.room.*
import com.example.flashcards.data.local.database.entities.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Query("SELECT * FROM study_sessions WHERE groupId = :groupId ORDER BY startedAt DESC")
    fun observeByGroup(groupId: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE groupId = :groupId ORDER BY startedAt DESC")
    suspend fun getByGroup(groupId: Long): List<StudySessionEntity>

    @Query("SELECT * FROM study_sessions ORDER BY startedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 20): List<StudySessionEntity>

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getById(id: Long): StudySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySessionEntity): Long

    @Update
    suspend fun update(session: StudySessionEntity)

    @Query("SELECT AVG(averageScore) FROM study_sessions WHERE groupId = :groupId AND completedAt IS NOT NULL")
    suspend fun getAverageScoreForGroup(groupId: Long): Float?

    @Query("SELECT COUNT(*) FROM study_sessions WHERE groupId = :groupId AND completedAt IS NOT NULL")
    suspend fun countCompletedForGroup(groupId: Long): Int

    @Query("""
        SELECT SUM(correctAnswers) * 1.0 / SUM(totalQuestions) * 100
        FROM study_sessions
        WHERE groupId = :groupId AND completedAt IS NOT NULL AND totalQuestions > 0
    """)
    suspend fun getCorrectPercentageForGroup(groupId: Long): Float?
}
