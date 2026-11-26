package com.example.flashcards.di

import android.content.Context
import androidx.room.Room
import com.example.flashcards.data.local.database.FlashcardDatabase
import com.example.flashcards.data.local.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FlashcardDatabase =
        Room.databaseBuilder(
            context,
            FlashcardDatabase::class.java,
            FlashcardDatabase.DATABASE_NAME
        )
            .addMigrations(FlashcardDatabase.MIGRATION_1_2, FlashcardDatabase.MIGRATION_2_3)
            .fallbackToDestructiveMigrationOnDowngrade(true)
            .build()

    @Provides
    fun provideFlashcardGroupDao(db: FlashcardDatabase): FlashcardGroupDao = db.flashcardGroupDao()

    @Provides
    fun provideFlashcardDao(db: FlashcardDatabase): FlashcardDao = db.flashcardDao()

    @Provides
    fun provideStudySessionDao(db: FlashcardDatabase): StudySessionDao = db.studySessionDao()

    @Provides
    fun provideAnswerResultDao(db: FlashcardDatabase): AnswerResultDao = db.answerResultDao()

    @Provides
    fun provideMessageDao(db: FlashcardDatabase): MessageDao = db.messageDao()
}
