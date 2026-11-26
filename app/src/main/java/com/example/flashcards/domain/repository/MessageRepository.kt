package com.example.flashcards.domain.repository

import com.example.flashcards.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun observeAll(): Flow<List<Message>>
    fun observeUnread(): Flow<List<Message>>
    fun observeUnreadCount(): Flow<Int>
    suspend fun save(message: Message)
    suspend fun markAsRead(id: String)
    suspend fun markAllAsRead()
    suspend fun delete(id: String)
}
