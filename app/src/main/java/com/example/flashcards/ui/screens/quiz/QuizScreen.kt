package com.example.flashcards.ui.screens.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.domain.model.ScoreCategory
import com.example.flashcards.ui.components.*
import com.example.flashcards.ui.theme.*

@Composable
fun QuizScreen(
    groupId: Long,
    onBack: () -> Unit,
    onSessionComplete: (Long) -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isComplete, uiState.sessionId) {
        if (uiState.isComplete && uiState.sessionId != null) {
            onSessionComplete(uiState.sessionId!!)
        }
    }

    uiState.error?.let { err ->
        ErrorDialog(
            message = err,
            onDismiss = { viewModel.errorShown(); if (uiState.cards.isEmpty()) onBack() }
        )
    }

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = "Sesiune Învățare",
                    onBack = onBack,
                    actions = {
                        if (uiState.totalCards > 0) {
                            Text(
                                "${uiState.currentIndex + 1} / ${uiState.totalCards}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        }
                    }
                )
            }
        ) { padding ->
            when {
                uiState.isLoading -> FullScreenLoading("Se pregătesc cardurile...")
                uiState.currentCard == null && !uiState.isLoading -> {
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        EmptyStateMessage(
                            message = "Nu există carduri disponibile.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                else -> {
                    val card = uiState.currentCard ?: return@Scaffold
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Progress bar
                        LinearProgressIndicator(
                            progress = { (uiState.currentIndex + 1).toFloat() / uiState.totalCards },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = NeonBlue,
                            trackColor = Slate800
                        )

                        // 3D Flip Card Component
                        FlipFlashcard(
                            card = card,
                            categoryName = "Sesiune Activă",
                            onMarkKnown = viewModel::markKnown,
                            onMarkRepeat = viewModel::markRepeat
                        )

                        // Answer Input Field
                        OutlinedTextField(
                            value = uiState.userAnswer,
                            onValueChange = viewModel::onAnswerChange,
                            label = { Text("Scrie răspunsul tău (sau folosește opțiunile de mai sus)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 100.dp),
                            minLines = 3,
                            maxLines = 6,
                            enabled = uiState.evaluation == null,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = GlassPanelBg,
                                unfocusedContainerColor = GlassPanelBg,
                                disabledContainerColor = GlassPanelBg,
                                focusedBorderColor = NeonBlue,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = Slate100,
                                unfocusedTextColor = Slate100
                            )
                        )

                        // Check Button or Evaluation Result
                        if (uiState.evaluation == null) {
                            Button(
                                onClick = viewModel::checkAnswer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                enabled = uiState.userAnswer.isNotBlank() && !uiState.isEvaluating
                            ) {
                                if (uiState.isEvaluating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Se evaluează cu AI/Local...")
                                } else {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Verifică Răspunsul Scris", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            val eval = uiState.evaluation!!
                            val category = ScoreCategory.fromScore(eval.score)
                            val borderColor = when (category) {
                                ScoreCategory.CORRECT        -> NeonEmerald
                                ScoreCategory.MOSTLY_CORRECT -> NeonEmerald
                                ScoreCategory.PARTIAL        -> NeonAmber
                                ScoreCategory.INCORRECT      -> NeonRose
                            }

                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = borderColor
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ScoreBadge(eval.score)
                                        ScoreCategoryLabel(eval.score)
                                    }
                                    Text(
                                        text = eval.feedback,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Slate100
                                    )
                                }
                            }

                            Button(
                                onClick = viewModel::nextCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue)
                            ) {
                                val isLast = uiState.currentIndex + 1 >= uiState.totalCards
                                Icon(
                                    if (isLast) Icons.Default.DoneAll else Icons.AutoMirrored.Filled.ArrowForward,
                                    null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isLast) "Finalizează Sesiunea" else "Următoarea Întrebare", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
