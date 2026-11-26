package com.example.flashcards.data.repository

import com.example.flashcards.data.local.database.dao.FlashcardDao
import com.example.flashcards.data.local.database.entities.FlashcardEntity
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.repository.FlashcardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashcardRepositoryImpl @Inject constructor(
    private val flashcardDao: FlashcardDao
) : FlashcardRepository {

    override fun observeByGroup(groupId: Long): Flow<List<Flashcard>> =
        flashcardDao.observeByGroup(groupId).map { list -> list.map { it.toDomain() } }

    override suspend fun getByGroup(groupId: Long): List<Flashcard> =
        flashcardDao.getByGroup(groupId).map { it.toDomain() }

    override suspend fun getById(id: Long): Flashcard? =
        flashcardDao.getById(id)?.toDomain()

    override suspend fun add(flashcard: Flashcard): Long =
        flashcardDao.insert(flashcard.toEntity())

    override suspend fun addAll(flashcards: List<Flashcard>) =
        flashcardDao.insertAll(flashcards.map { it.toEntity() })

    override suspend fun update(flashcard: Flashcard) =
        flashcardDao.update(flashcard.toEntity())

    override suspend fun delete(id: Long) =
        flashcardDao.deleteById(id)

    override suspend fun deleteAllInGroup(groupId: Long) =
        flashcardDao.deleteAllInGroup(groupId)

    override suspend fun countInGroup(groupId: Long): Int =
        flashcardDao.countInGroup(groupId)

    override fun observeIncorrectCards(): Flow<List<Flashcard>> =
        flashcardDao.observeIncorrectCards().map { list -> list.map { it.toDomain() } }

    override suspend fun getIncorrectCards(): List<Flashcard> =
        flashcardDao.getIncorrectCards().map { it.toDomain() }

    override suspend fun getUnsolvedCardsForGroups(groupIds: List<Long>): List<Flashcard> =
        flashcardDao.getUnsolvedCardsForGroups(groupIds).map { it.toDomain() }

    override suspend fun getAllUnsolvedCards(): List<Flashcard> =
        flashcardDao.getAllUnsolvedCards().map { it.toDomain() }

    override suspend fun getAllCards(): List<Flashcard> =
        flashcardDao.getAllCards().map { it.toDomain() }

    override suspend fun updateCardStatus(cardId: Long, status: String, lastScore: Int?) =
        flashcardDao.updateCardStatus(cardId, status, lastScore)

    override suspend fun resetGroupStatus(groupId: Long) =
        flashcardDao.resetGroupStatus(groupId)

    override suspend fun resetAllStatus() =
        flashcardDao.resetAllStatus()

    override fun observeTotalCardCount(): Flow<Int> = flashcardDao.observeTotalCardCount()
    override fun observeCorrectCardCount(): Flow<Int> = flashcardDao.observeCorrectCardCount()
    override fun observeIncorrectCardCount(): Flow<Int> = flashcardDao.observeIncorrectCardCount()
    override fun observeUnsolvedCardCount(): Flow<Int> = flashcardDao.observeUnsolvedCardCount()

    // ── Mapping ───────────────────────────────────────────────────────────────

    private fun FlashcardEntity.toDomain() = Flashcard(
        id = id,
        groupId = groupId,
        question = question,
        answer = answer,
        createdAt = createdAt,
        orderIndex = orderIndex,
        status = status,
        lastScore = lastScore,
        incorrectCount = incorrectCount,
        hint = hint
    )

    private fun Flashcard.toEntity() = FlashcardEntity(
        id = id,
        groupId = groupId,
        question = question,
        answer = answer,
        createdAt = createdAt,
        orderIndex = orderIndex,
        status = status,
        lastScore = lastScore,
        incorrectCount = incorrectCount,
        hint = hint
    )
}
