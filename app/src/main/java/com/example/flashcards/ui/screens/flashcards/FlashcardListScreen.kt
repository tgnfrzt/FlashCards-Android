package com.example.flashcards.ui.screens.flashcards

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.ui.components.*

@Composable
fun FlashcardListScreen(
    groupId: Long,
    onBack: () -> Unit,
    onStudyClick: () -> Unit,
    onAddCard: () -> Unit,
    onEditCard: (Long) -> Unit,
    onStatsClick: () -> Unit,
    viewModel: FlashcardListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.snackbarShown()
        }
    }

    uiState.cardToDelete?.let { card ->
        ConfirmDeleteDialog(
            itemName = "cardul cu întrebarea: \"${card.question.take(40)}\"",
            onConfirm = { viewModel.confirmDelete() },
            onDismiss = { viewModel.cancelDelete() }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = uiState.group?.name ?: "Carduri",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.resetCollectionStatus() }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Resetează Progres Colecție")
                    }
                    IconButton(onClick = onStatsClick) {
                        Icon(Icons.Default.BarChart, contentDescription = "Statistici")
                    }
                    IconButton(onClick = onStudyClick, enabled = uiState.cards.isNotEmpty()) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Studiază")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCard) {
                Icon(Icons.Default.Add, contentDescription = "Adaugă card")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> FullScreenLoading()
            uiState.cards.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    EmptyStateMessage(
                        message = "Nu există carduri în acest grup.\nApasă + pentru a adăuga primul card.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(padding)
                ) {
                    item {
                        // Summary chip row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text("${uiState.cards.size} carduri") }
                            )
                            if (uiState.cards.isNotEmpty()) {
                                Button(
                                    onClick = onStudyClick,
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Text("Studiază", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    itemsIndexed(uiState.cards, key = { _, c -> c.id }) { index, card ->
                        FlashcardItemCard(
                            index = index + 1,
                            card = card,
                            onEdit = { onEditCard(card.id) },
                            onDelete = { viewModel.requestDelete(card) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardItemCard(
    index: Int,
    card: Flashcard,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$index. ${card.question}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = card.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Edit, "Editează", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Default.Delete, "Șterge",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            if (card.question.length + card.answer.length > 120) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.align(Alignment.End),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(if (expanded) "Restrânge" else "Extinde", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
