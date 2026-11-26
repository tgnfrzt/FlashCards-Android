package com.example.flashcards.domain.repository

import com.example.flashcards.domain.model.Flashcard
import kotlinx.coroutines.flow.Flow

interface FlashcardRepository {
    fun observeByGroup(groupId: Long): Flow<List<Flashcard>>
    suspend fun getByGroup(groupId: Long): List<Flashcard>
    suspend fun getById(id: Long): Flashcard?
    suspend fun add(flashcard: Flashcard): Long
    suspend fun addAll(flashcards: List<Flashcard>)
    suspend fun update(flashcard: Flashcard)
    suspend fun delete(id: Long)
    suspend fun deleteAllInGroup(groupId: Long)
    suspend fun countInGroup(groupId: Long): Int

    fun observeIncorrectCards(): Flow<List<Flashcard>>
    suspend fun getIncorrectCards(): List<Flashcard>
    suspend fun getUnsolvedCardsForGroups(groupIds: List<Long>): List<Flashcard>
    suspend fun getAllUnsolvedCards(): List<Flashcard>
    suspend fun getAllCards(): List<Flashcard>
    suspend fun updateCardStatus(cardId: Long, status: String, lastScore: Int? = null)
    suspend fun resetGroupStatus(groupId: Long)
    suspend fun resetAllStatus()

    fun observeTotalCardCount(): Flow<Int>
    fun observeCorrectCardCount(): Flow<Int>
    fun observeIncorrectCardCount(): Flow<Int>
    fun observeUnsolvedCardCount(): Flow<Int>
}
