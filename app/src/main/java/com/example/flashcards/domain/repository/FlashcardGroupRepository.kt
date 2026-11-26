package com.example.flashcards.domain.repository

import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.model.GroupStats
import kotlinx.coroutines.flow.Flow

interface FlashcardGroupRepository {
    fun observeAll(): Flow<List<FlashcardGroup>>
    suspend fun getById(id: Long): FlashcardGroup?
    suspend fun create(name: String, sourceFileName: String? = null): Long
    suspend fun rename(id: Long, newName: String)
    suspend fun delete(id: Long)
    suspend fun updateLastStudied(id: Long)
    suspend fun getStats(groupId: Long): GroupStats?
    fun observeStats(groupId: Long): Flow<GroupStats?>
}
