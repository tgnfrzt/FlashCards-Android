package com.example.flashcards.ui.screens.quiz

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.model.StudySession
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.StudyRepository
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.FullScreenLoading
import com.example.flashcards.ui.components.ScoreBadge
import com.example.flashcards.ui.components.ScoreCategoryLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────────

data class QuizResultUiState(
    val isLoading: Boolean = true,
    val groupName: String = "",
    val session: StudySession? = null,
    val results: List<AnswerResult> = emptyList()
)

@HiltViewModel
class QuizResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val studyRepository: StudyRepository,
    private val groupRepository: FlashcardGroupRepository
) : ViewModel() {

    private val sessionId: Long = checkNotNull(savedStateHandle["sessionId"])
    private val groupId: Long = checkNotNull(savedStateHandle["groupId"])

    private val _uiState = MutableStateFlow(QuizResultUiState())
    val uiState: StateFlow<QuizResultUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val session = studyRepository.getSession(sessionId)
            val results = studyRepository.getResultsForSession(sessionId)
            val group = groupRepository.getById(groupId)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    session = session,
                    results = results,
                    groupName = group?.name ?: ""
                )
            }
        }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun QuizResultScreen(
    sessionId: Long,
    groupId: Long,
    onHome: () -> Unit,
    onStudyAgain: () -> Unit,
    viewModel: QuizResultViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Rezultate sesiune") }
    ) { padding ->
        when {
            uiState.isLoading -> FullScreenLoading()
            uiState.session == null -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Sesiunea nu a fost găsită.")
                }
            }
            else -> {
                val session = uiState.session!!
                val avgScore = if (uiState.results.isNotEmpty())
                    uiState.results.sumOf { it.score }.toFloat() / uiState.results.size
                else 0f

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
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(uiState.groupName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "%.0f%%".format(avgScore),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                ScoreCategoryLabel(avgScore.toInt())
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    StatItem(
                                        label = "Total",
                                        value = "${session.totalQuestions}",
                                        icon = Icons.Default.Style
                                    )
                                    StatItem(
                                        label = "Corecte",
                                        value = "${session.correctAnswers}",
                                        icon = Icons.Default.CheckCircle
                                    )
                                    StatItem(
                                        label = "Greșite",
                                        value = "${session.totalQuestions - session.correctAnswers}",
                                        icon = Icons.Default.Cancel
                                    )
                                }
                            }
                        }
                    }

                    // Individual results
                    item {
                        Text(
                            "Detalii răspunsuri",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(uiState.results) { result ->
                        ResultItemCard(result)
                    }

                    // Action buttons
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onStudyAgain,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Replay, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Studiază din nou")
                            }
                            OutlinedButton(
                                onClick = onHome,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Home, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Înapoi la grupuri")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ResultItemCard(result: AnswerResult) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Răspunsul tău: ${result.userAnswer.take(100)}",
                    style = MaterialTheme.typography.bodySmall
                )
                result.feedback?.let { fb ->
                    Text(fb, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(8.dp))
            ScoreBadge(result.score)
        }
    }
}
