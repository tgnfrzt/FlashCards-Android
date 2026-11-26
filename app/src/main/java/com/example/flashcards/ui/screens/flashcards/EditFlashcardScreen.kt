package com.example.flashcards.ui.screens.flashcards

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.ErrorDialog
import com.example.flashcards.ui.components.LoadingDialog

@Composable
fun EditFlashcardScreen(
    groupId: Long,
    cardId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditFlashcardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    if (uiState.isLoading) LoadingDialog("Se salvează...")

    uiState.error?.let { err ->
        ErrorDialog(message = err, onDismiss = { viewModel.errorShown() })
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (uiState.isEditMode) "Editează card" else "Card nou",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Întrebare", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = uiState.question,
                onValueChange = viewModel::onQuestionChange,
                label = { Text("Scrie întrebarea") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 8
            )

            Text("Răspuns", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = uiState.answer,
                onValueChange = viewModel::onAnswerChange,
                label = { Text("Scrie răspunsul corect") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 12
            )

            Text("Indiciu (opțional)", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = uiState.hint,
                onValueChange = viewModel::onHintChange,
                label = { Text("Scrie un indiciu ajutător scurt") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Status Rezolvare (ScoalaRutiera)", style = MaterialTheme.typography.titleMedium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = uiState.status == "UNSOLVED",
                    onClick = { viewModel.onStatusChange("UNSOLVED") },
                    label = { Text("Nerezolvat") }
                )
                FilterChip(
                    selected = uiState.status == "CORRECT",
                    onClick = { viewModel.onStatusChange("CORRECT") },
                    label = { Text("Corect") }
                )
                FilterChip(
                    selected = uiState.status == "INCORRECT",
                    onClick = { viewModel.onStatusChange("INCORRECT") },
                    label = { Text("Greșit") }
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = viewModel::save,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.question.isNotBlank() && uiState.answer.isNotBlank() && !uiState.isLoading
            ) {
                Text(if (uiState.isEditMode) "Actualizează" else "Adaugă card")
            }
        }
    }
}
