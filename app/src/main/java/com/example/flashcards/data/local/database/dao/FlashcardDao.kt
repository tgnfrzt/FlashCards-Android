package com.example.flashcards.data.local.database.dao

import androidx.room.*
import com.example.flashcards.data.local.database.entities.FlashcardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {

    @Query("SELECT * FROM flashcards WHERE groupId = :groupId ORDER BY orderIndex ASC, createdAt ASC")
    fun observeByGroup(groupId: Long): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE groupId = :groupId ORDER BY orderIndex ASC, createdAt ASC")
    suspend fun getByGroup(groupId: Long): List<FlashcardEntity>

    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getById(id: Long): FlashcardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(flashcard: FlashcardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(flashcards: List<FlashcardEntity>)

    @Update
    suspend fun update(flashcard: FlashcardEntity)

    @Delete
    suspend fun delete(flashcard: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM flashcards WHERE groupId = :groupId")
    suspend fun deleteAllInGroup(groupId: Long)

    @Query("SELECT COUNT(*) FROM flashcards WHERE groupId = :groupId")
    suspend fun countInGroup(groupId: Long): Int

    @Query("UPDATE flashcards SET groupId = :targetGroupId WHERE groupId = :sourceGroupId")
    suspend fun mergeGroups(sourceGroupId: Long, targetGroupId: Long)

    @Query("SELECT * FROM flashcards WHERE status = 'INCORRECT' ORDER BY createdAt DESC")
    fun observeIncorrectCards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE status = 'INCORRECT' ORDER BY createdAt DESC")
    suspend fun getIncorrectCards(): List<FlashcardEntity>

    @Query("SELECT * FROM flashcards WHERE groupId IN (:groupIds) AND status != 'CORRECT' ORDER BY orderIndex ASC")
    suspend fun getUnsolvedCardsForGroups(groupIds: List<Long>): List<FlashcardEntity>

    @Query("SELECT * FROM flashcards WHERE status != 'CORRECT' ORDER BY orderIndex ASC")
    suspend fun getAllUnsolvedCards(): List<FlashcardEntity>

    @Query("SELECT * FROM flashcards ORDER BY orderIndex ASC, createdAt ASC")
    suspend fun getAllCards(): List<FlashcardEntity>

    @Query("UPDATE flashcards SET status = :status, lastScore = :lastScore, incorrectCount = CASE WHEN :status = 'INCORRECT' THEN incorrectCount + 1 ELSE incorrectCount END WHERE id = :cardId")
    suspend fun updateCardStatus(cardId: Long, status: String, lastScore: Int? = null)

    @Query("UPDATE flashcards SET status = 'UNSOLVED', lastScore = NULL, incorrectCount = 0 WHERE groupId = :groupId")
    suspend fun resetGroupStatus(groupId: Long)

    @Query("UPDATE flashcards SET status = 'UNSOLVED', lastScore = NULL, incorrectCount = 0")
    suspend fun resetAllStatus()

    @Query("SELECT COUNT(*) FROM flashcards")
    fun observeTotalCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flashcards WHERE status = 'CORRECT'")
    fun observeCorrectCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flashcards WHERE status = 'INCORRECT'")
    fun observeIncorrectCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flashcards WHERE status = 'UNSOLVED'")
    fun observeUnsolvedCardCount(): Flow<Int>
}
