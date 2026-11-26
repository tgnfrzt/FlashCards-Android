package com.example.flashcards.data.ai.impl

import com.example.flashcards.data.ai.AnswerEvaluator
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.util.AppResult
import java.text.Normalizer
import kotlin.math.max

/**
 * Fast, accurate local answer evaluator that runs on-device without internet or API calls.
 * Uses normalized token matching, stopword removal, key-concept overlap, and Levenshtein distance.
 */
class LocalAnswerEvaluator : AnswerEvaluator {

    private val stopWords = setOf(
        "si", "sau", "este", "sunt", "un", "o", "de", "la", "in", "pe", "cu", "din", "care", "ce", "ca",
        "pentru", "prin", "fara", "a", "al", "ai", "ale", "le", "l", "ne", "va", "am", "ati", "au",
        "the", "a", "an", "is", "are", "of", "and", "or", "in", "on", "at", "to", "for", "with", "by"
    )

    override suspend fun evaluate(
        question: String,
        correctAnswer: String,
        userAnswer: String
    ): AppResult<EvaluationResult> = AppResult.ofSuspend {
        if (userAnswer.isBlank()) {
            return@ofSuspend EvaluationResult(
                score = 0,
                correct = false,
                feedback = "Nu ai introdus niciun răspuns."
            )
        }

        val normUser = normalize(userAnswer)
        val normCorrect = normalize(correctAnswer)

        // 1. Direct exact or normalized match
        if (normUser == normCorrect) {
            return@ofSuspend EvaluationResult(
                score = 100,
                correct = true,
                feedback = "Răspuns perfect!"
            )
        }

        // 2. Token overlap and Key Concept Matching
        val correctTokens = extractTokens(normCorrect)
        val userTokens = extractTokens(normUser)

        val correctKeyTerms = correctTokens.filter { it.length >= 3 && it !in stopWords }
        val userKeyTerms = userTokens.filter { it.length >= 3 && it !in stopWords }

        if (correctKeyTerms.isEmpty()) {
            // Short answer fallback using Levenshtein distance
            val levSim = levenshteinSimilarity(normUser, normCorrect)
            val score = (levSim * 100).toInt().coerceIn(0, 100)
            return@ofSuspend createResult(score, correctAnswer)
        }

        var matchedCount = 0
        for (term in correctKeyTerms) {
            val hasMatch = userKeyTerms.any { userTerm ->
                userTerm == term ||
                (userTerm.length >= 4 && term.length >= 4 && userTerm.take(4) == term.take(4)) ||
                levenshteinDistance(userTerm, term) <= max(2, term.length / 3)
            }
            if (hasMatch) matchedCount++
        }

        val keyTermRatio = matchedCount.toDouble() / correctKeyTerms.size
        val levSim = levenshteinSimilarity(normUser, normCorrect)

        val conceptScore = (keyTermRatio * 100).toInt()
        val combinedScore = maxOf(
            (keyTermRatio * 70 + levSim * 30).toInt(),
            conceptScore
        ).coerceIn(0, 100)

        createResult(combinedScore, correctAnswer)
    }

    private fun createResult(score: Int, correctAnswer: String): EvaluationResult {
        val isCorrect = score >= 65
        val feedback = when {
            score >= 85 -> "Răspuns foarte bun! Ai acoperit noțiunile cheie."
            score >= 65 -> "Răspuns bun! Răspunsul așteptat era: $correctAnswer"
            score >= 40 -> "Răspuns parțial corect. Răspunsul complet este: $correctAnswer"
            else -> "Răspuns incorect. Răspunsul așteptat este: $correctAnswer"
        }
        return EvaluationResult(
            score = score,
            correct = isCorrect,
            feedback = feedback
        )
    }

    private fun extractTokens(text: String): List<String> {
        return text.split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    private fun normalize(text: String): String {
        val normalized = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        return normalized
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun levenshteinSimilarity(s1: String, s2: String): Double {
        if (s1 == s2) return 1.0
        val maxLen = max(s1.length, s2.length)
        if (maxLen == 0) return 1.0
        val dist = levenshteinDistance(s1, s2)
        return 1.0 - (dist.toDouble() / maxLen)
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = IntArray(s2.length + 1) { it }
        for (i in 1..s1.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..s2.length) {
                val temp = dp[j]
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = temp
            }
        }
        return dp[s2.length]
    }
}
