package com.example.flashcards.data.ai

enum class AIProvider(val displayName: String) {
    MOCK("Demo (offline)"),
    LOCAL_HYBRID("Evaluator Local Fast (offline)"),
    GEMINI("Google Gemini"),
    CLOUD("Cloud AI (OpenAI-compatible)"),
    OLLAMA("Ollama (server local)")
}

data class AIConfig(
    val provider: AIProvider = AIProvider.MOCK,
    // Gemini settings
    val geminiModel: String = "gemini-2.0-flash",
    // Cloud provider settings (OpenAI-compatible)
    val cloudBaseUrl: String = "https://api.openai.com/v1",
    val cloudModel: String = "gpt-4o-mini",
    // apiKey is NOT stored here — kept in EncryptedSharedPreferences
    // Ollama settings
    val ollamaBaseUrl: String = "http://192.168.1.100:11434",
    val ollamaModel: String = "llama3.2"
)
