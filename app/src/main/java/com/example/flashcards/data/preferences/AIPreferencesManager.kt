package com.example.flashcards.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.flashcards.data.ai.AIConfig
import com.example.flashcards.data.ai.AIProvider
import com.example.flashcards.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

@Singleton
class AIPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // ── DataStore keys ────────────────────────────────────────────────────────

    private object Keys {
        val AI_PROVIDER = stringPreferencesKey(Constants.Prefs.AI_PROVIDER)
        val GEMINI_MODEL = stringPreferencesKey(Constants.Prefs.AI_GEMINI_MODEL)
        val CLOUD_BASE_URL = stringPreferencesKey(Constants.Prefs.AI_CLOUD_BASE_URL)
        val CLOUD_MODEL = stringPreferencesKey(Constants.Prefs.AI_CLOUD_MODEL)
        val OLLAMA_BASE_URL = stringPreferencesKey(Constants.Prefs.AI_OLLAMA_BASE_URL)
        val OLLAMA_MODEL = stringPreferencesKey(Constants.Prefs.AI_OLLAMA_MODEL)
        val CORRECT_THRESHOLD = intPreferencesKey(Constants.Prefs.CORRECT_THRESHOLD)
        val MOSTLY_CORRECT_THRESHOLD = intPreferencesKey(Constants.Prefs.MOSTLY_CORRECT_THRESHOLD)
        val PARTIAL_THRESHOLD = intPreferencesKey(Constants.Prefs.PARTIAL_THRESHOLD)
    }

    // ── Encrypted SharedPreferences for the API key ───────────────────────────

    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            Constants.SECURE_PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // ── Public API ────────────────────────────────────────────────────────────

    fun observeAIConfig(): Flow<AIConfig> = context.dataStore.data.map { prefs ->
        AIConfig(
            provider = AIProvider.entries.firstOrNull {
                it.name == prefs[Keys.AI_PROVIDER]
            } ?: AIProvider.MOCK,
            geminiModel = prefs[Keys.GEMINI_MODEL] ?: "gemini-2.0-flash",
            cloudBaseUrl = prefs[Keys.CLOUD_BASE_URL] ?: "https://api.openai.com/v1",
            cloudModel = prefs[Keys.CLOUD_MODEL] ?: "gpt-4o-mini",
            ollamaBaseUrl = prefs[Keys.OLLAMA_BASE_URL] ?: "http://192.168.1.100:11434",
            ollamaModel = prefs[Keys.OLLAMA_MODEL] ?: "llama3.2"
        )
    }

    suspend fun saveAIConfig(config: AIConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_PROVIDER] = config.provider.name
            prefs[Keys.GEMINI_MODEL] = config.geminiModel
            prefs[Keys.CLOUD_BASE_URL] = config.cloudBaseUrl
            prefs[Keys.CLOUD_MODEL] = config.cloudModel
            prefs[Keys.OLLAMA_BASE_URL] = config.ollamaBaseUrl
            prefs[Keys.OLLAMA_MODEL] = config.ollamaModel
        }
    }

    // Score thresholds
    fun observeScoreThresholds(): Flow<ScoreThresholds> = context.dataStore.data.map { prefs ->
        ScoreThresholds(
            correct = prefs[Keys.CORRECT_THRESHOLD] ?: Constants.SCORE_CORRECT_THRESHOLD,
            mostlyCorrect = prefs[Keys.MOSTLY_CORRECT_THRESHOLD] ?: Constants.SCORE_MOSTLY_CORRECT_THRESHOLD,
            partial = prefs[Keys.PARTIAL_THRESHOLD] ?: Constants.SCORE_PARTIAL_THRESHOLD
        )
    }

    suspend fun saveScoreThresholds(thresholds: ScoreThresholds) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CORRECT_THRESHOLD] = thresholds.correct
            prefs[Keys.MOSTLY_CORRECT_THRESHOLD] = thresholds.mostlyCorrect
            prefs[Keys.PARTIAL_THRESHOLD] = thresholds.partial
        }
    }

    // API key (encrypted, never in DataStore)
    fun getCloudApiKey(): String? =
        encryptedPrefs.getString(Constants.KEY_CLOUD_API_KEY, null)
            ?.takeIf { it.isNotBlank() }

    fun saveCloudApiKey(key: String) {
        encryptedPrefs.edit().putString(Constants.KEY_CLOUD_API_KEY, key).apply()
    }

    fun clearCloudApiKey() {
        encryptedPrefs.edit().remove(Constants.KEY_CLOUD_API_KEY).apply()
    }
}

data class ScoreThresholds(
    val correct: Int = 90,
    val mostlyCorrect: Int = 70,
    val partial: Int = 40
)
