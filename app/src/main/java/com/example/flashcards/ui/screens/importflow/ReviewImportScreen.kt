package com.example.flashcards.ui.screens.importflow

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.ui.components.*

@Composable
fun ReviewImportScreen(
    initialGroupName: String,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: ReviewImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.savedGroupId) {
        uiState.savedGroupId?.let { onSaved(it) }
    }

    uiState.error?.let { err ->
        ErrorDialog(message = err, onDismiss = { viewModel.errorShown() })
    }

    if (uiState.isSaving) LoadingDialog("Se salvează cardurile...")

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Revizuiește cardurile",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = { viewModel.save() },
                        enabled = uiState.cards.isNotEmpty() && !uiState.isSaving,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) { Text("Salvează") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding)
        ) {
            // Group name field
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.wasTextTruncated) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    "Documentul era prea mare și a fost trunchiat. " +
                                    "Unele conținuturi pot lipsi.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = uiState.groupName,
                        onValueChange = viewModel::onGroupNameChange,
                        label = { Text("Numele grupului") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Folder, null) }
                    )
                    Text(
                        "${uiState.cards.size} carduri generate",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // Cards
            itemsIndexed(uiState.cards, key = { i, _ -> i }) { index, card ->
                ReviewCardItem(
                    index = index,
                    card = card,
                    isEditing = uiState.editingIndex == index,
                    onEditClick = { viewModel.startEditing(index) },
                    onDeleteClick = { viewModel.deleteCard(index) },
                    onSave = { q, a, h -> viewModel.updateCard(index, q, a, h) },
                    onCancelEdit = { viewModel.cancelEditing() }
                )
            }

            // Add card button
            item {
                OutlinedButton(
                    onClick = { viewModel.addBlankCard() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Adaugă card manual")
                }
            }

            // Save button
            item {
                Button(
                    onClick = { viewModel.save() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.cards.isNotEmpty() && !uiState.isSaving
                ) {
                    Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Salvează ${uiState.cards.size} carduri")
                }
            }
        }
    }
}

@Composable
private fun ReviewCardItem(
    index: Int,
    card: GeneratedFlashcard,
    isEditing: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onSave: (String, String, String?) -> Unit,
    onCancelEdit: () -> Unit
) {
    var editQuestion by remember(index, isEditing) { mutableStateOf(card.question) }
    var editAnswer by remember(index, isEditing) { mutableStateOf(card.answer) }
    var editHint by remember(index, isEditing) { mutableStateOf(card.hint ?: "") }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isEditing) {
                OutlinedTextField(
                    value = editQuestion,
                    onValueChange = { editQuestion = it },
                    label = { Text("Întrebare") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = editAnswer,
                    onValueChange = { editAnswer = it },
                    label = { Text("Răspuns") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = editHint,
                    onValueChange = { editHint = it },
                    label = { Text("Indiciu (opțional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancelEdit) { Text("Anulează") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(editQuestion, editAnswer, editHint.ifBlank { null }) },
                        enabled = editQuestion.isNotBlank() && editAnswer.isNotBlank()
                    ) { Text("Salvează") }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Î: ${card.question}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "R: ${card.answer}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!card.hint.isNullOrBlank()) {
                            Text(
                                "Indiciu: ${card.hint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, "Editează", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Delete, "Șterge",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
