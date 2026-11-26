package com.example.flashcards.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = FlashcardGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("groupId")]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupId: Long,
    val question: String,
    val answer: String,
    val createdAt: Long = System.currentTimeMillis(),
    val orderIndex: Int = 0,
    val status: String = "UNSOLVED",
    val lastScore: Int? = null,
    val incorrectCount: Int = 0,
    val hint: String? = null
)
