package com.example.flashcards.data.ai

import com.example.flashcards.data.ai.impl.CloudAIService
import com.example.flashcards.data.ai.impl.GeminiAIService
import com.example.flashcards.data.ai.impl.LocalAnswerEvaluator
import com.example.flashcards.data.ai.impl.MockAIService
import com.example.flashcards.data.ai.impl.OllamaAIService
import com.example.flashcards.data.preferences.AIPreferencesManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds the correct AI service implementation based on the current [AIConfig].
 * The rest of the application never directly instantiates AI service classes.
 */
@Singleton
class AIServiceFactory @Inject constructor(
    private val preferencesManager: AIPreferencesManager,
    private val apiRateLimiter: ApiRateLimiter
) {
    private val mock = MockAIService()

    fun createFlashcardGenerator(config: AIConfig): FlashcardGenerator = when (config.provider) {
        AIProvider.MOCK, AIProvider.LOCAL_HYBRID -> mock

        AIProvider.GEMINI -> {
            val key = preferencesManager.getCloudApiKey()
            if (key.isNullOrBlank()) {
                throw IllegalStateException("Cheia API pentru Google Gemini nu este configurată. Mergi la Setări pentru a adăuga un API Key.")
            }
            apiRateLimiter.recordApiCall()
            GeminiAIService(model = config.geminiModel, apiKey = key)
        }

        AIProvider.CLOUD -> {
            val key = preferencesManager.getCloudApiKey()
            if (key.isNullOrBlank()) {
                throw IllegalStateException("Cheia API pentru Cloud AI nu este configurată. Mergi la Setări pentru a adăuga un API Key.")
            }
            apiRateLimiter.recordApiCall()
            CloudAIService(baseUrl = config.cloudBaseUrl, model = config.cloudModel, apiKey = key)
        }

        AIProvider.OLLAMA -> OllamaAIService(
            baseUrl = config.ollamaBaseUrl,
            model = config.ollamaModel
        )
    }

    fun createAnswerEvaluator(config: AIConfig): AnswerEvaluator = when (config.provider) {
        AIProvider.MOCK -> mock
        AIProvider.LOCAL_HYBRID -> LocalAnswerEvaluator()

        AIProvider.GEMINI -> {
            val key = preferencesManager.getCloudApiKey()
            if (key.isNullOrBlank()) {
                throw IllegalStateException("Cheia API pentru Google Gemini nu este configurată. Mergi la Setări pentru a adăuga un API Key.")
            }
            GeminiAIService(model = config.geminiModel, apiKey = key)
        }

        AIProvider.CLOUD -> {
            val key = preferencesManager.getCloudApiKey()
            if (key.isNullOrBlank()) {
                throw IllegalStateException("Cheia API pentru Cloud AI nu este configurată. Mergi la Setări pentru a adăuga un API Key.")
            }
            CloudAIService(baseUrl = config.cloudBaseUrl, model = config.cloudModel, apiKey = key)
        }

        AIProvider.OLLAMA -> OllamaAIService(
            baseUrl = config.ollamaBaseUrl,
            model = config.ollamaModel
        )
    }
}
