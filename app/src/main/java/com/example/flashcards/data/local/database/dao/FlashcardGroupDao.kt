package com.example.flashcards.data.local.database.dao

import androidx.room.*
import com.example.flashcards.data.local.database.entities.FlashcardGroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardGroupDao {

    @Query("SELECT * FROM flashcard_groups ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FlashcardGroupEntity>>

    @Query("SELECT * FROM flashcard_groups WHERE id = :id")
    suspend fun getById(id: Long): FlashcardGroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: FlashcardGroupEntity): Long

    @Update
    suspend fun update(group: FlashcardGroupEntity)

    @Delete
    suspend fun delete(group: FlashcardGroupEntity)

    @Query("DELETE FROM flashcard_groups WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE flashcard_groups SET lastStudiedAt = :timestamp WHERE id = :id")
    suspend fun updateLastStudied(id: Long, timestamp: Long)

    @Query("SELECT COUNT(*) FROM flashcards WHERE groupId = :groupId")
    suspend fun countCards(groupId: Long): Int

    @Query("SELECT COUNT(*) FROM flashcard_groups")
    suspend fun countGroups(): Int
}
