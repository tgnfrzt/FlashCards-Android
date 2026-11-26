package com.example.flashcards.data.ai.model

import com.google.gson.annotations.SerializedName

data class EvaluationResult(
    @SerializedName("score") val score: Int,          // 0–100
    @SerializedName("correct") val correct: Boolean,
    @SerializedName("feedback") val feedback: String
)
