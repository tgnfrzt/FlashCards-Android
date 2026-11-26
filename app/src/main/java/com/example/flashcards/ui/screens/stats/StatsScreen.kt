package com.example.flashcards.ui.screens.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.model.StudySession
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.StudyRepository
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.FullScreenLoading
import com.example.flashcards.ui.components.LinearProgressWithLabel
import com.example.flashcards.util.formatDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────────

data class StatsUiState(
    val isLoading: Boolean = true,
    val group: FlashcardGroup? = null,
    val sessions: List<StudySession> = emptyList(),
    val averageScore: Float? = null,
    val totalCorrect: Int = 0,
    val totalAnswered: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val studyRepository: StudyRepository,
    private val groupRepository: FlashcardGroupRepository
) : ViewModel() {

    private val groupId: Long = checkNotNull(savedStateHandle["groupId"])

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val group = groupRepository.getById(groupId)
            studyRepository.observeSessionsForGroup(groupId).collect { sessions ->
                val completed = sessions.filter { it.isCompleted }
                val avgScore = if (completed.isNotEmpty())
                    completed.sumOf { it.averageScore.toDouble() }.toFloat() / completed.size
                else null
                val totalAnswered = completed.sumOf { it.totalQuestions }
                val totalCorrect = completed.sumOf { it.correctAnswers }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        group = group,
                        sessions = completed.sortedByDescending { s -> s.startedAt },
                        averageScore = avgScore,
                        totalCorrect = totalCorrect,
                        totalAnswered = totalAnswered
                    )
                }
            }
        }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun StatsScreen(
    groupId: Long,
    onBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.group?.name?.let { "Statistici — $it" } ?: "Statistici",
                onBack = onBack
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> FullScreenLoading()
            uiState.sessions.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.BarChart, null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Nu există sesiuni de studiu înregistrate.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(padding)
                ) {
                    // Summary card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("Sumar general", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    SummaryStatItem("Sesiuni", "${uiState.sessions.size}")
                                    SummaryStatItem("Răspunsuri", "${uiState.totalAnswered}")
                                    SummaryStatItem("Corecte", "${uiState.totalCorrect}")
                                }
                                uiState.averageScore?.let { avg ->
                                    LinearProgressWithLabel(
                                        progress = avg / 100f,
                                        label = "Scor mediu general: %.0f%%".format(avg)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Istoric sesiuni (${uiState.sessions.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    items(uiState.sessions) { session ->
                        SessionHistoryCard(session)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SessionHistoryCard(session: StudySession) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    formatDate(session.startedAt),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "${session.correctAnswers}/${session.totalQuestions} corecte",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "%.0f%%".format(session.averageScore),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
