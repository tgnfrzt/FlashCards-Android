package com.example.flashcards.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.data.ai.AIProvider
import com.example.flashcards.ui.components.AppTopBar

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            snackbarHostState.showSnackbar("Setările au fost salvate")
            viewModel.savedShown()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "Setări AI", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ── AI Provider ──────────────────────────────────────────────────
            SectionTitle("Provider AI")

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AIProvider.entries.forEach { provider ->
                    ProviderRadioOption(
                        provider = provider,
                        selected = uiState.aiConfig.provider == provider,
                        onSelect = { viewModel.onProviderChange(provider) }
                    )
                }
            }

            // ── Rate Limit Tracker Card ──────────────────────────────────────
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Consum API (Rate Limits)", style = MaterialTheme.typography.labelMedium)
                    }
                    Text(
                        "Cereri minutul acesta: ${uiState.apiUsage.rpmCount} / ${uiState.apiUsage.maxRpm}\n" +
                        "Cereri astăzi: ${uiState.apiUsage.rpdCount} / ${uiState.apiUsage.maxRpd}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // ── Mock info ────────────────────────────────────────────────────
            if (uiState.aiConfig.provider == AIProvider.MOCK) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Info, null)
                        Text(
                            "Modul Demo folosește date simulate. Toate funcționalitățile " +
                            "sunt disponibile fără conexiune la internet.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // ── Gemini settings ──────────────────────────────────────────────
            if (uiState.aiConfig.provider == AIProvider.GEMINI) {
                SectionTitle("Setări Google Gemini")

                OutlinedTextField(
                    value = uiState.aiConfig.geminiModel,
                    onValueChange = viewModel::onGeminiModelChange,
                    label = { Text("Model Gemini") },
                    placeholder = { Text("gemini-2.0-flash") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = { Text("Ex: gemini-2.0-flash, gemini-1.5-flash, gemini-1.5-pro") }
                )

                // API Key — stored encrypted
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = uiState.apiKey,
                        onValueChange = viewModel::onApiKeyChange,
                        label = { Text("Gemini API Key (lasă gol pentru a păstra)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (uiState.showApiKey)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = viewModel::toggleShowApiKey) {
                                Icon(
                                    if (uiState.showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        }
                    )
                    if (uiState.apiKeyMasked.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "API key salvat: ${uiState.apiKeyMasked}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = viewModel::clearApiKey,
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) { Text("Șterge", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    Text(
                        "API key-ul este stocat criptat local pe device. " +
                        "Obține un API key gratuit de la aistudio.google.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Cloud settings ───────────────────────────────────────────────
            if (uiState.aiConfig.provider == AIProvider.CLOUD) {
                SectionTitle("Setări Cloud AI (OpenAI-compatible)")

                OutlinedTextField(
                    value = uiState.aiConfig.cloudBaseUrl,
                    onValueChange = viewModel::onCloudBaseUrlChange,
                    label = { Text("Base URL") },
                    placeholder = { Text("https://api.openai.com/v1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = uiState.aiConfig.cloudModel,
                    onValueChange = viewModel::onCloudModelChange,
                    label = { Text("Model") },
                    placeholder = { Text("gpt-4o-mini") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // API Key — stored encrypted
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = uiState.apiKey,
                        onValueChange = viewModel::onApiKeyChange,
                        label = { Text("API Key nou (lasă gol pentru a păstra)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (uiState.showApiKey)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = viewModel::toggleShowApiKey) {
                                Icon(
                                    if (uiState.showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        }
                    )
                    if (uiState.apiKeyMasked.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "API key salvat: ${uiState.apiKeyMasked}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = viewModel::clearApiKey,
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) { Text("Șterge", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    Text(
                        "⚠ API key-ul este stocat criptat local pe device. " +
                        "Nu este transmis nicăieri în afara requesturilor AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Ollama settings ──────────────────────────────────────────────
            if (uiState.aiConfig.provider == AIProvider.OLLAMA) {
                SectionTitle("Setări Ollama (server local)")

                OutlinedTextField(
                    value = uiState.aiConfig.ollamaBaseUrl,
                    onValueChange = viewModel::onOllamaBaseUrlChange,
                    label = { Text("Adresa serverului Ollama") },
                    placeholder = { Text("http://192.168.1.100:11434") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = uiState.aiConfig.ollamaModel,
                    onValueChange = viewModel::onOllamaModelChange,
                    label = { Text("Model Ollama") },
                    placeholder = { Text("llama3.2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cum se configurează Ollama:", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            "1. Instalează Ollama pe calculatorul tău (ollama.ai).\n" +
                            "2. Rulează: ollama run llama3.2\n" +
                            "3. Tabletaortaă și calculatorul trebuie să fie pe același WiFi.\n" +
                            "4. Introdu IP-ul calculatorului mai sus (ex: http://192.168.1.x:11434).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // ── Score thresholds ─────────────────────────────────────────────
            SectionTitle("Praguri de scor")

            ThresholdSlider(
                label = "Corect (≥)",
                value = uiState.scoreThresholds.correct,
                onValueChange = viewModel::onCorrectThresholdChange,
                range = 70..100
            )
            ThresholdSlider(
                label = "Aproape corect (≥)",
                value = uiState.scoreThresholds.mostlyCorrect,
                onValueChange = viewModel::onMostlyCorrectThresholdChange,
                range = 40..89
            )

            // ── Save ─────────────────────────────────────────────────────────
            Button(
                onClick = viewModel::saveSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Salvează setările")
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    HorizontalDivider()
}

@Composable
private fun ProviderRadioOption(
    provider: AIProvider,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(provider.displayName, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ThresholdSlider(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$value%", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1
        )
    }
}
