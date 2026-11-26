package com.example.flashcards.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.data.ai.AIConfig
import com.example.flashcards.data.ai.AIProvider
import com.example.flashcards.data.ai.ApiRateLimiter
import com.example.flashcards.data.ai.ApiUsageStats
import com.example.flashcards.data.preferences.AIPreferencesManager
import com.example.flashcards.data.preferences.ScoreThresholds
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val aiConfig: AIConfig = AIConfig(),
    val apiKey: String = "",
    val apiKeyMasked: String = "",
    val scoreThresholds: ScoreThresholds = ScoreThresholds(),
    val isSaved: Boolean = false,
    val showApiKey: Boolean = false,
    val apiUsage: ApiUsageStats = ApiUsageStats()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: AIPreferencesManager,
    private val apiRateLimiter: ApiRateLimiter
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesManager.observeAIConfig(),
                preferencesManager.observeScoreThresholds(),
                apiRateLimiter.usage
            ) { config, thresholds, usage ->
                val existingKey = preferencesManager.getCloudApiKey() ?: ""
                val masked = if (existingKey.isNotEmpty())
                    "****" + existingKey.takeLast(4) else ""
                _uiState.update {
                    it.copy(
                        aiConfig = config,
                        apiKeyMasked = masked,
                        scoreThresholds = thresholds,
                        apiUsage = usage
                    )
                }
            }.collect()
        }
    }

    fun onProviderChange(provider: AIProvider) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(provider = provider)) }

    fun onGeminiModelChange(model: String) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(geminiModel = model)) }

    fun onCloudBaseUrlChange(url: String) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(cloudBaseUrl = url)) }

    fun onCloudModelChange(model: String) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(cloudModel = model)) }

    fun onApiKeyChange(key: String) =
        _uiState.update { it.copy(apiKey = key) }

    fun onOllamaBaseUrlChange(url: String) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(ollamaBaseUrl = url)) }

    fun onOllamaModelChange(model: String) =
        _uiState.update { it.copy(aiConfig = it.aiConfig.copy(ollamaModel = model)) }

    fun toggleShowApiKey() =
        _uiState.update { it.copy(showApiKey = !it.showApiKey) }

    fun onCorrectThresholdChange(v: Int) =
        _uiState.update { it.copy(scoreThresholds = it.scoreThresholds.copy(correct = v)) }

    fun onMostlyCorrectThresholdChange(v: Int) =
        _uiState.update { it.copy(scoreThresholds = it.scoreThresholds.copy(mostlyCorrect = v)) }

    fun saveSettings() {
        viewModelScope.launch {
            val state = _uiState.value
            preferencesManager.saveAIConfig(state.aiConfig)
            preferencesManager.saveScoreThresholds(state.scoreThresholds)
            if (state.apiKey.isNotBlank()) {
                preferencesManager.saveCloudApiKey(state.apiKey)
            }
            _uiState.update { it.copy(isSaved = true, apiKey = "") }
        }
    }

    fun clearApiKey() {
        preferencesManager.clearCloudApiKey()
        _uiState.update { it.copy(apiKeyMasked = "") }
    }

    fun savedShown() = _uiState.update { it.copy(isSaved = false) }
}
