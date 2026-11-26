package com.example.flashcards.di

import com.example.flashcards.data.repository.*
import com.example.flashcards.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindGroupRepo(impl: FlashcardGroupRepositoryImpl): FlashcardGroupRepository

    @Binds @Singleton
    abstract fun bindFlashcardRepo(impl: FlashcardRepositoryImpl): FlashcardRepository

    @Binds @Singleton
    abstract fun bindStudyRepo(impl: StudyRepositoryImpl): StudyRepository

    @Binds @Singleton
    abstract fun bindMessageRepo(impl: MessageRepositoryImpl): MessageRepository
}
