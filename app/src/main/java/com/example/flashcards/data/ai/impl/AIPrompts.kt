package com.example.flashcards.data.ai.impl

internal object AIPrompts {

    fun flashcardGenerationSystem(): String = """
        You are a flashcard generation assistant. Your ONLY output must be valid JSON — no markdown, no explanation, no code blocks.
        
        Rules:
        - Extract question-answer pairs from the study material provided.
        - For each card, generate a short 1-sentence helpful hint that guides the student towards the answer without revealing it completely.
        - Do NOT invent information not present in the source text.
        - Create clear, useful study questions.
        - Keep answers concise but complete — include all important details.
        - Avoid duplicate questions.
        - Return ONLY a raw JSON object. No markdown fences (```), no prose before or after.
        - The JSON must strictly follow this schema: {"cards":[{"question":"...","answer":"...","hint":"..."}]}
    """.trimIndent()

    fun flashcardGenerationUser(text: String): String = """
        Extract flashcards from the study material below.
        
        Output ONLY this exact JSON structure with no other text:
        {"cards":[{"question":"...","answer":"...","hint":"..."},{"question":"...","answer":"...","hint":"..."}]}
        
        Study material:
        ---
        $text
        ---
    """.trimIndent()

    fun evaluationSystem(): String = """
        You are a semantic answer evaluator for a study application. Your ONLY output must be valid JSON.
        
        Rules:
        - Compare the student's answer with the correct answer semantically, not by exact wording.
        - A different phrasing of the same concept should score high (70-100).
        - Missing key facts should reduce the score.
        - Contradictions should score very low (0-30).
        - Return ONLY a raw JSON object. No markdown, no explanation outside the JSON.
        - Schema: {"score": <0-100>, "correct": <true if score>=70>, "feedback": "<one sentence>"}
    """.trimIndent()

    fun evaluationUser(question: String, correctAnswer: String, userAnswer: String): String = """
        Question: $question
        
        Correct answer: $correctAnswer
        
        Student's answer: $userAnswer
        
        Output ONLY this JSON (no other text):
        {"score": 85, "correct": true, "feedback": "Your explanation here."}
    """.trimIndent()
}
