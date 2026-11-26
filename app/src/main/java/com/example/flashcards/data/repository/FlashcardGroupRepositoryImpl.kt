package com.example.flashcards.data.repository

import com.example.flashcards.data.local.database.dao.FlashcardGroupDao
import com.example.flashcards.data.local.database.dao.StudySessionDao
import com.example.flashcards.data.local.database.entities.FlashcardGroupEntity
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.model.GroupStats
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashcardGroupRepositoryImpl @Inject constructor(
    private val groupDao: FlashcardGroupDao,
    private val sessionDao: StudySessionDao,
    private val flashcardDao: com.example.flashcards.data.local.database.dao.FlashcardDao
) : FlashcardGroupRepository {

    override fun observeAll(): Flow<List<FlashcardGroup>> =
        combine(
            groupDao.observeAll(),
            flashcardDao.observeTotalCardCount()
        ) { entities, _ ->
            entities.map { it.toDomain(cardCount = flashcardDao.countInGroup(it.id)) }
        }

    override suspend fun getById(id: Long): FlashcardGroup? =
        groupDao.getById(id)?.toDomain(cardCount = flashcardDao.countInGroup(id))

    override suspend fun create(name: String, sourceFileName: String?): Long =
        groupDao.insert(
            FlashcardGroupEntity(
                name = name.trim(),
                sourceFileName = sourceFileName
            )
        )

    override suspend fun rename(id: Long, newName: String) {
        val entity = groupDao.getById(id) ?: return
        groupDao.update(entity.copy(name = newName.trim()))
    }

    override suspend fun delete(id: Long) {
        groupDao.deleteById(id)
    }

    override suspend fun updateLastStudied(id: Long) {
        groupDao.updateLastStudied(id, System.currentTimeMillis())
    }

    override suspend fun getStats(groupId: Long): GroupStats? {
        val group = groupDao.getById(groupId) ?: return null
        return GroupStats(
            groupId = group.id,
            groupName = group.name,
            totalCards = flashcardDao.countInGroup(groupId),
            sessionsCompleted = sessionDao.countCompletedForGroup(groupId),
            averageScore = sessionDao.getAverageScoreForGroup(groupId),
            lastStudiedAt = group.lastStudiedAt
        )
    }

    override fun observeStats(groupId: Long): Flow<GroupStats?> =
        groupDao.observeAll().map { groups ->
            val group = groups.firstOrNull { it.id == groupId } ?: return@map null
            GroupStats(
                groupId = group.id,
                groupName = group.name,
                totalCards = flashcardDao.countInGroup(groupId),
                sessionsCompleted = sessionDao.countCompletedForGroup(groupId),
                averageScore = sessionDao.getAverageScoreForGroup(groupId),
                lastStudiedAt = group.lastStudiedAt
            )
        }

    // ── Mapping helpers ───────────────────────────────────────────────────────

    private fun FlashcardGroupEntity.toDomain(cardCount: Int) = FlashcardGroup(
        id = id,
        name = name,
        createdAt = createdAt,
        lastStudiedAt = lastStudiedAt,
        sourceFileName = sourceFileName,
        cardCount = cardCount
    )
}
