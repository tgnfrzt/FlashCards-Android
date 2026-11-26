package com.example.flashcards.data.repository

import com.example.flashcards.data.local.database.dao.MessageDao
import com.example.flashcards.data.local.database.entities.MessageEntity
import com.example.flashcards.domain.model.Message
import com.example.flashcards.domain.model.MessagePriority
import com.example.flashcards.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao
) : MessageRepository {

    override fun observeAll(): Flow<List<Message>> =
        messageDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeUnread(): Flow<List<Message>> =
        messageDao.observeUnread().map { list -> list.map { it.toDomain() } }

    override fun observeUnreadCount(): Flow<Int> =
        messageDao.observeUnreadCount()

    override suspend fun save(message: Message) =
        messageDao.insert(message.toEntity())

    override suspend fun markAsRead(id: String) =
        messageDao.markAsRead(id)

    override suspend fun markAllAsRead() =
        messageDao.markAllAsRead()

    override suspend fun delete(id: String) =
        messageDao.deleteById(id)

    // ── Mapping ───────────────────────────────────────────────────────────────

    private fun MessageEntity.toDomain() = Message(
        id = id,
        title = title,
        body = body,
        timestamp = timestamp,
        isRead = isRead,
        priority = MessagePriority.fromString(priority)
    )

    private fun Message.toEntity() = MessageEntity(
        id = id,
        title = title,
        body = body,
        timestamp = timestamp,
        isRead = isRead,
        priority = priority.value
    )
}
