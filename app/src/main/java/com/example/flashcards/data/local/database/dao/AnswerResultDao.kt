package com.example.flashcards.data.local.database.dao

import androidx.room.*
import com.example.flashcards.data.local.database.entities.AnswerResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnswerResultDao {

    @Query("SELECT * FROM answer_results WHERE sessionId = :sessionId ORDER BY answeredAt ASC")
    suspend fun getBySession(sessionId: Long): List<AnswerResultEntity>

    @Query("SELECT * FROM answer_results WHERE sessionId = :sessionId ORDER BY answeredAt ASC")
    fun observeBySession(sessionId: Long): Flow<List<AnswerResultEntity>>

    @Query("SELECT * FROM answer_results WHERE flashcardId = :flashcardId ORDER BY answeredAt DESC")
    suspend fun getByFlashcard(flashcardId: Long): List<AnswerResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: AnswerResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<AnswerResultEntity>)

    @Query("SELECT AVG(score) FROM answer_results WHERE flashcardId = :flashcardId")
    suspend fun getAverageScoreForCard(flashcardId: Long): Float?

    @Query("SELECT COUNT(*) FROM answer_results WHERE sessionId = :sessionId AND isCorrect = 1")
    suspend fun countCorrectInSession(sessionId: Long): Int
}
