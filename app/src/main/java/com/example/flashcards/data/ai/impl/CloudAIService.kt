package com.example.flashcards.data.ai.impl

import com.example.flashcards.data.ai.AnswerEvaluator
import com.example.flashcards.data.ai.FlashcardGenerator
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.util.AppResult
import com.example.flashcards.util.Constants
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * Connects to any OpenAI-compatible REST endpoint (OpenAI, Groq, Mistral, Together, …).
 * The API key is injected at call time — never stored in this class.
 *
 * Architecture note: a future production version should proxy through a backend so the
 * key never leaves a server. For this private/dev build the key is stored on-device in
 * EncryptedSharedPreferences and passed here at runtime.
 */
class CloudAIService(
    private val baseUrl: String,
    private val model: String,
    private val apiKey: String
) : FlashcardGenerator, AnswerEvaluator {

    // ── Internal Retrofit API ─────────────────────────────────────────────────

    private interface OpenAIApi {
        @POST("chat/completions")
        suspend fun chatCompletion(
            @Header("Authorization") authHeader: String,
            @Body request: ChatRequest
        ): ChatResponse
    }

    private data class ChatRequest(
        @SerializedName("model") val model: String,
        @SerializedName("messages") val messages: List<ChatMessage>,
        @SerializedName("temperature") val temperature: Double = 0.2,
        @SerializedName("max_tokens") val maxTokens: Int = 2048
    )

    private data class ChatMessage(
        @SerializedName("role") val role: String,    // "system" | "user"
        @SerializedName("content") val content: String
    )

    private data class ChatResponse(
        @SerializedName("choices") val choices: List<Choice>?
    )

    private data class Choice(
        @SerializedName("message") val message: ChatMessage?
    )

    // ── Retrofit instance (lazy, recreated if config changes) ─────────────────

    private val api: OpenAIApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        Retrofit.Builder()
            .baseUrl(normalizedBase)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAIApi::class.java)
    }

    // ── FlashcardGenerator ────────────────────────────────────────────────────

    override suspend fun generateFlashcards(text: String): AppResult<List<GeneratedFlashcard>> =
        AppResult.ofSuspend {
            withTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 1000L) {
                val response = api.chatCompletion(
                    authHeader = "Bearer $apiKey",
                    request = ChatRequest(
                        model = model,
                        messages = listOf(
                            ChatMessage("system", AIPrompts.flashcardGenerationSystem()),
                            ChatMessage("user", AIPrompts.flashcardGenerationUser(text))
                        )
                    )
                )
                val raw = response.choices?.firstOrNull()?.message?.content
                    ?: throw IllegalStateException("Răspunsul AI este gol")
                val cards = AIJsonParser.parseFlashcards(raw)
                if (cards.isEmpty()) throw IllegalStateException("AI-ul nu a generat niciun flashcard")
                cards
            }
        }

    // ── AnswerEvaluator ───────────────────────────────────────────────────────

    override suspend fun evaluate(
        question: String,
        correctAnswer: String,
        userAnswer: String
    ): AppResult<EvaluationResult> = AppResult.ofSuspend {
        withTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 1000L) {
            val response = api.chatCompletion(
                authHeader = "Bearer $apiKey",
                request = ChatRequest(
                    model = model,
                    messages = listOf(
                        ChatMessage("system", AIPrompts.evaluationSystem()),
                        ChatMessage("user", AIPrompts.evaluationUser(question, correctAnswer, userAnswer))
                    ),
                    temperature = 0.0
                )
            )
            val raw = response.choices?.firstOrNull()?.message?.content
                ?: throw IllegalStateException("Răspunsul de evaluare este gol")
            AIJsonParser.parseEvaluation(raw)
        }
    }
}
