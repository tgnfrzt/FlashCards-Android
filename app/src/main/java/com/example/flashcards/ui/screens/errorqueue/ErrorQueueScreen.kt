package com.example.flashcards.ui.screens.errorqueue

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.ui.components.*
import com.example.flashcards.ui.theme.*

@Composable
fun ErrorQueueScreen(
    onStartErrorQuiz: () -> Unit,
    viewModel: ErrorQueueViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.snackbarShown()
        }
    }

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AppTopBar(title = "Coada de Întrebări Greșite") },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (uiState.incorrectCards.isNotEmpty()) {
                    Surface(
                        tonalElevation = 8.dp,
                        shadowElevation = 8.dp,
                        color = GlassPanelBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${uiState.incorrectCards.size} întrebări de reînvățat",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeonRose
                            )
                            Button(
                                onClick = onStartErrorQuiz,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonRose)
                            ) {
                                Icon(Icons.Default.Refresh, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Rezolvă Acum", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when {
                    uiState.incorrectCards.isEmpty() -> {
                        EmptyStateMessage(
                            message = "Felicitări! Nu ai nicio întrebare în coada de greșeli.\n" +
                                    "Toate întrebările la care ai răspuns au fost rezolvate corect!",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Întrebări greșite la ultimele încercări:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate400
                                )
                                TextButton(onClick = { viewModel.resetAllIncorrect() }) {
                                    Text("Resetează tot", color = NeonRose)
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.incorrectCards, key = { it.id }) { card ->
                                    GlassCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        borderColor = GlassRosePillBorder
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                GlassPill(text = "De Reînvățat", type = GlassPillType.ROSE)
                                                IconButton(
                                                    onClick = { viewModel.resetCardStatus(card.id) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "Scoate din coadă",
                                                        tint = Slate400,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                card.question,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Slate100
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                "Răspuns corect:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonEmerald
                                            )
                                            Text(
                                                card.answer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Slate200
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
