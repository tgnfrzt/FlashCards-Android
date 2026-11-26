package com.example.flashcards.util

object Constants {
    // Score thresholds — all configurable via AppConfig / future remote config
    const val SCORE_CORRECT_THRESHOLD = 90
    const val SCORE_MOSTLY_CORRECT_THRESHOLD = 70
    const val SCORE_PARTIAL_THRESHOLD = 40

    // AI
    const val AI_REQUEST_TIMEOUT_SECONDS = 60L
    const val AI_MAX_TEXT_LENGTH = 12_000   // chars; beyond this we warn/chunk

    // Document
    const val MAX_FILE_SIZE_MB = 20

    // DataStore keys (strings)
    object Prefs {
        const val AI_PROVIDER = "ai_provider"
        const val AI_GEMINI_MODEL = "ai_gemini_model"
        const val AI_CLOUD_BASE_URL = "ai_cloud_base_url"
        const val AI_CLOUD_MODEL = "ai_cloud_model"
        const val AI_OLLAMA_BASE_URL = "ai_ollama_base_url"
        const val AI_OLLAMA_MODEL = "ai_ollama_model"
        const val CORRECT_THRESHOLD = "correct_threshold"
        const val MOSTLY_CORRECT_THRESHOLD = "mostly_correct_threshold"
        const val PARTIAL_THRESHOLD = "partial_threshold"
    }

    // Encrypted prefs key for API key (stored separately from DataStore)
    const val SECURE_PREFS_FILE = "flashcards_secure_prefs"
    const val KEY_CLOUD_API_KEY = "cloud_api_key"
}
