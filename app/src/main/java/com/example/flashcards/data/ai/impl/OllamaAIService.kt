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
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * Connects to a locally running Ollama server via its REST API.
 * The tablet does NOT need Ollama installed — it connects to any reachable Ollama host
 * on the LAN, e.g. http://192.168.1.100:11434
 *
 * Ollama /api/generate endpoint is used for simplicity since /api/chat has
 * slightly different streaming semantics. We use stream=false to get a single response.
 */
class OllamaAIService(
    private val baseUrl: String,
    private val model: String
) : FlashcardGenerator, AnswerEvaluator {

    // ── Internal Retrofit API ─────────────────────────────────────────────────

    private interface OllamaApi {
        @POST("api/generate")
        suspend fun generate(@Body request: OllamaRequest): OllamaResponse
    }

    private data class OllamaRequest(
        @SerializedName("model") val model: String,
        @SerializedName("prompt") val prompt: String,
        @SerializedName("stream") val stream: Boolean = false,
        @SerializedName("system") val system: String? = null,
        @SerializedName("options") val options: OllamaOptions? = OllamaOptions()
    )

    private data class OllamaOptions(
        @SerializedName("temperature") val temperature: Double = 0.2
    )

    private data class OllamaResponse(
        @SerializedName("response") val response: String?
    )

    private val api: OllamaApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 2, TimeUnit.SECONDS) // local models can be slower
            .writeTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        Retrofit.Builder()
            .baseUrl(normalizedBase)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OllamaApi::class.java)
    }

    // ── FlashcardGenerator ────────────────────────────────────────────────────

    override suspend fun generateFlashcards(text: String): AppResult<List<GeneratedFlashcard>> =
        AppResult.ofSuspend {
            withTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 3 * 1000L) {
                val response = api.generate(
                    OllamaRequest(
                        model = model,
                        system = AIPrompts.flashcardGenerationSystem(),
                        prompt = AIPrompts.flashcardGenerationUser(text)
                    )
                )
                val raw = response.response
                    ?: throw IllegalStateException("Răspunsul Ollama este gol")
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
        withTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 2 * 1000L) {
            val response = api.generate(
                OllamaRequest(
                    model = model,
                    system = AIPrompts.evaluationSystem(),
                    prompt = AIPrompts.evaluationUser(question, correctAnswer, userAnswer),
                    options = OllamaOptions(temperature = 0.0)
                )
            )
            val raw = response.response
                ?: throw IllegalStateException("Răspunsul de evaluare Ollama este gol")
            AIJsonParser.parseEvaluation(raw)
        }
    }
}
