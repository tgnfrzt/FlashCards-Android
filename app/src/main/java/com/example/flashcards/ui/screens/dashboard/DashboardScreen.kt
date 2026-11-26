package com.example.flashcards.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.ui.components.*
import com.example.flashcards.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onStartLearningClick: () -> Unit,
    onStartErrorQueueClick: () -> Unit,
    onManageGroupsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onImportClick: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    GlassBox(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AppTopBar(
                    title = "Panou de Învățare",
                    actions = {
                        IconButton(onClick = onImportClick) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = "Importă Document")
                        }
                        BadgedBox(
                            badge = {
                                if (uiState.unreadMessagesCount > 0) {
                                    Badge { Text(uiState.unreadMessagesCount.toString()) }
                                }
                            }
                        ) {
                            IconButton(onClick = onMessagesClick) {
                                Icon(Icons.Default.Notifications, contentDescription = "Mesaje")
                            }
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Setări")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Progress Overview Card (ScoalaRutiera / Glass Style) ─────────
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassBluePillBorder
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Stadiu Progres Învățare",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Slate100
                            )
                            GlassPill(text = "${uiState.groupCount} Lecții", type = GlassPillType.BLUE)
                        }

                        val progressRatio = if (uiState.totalCards > 0)
                            uiState.correctCards.toFloat() / uiState.totalCards else 0f

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Progres general", style = MaterialTheme.typography.bodyMedium, color = Slate400)
                                Text(
                                    "${(progressRatio * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressRatio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                color = NeonEmerald,
                                trackColor = Slate800
                            )
                        }

                        HorizontalDivider(color = GlassBorder)

                        // Live Counter Pills Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GlassStatCounter(count = uiState.correctCards, label = "Știute", dotColor = NeonEmerald)
                            GlassStatCounter(count = uiState.incorrectCards, label = "Greșite", dotColor = NeonRose)
                            GlassStatCounter(count = uiState.unsolvedCards, label = "Neîncepute", dotColor = Slate400)
                            GlassStatCounter(count = uiState.totalCards, label = "Total", dotColor = NeonBlue)
                        }
                    }
                }

                // ── Quick Action Cards ──────────────────────────────────────────
                Text(
                    "Meniu Învățare Rapidă",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )

                // 1. Începe Mediul de Învățare
                GlassActionCard(
                    title = "Începe Mediul de Învățare",
                    subtitle = "Parcurge întrebările nerezolvate din toate lecțiile",
                    icon = Icons.Default.PlayArrow,
                    accentColor = NeonBlue,
                    onClick = onStartLearningClick
                )

                // 2. Rezolvă Întrebările Greșite
                GlassActionCard(
                    title = "Rezolvă Întrebările Greșite",
                    subtitle = if (uiState.incorrectCards > 0)
                        "${uiState.incorrectCards} întrebări așteaptă să fie reînvățate"
                    else "Nicio întrebare greșită în coadă!",
                    icon = Icons.Default.Refresh,
                    accentColor = NeonRose,
                    enabled = uiState.incorrectCards > 0,
                    onClick = onStartErrorQueueClick
                )

                // 3. Importă Document Nou
                GlassActionCard(
                    title = "Importă Document Nou (PDF / DOCX)",
                    subtitle = "Generează automat flashcarduri cu AI dintr-un fișier",
                    icon = Icons.Default.Add,
                    accentColor = NeonEmerald,
                    onClick = onImportClick
                )

                // 4. Gestionare Lecții
                GlassActionCard(
                    title = "Colecții & Selectare Lecții",
                    subtitle = "Selectează cu bifa lecțiile pe care vrei să le înveți azi",
                    icon = Icons.Default.Folder,
                    accentColor = NeonCyan,
                    onClick = onManageGroupsClick
                )
            }
        }
    }
}

@Composable
private fun GlassActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = if (enabled) onClick else null,
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (enabled) accentColor.copy(alpha = 0.3f) else GlassBorder
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = if (enabled) accentColor else Slate400)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Slate100)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate400)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = accentColor)
        }
    }
}
