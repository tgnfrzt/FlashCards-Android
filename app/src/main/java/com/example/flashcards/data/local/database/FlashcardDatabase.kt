package com.example.flashcards.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.flashcards.data.local.database.dao.*
import com.example.flashcards.data.local.database.entities.*

@Database(
    entities = [
        FlashcardGroupEntity::class,
        FlashcardEntity::class,
        StudySessionEntity::class,
        AnswerResultEntity::class,
        MessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class FlashcardDatabase : RoomDatabase() {
    abstract fun flashcardGroupDao(): FlashcardGroupDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun answerResultDao(): AnswerResultDao
    abstract fun messageDao(): MessageDao

    companion object {
        const val DATABASE_NAME = "flashcard_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE flashcards ADD COLUMN status TEXT NOT NULL DEFAULT 'UNSOLVED'")
                db.execSQL("ALTER TABLE flashcards ADD COLUMN lastScore INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE flashcards ADD COLUMN incorrectCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE flashcards ADD COLUMN hint TEXT DEFAULT NULL")
            }
        }
    }
}
