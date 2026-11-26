package com.example.flashcards.data.ai.impl

import com.example.flashcards.data.ai.AnswerEvaluator
import com.example.flashcards.data.ai.FlashcardGenerator
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.util.AppResult
import com.example.flashcards.util.Constants
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

/**
 * Google Gemini AI service — uses Gemini REST API v1beta.
 *
 * Endpoint:
 *   POST https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=API_KEY
 *
 * Uses @Url to avoid Retrofit percent-encoding the colon in model names.
 * Uses retrofit2.Response<> wrapper so we can read both HTTP code and body
 * without consuming the stream twice (which caused the previous crash).
 */
class GeminiAIService(
    private val model: String,
    private val apiKey: String
) : FlashcardGenerator, AnswerEvaluator {

    // ── Retrofit API ──────────────────────────────────────────────────────────

    private interface GeminiApi {
        @POST
        suspend fun generateContent(
            @Url url: String,
            @Query("key") key: String,
            @Body request: GeminiRequest
        ): Response<GeminiResponse>   // Response<> wrapper — lets us inspect HTTP code safely
    }

    // ── Request / Response models ─────────────────────────────────────────────

    private data class GeminiRequest(
        @SerializedName("system_instruction") val systemInstruction: GeminiContent? = null,
        @SerializedName("contents")           val contents: List<GeminiContent>,
        @SerializedName("generationConfig")   val generationConfig: GeminiGenerationConfig? = null
    )

    private data class GeminiContent(
        @SerializedName("role")  val role: String? = null,
        @SerializedName("parts") val parts: List<GeminiPart>
    )

    private data class GeminiPart(
        @SerializedName("text") val text: String
    )

    private data class GeminiGenerationConfig(
        @SerializedName("temperature")     val temperature: Double = 0.2,
        @SerializedName("maxOutputTokens") val maxOutputTokens: Int = 8192
    )

    private data class GeminiResponse(
        @SerializedName("candidates") val candidates: List<GeminiCandidate>?,
        @SerializedName("error")      val error: GeminiError? = null
    )

    private data class GeminiCandidate(
        @SerializedName("content")      val content: GeminiContent?,
        @SerializedName("finishReason") val finishReason: String? = null
    )

    // Error body that Gemini returns for 4xx/5xx
    private data class GeminiError(
        @SerializedName("code")    val code: Int = 0,
        @SerializedName("message") val message: String = "",
        @SerializedName("status")  val status: String? = null
    )

    private data class GeminiErrorWrapper(
        @SerializedName("error") val error: GeminiError?
    )

    // ── OkHttp + Retrofit (no error-consuming interceptor) ───────────────────

    private val gson = Gson()

    private val api: GeminiApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC  // logs URL + headers only, not body
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApi::class.java)
    }

    // ── URL & Core call ────────────────────────────────────────────────────────

    private suspend fun executeGeminiRequest(
        url: String,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double
    ): Response<GeminiResponse> {
        return api.generateContent(
            url = url,
            key = apiKey.trim(),
            request = GeminiRequest(
                systemInstruction = GeminiContent(
                    parts = listOf(GeminiPart(systemPrompt))
                ),
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(userPrompt))
                    )
                ),
                generationConfig = GeminiGenerationConfig(temperature = temperature)
            )
        )
    }

    private suspend fun callGemini(
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.2
    ): String {
        val cleanModel = model.trim().removePrefix("models/").trim()
        val primaryUrl = "https://generativelanguage.googleapis.com/v1/models/$cleanModel:generateContent"
        val fallbackUrl = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent"

        // Try v1 first, fallback to v1beta if 404
        var httpResponse = executeGeminiRequest(primaryUrl, systemPrompt, userPrompt, temperature)

        if (httpResponse.code() == 404) {
            httpResponse = executeGeminiRequest(fallbackUrl, systemPrompt, userPrompt, temperature)
        }

        // Handle HTTP errors
        if (!httpResponse.isSuccessful) {
            val errorJson = httpResponse.errorBody()?.string() ?: ""
            val errorMsg = try {
                gson.fromJson(errorJson, GeminiErrorWrapper::class.java)
                    ?.error?.message
                    ?.takeIf { it.isNotBlank() }
                    ?: errorJson.take(200)
            } catch (_: Exception) {
                errorJson.take(200)
            }
            throw IllegalStateException(
                "Eroare Gemini API (HTTP ${httpResponse.code()}): $errorMsg\n" +
                "Verifică în Setări că modelul Gemini este unul valid (ex: gemini-1.5-flash, gemini-2.0-flash)."
            )
        }

        val body = httpResponse.body()
            ?: throw IllegalStateException("Gemini a returnat un răspuns gol (body null)")

        // Check for inline error object in a 200 response (rare but possible)
        if (body.error != null) {
            throw IllegalStateException(
                "Eroare Gemini API ${body.error.code}: ${body.error.message}"
            )
        }

        return body.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: throw IllegalStateException(
                "Gemini nu a returnat text. " +
                "Verifică că modelul '$cleanModel' există și că API key-ul este valid."
            )
    }

    // ── FlashcardGenerator ────────────────────────────────────────────────────

    override suspend fun generateFlashcards(text: String): AppResult<List<GeneratedFlashcard>> =
        AppResult.ofSuspend {
            withTimeout(Constants.AI_REQUEST_TIMEOUT_SECONDS * 1000L) {
                val raw = callGemini(
                    systemPrompt = AIPrompts.flashcardGenerationSystem(),
                    userPrompt   = AIPrompts.flashcardGenerationUser(text)
                )
                val cards = AIJsonParser.parseFlashcards(raw)
                if (cards.isEmpty()) {
                    throw IllegalStateException(
                        "AI-ul nu a generat niciun flashcard. Încearcă cu un document mai structurat."
                    )
                }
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
            val raw = callGemini(
                systemPrompt = AIPrompts.evaluationSystem(),
                userPrompt   = AIPrompts.evaluationUser(question, correctAnswer, userAnswer),
                temperature  = 0.0
            )
            AIJsonParser.parseEvaluation(raw)
        }
    }
}
