package com.example.flashcards.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.ui.theme.*
import com.example.flashcards.util.formatRelativeTime

@Composable
fun FlashcardGroupCard(
    group: FlashcardGroup,
    onStudyClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onRenameClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = GlassBluePillBorder
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassPill(text = "${group.cardCount} carduri", type = GlassPillType.BLUE)
                        if (group.lastStudiedAt != null) {
                            GlassPill(text = formatRelativeTime(group.lastStudiedAt), type = GlassPillType.SLATE)
                        }
                    }
                }

                // Three-dot menu
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opțiuni", tint = Slate400)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editează cardurile") },
                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                            onClick = { menuExpanded = false; onEditClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Redenumește") },
                            leadingIcon = { Icon(Icons.Default.DriveFileRenameOutline, null) },
                            onClick = { menuExpanded = false; onRenameClick() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Șterge", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = { menuExpanded = false; onDeleteClick() }
                        )
                    }
                }
            }

            // Progress bar if studied
            if (group.averageScore != null && group.completedSessionCount > 0) {
                Spacer(Modifier.height(12.dp))
                LinearProgressWithLabel(
                    progress = group.averageScore / 100f,
                    label = "Scor mediu"
                )
            } else if (group.cardCount > 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Neînceput",
                    style = MaterialTheme.typography.labelMedium,
                    color = com.example.flashcards.ui.theme.Slate400
                )
            }

            Spacer(Modifier.height(12.dp))

            // Action button
            Button(
                onClick = onStudyClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = group.cardCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (group.completedSessionCount > 0) "Studiază din nou" else "Începe studiul")
            }
        }
    }
}

@Composable
fun RenameGroupDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Redenumește grupul") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nume grup") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name) },
                enabled = name.isNotBlank()
            ) { Text("Salvează") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}
