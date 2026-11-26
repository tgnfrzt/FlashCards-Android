package com.example.flashcards.data.ai.model

import com.google.gson.annotations.SerializedName

data class GeneratedFlashcard(
    @SerializedName("question") val question: String,
    @SerializedName("answer") val answer: String,
    @SerializedName("hint") val hint: String? = null
)

/** Root wrapper returned by the AI for flashcard generation */
data class GeneratedFlashcardsResponse(
    @SerializedName("cards") val cards: List<GeneratedFlashcard>
)
