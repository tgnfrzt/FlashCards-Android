package com.example.flashcards.ui.screens.groups

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.ConfirmDeleteDialog
import com.example.flashcards.ui.components.RenameGroupDialog
import com.example.flashcards.ui.theme.NeonBlue

@Composable
fun ManageGroupsScreen(
    onBack: () -> Unit,
    onStartMultiQuiz: (List<Long>) -> Unit,
    onGroupClick: (Long) -> Unit = {},
    onImportClick: () -> Unit = {},
    viewModel: ManageGroupsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.snackbarShown()
        }
    }

    uiState.groupToDelete?.let { groupToDelete ->
        ConfirmDeleteDialog(
            itemName = groupToDelete.name,
            onConfirm = { viewModel.confirmDelete() },
            onDismiss = { viewModel.cancelDelete() }
        )
    }

    uiState.groupToRename?.let { groupToRename ->
        RenameGroupDialog(
            currentName = groupToRename.name,
            onConfirm = { newName -> viewModel.confirmRename(newName) },
            onDismiss = { viewModel.cancelRename() }
        )
    }

    if (showCreateDialog) {
        RenameGroupDialog(
            currentName = "",
            onConfirm = { newName ->
                showCreateDialog = false
                viewModel.createGroup(newName) { newGroupId ->
                    onGroupClick(newGroupId)
                }
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    uiState.groupToMerge?.let { sourceGroup ->
        MergeGroupDialog(
            sourceGroup = sourceGroup,
            availableTargetGroups = uiState.groups.filter { it.id != sourceGroup.id },
            onConfirm = { targetId -> viewModel.confirmMerge(targetId) },
            onDismiss = { viewModel.cancelMerge() }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Gestionare Grupuri",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = "Grup nou manual")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onImportClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Importă Document") },
                containerColor = NeonBlue,
                contentColor = Color.White
            )
        },
        bottomBar = {
            if (uiState.selectedGroupIdsForStudy.isNotEmpty()) {
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${uiState.selectedGroupIdsForStudy.size} grupuri selectate",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = {
                                onStartMultiQuiz(uiState.selectedGroupIdsForStudy.toList())
                            }
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Începe Quiz Multi-Lecții")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Bifează grupurile pentru studiu sau apasă pe un grup pentru carduri:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.selectAllForStudy() }) {
                    Text("Selectează tot")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.groups, key = { it.id }) { group ->
                    val isSelected = uiState.selectedGroupIdsForStudy.contains(group.id)
                    Card(
                        onClick = { onGroupClick(group.id) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { viewModel.toggleStudySelection(group.id) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(group.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${group.cardCount} carduri",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.requestMerge(group) }) {
                                Icon(Icons.Default.MergeType, contentDescription = "Comasează")
                            }
                            IconButton(onClick = { viewModel.requestRename(group) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Redenumește")
                            }
                            IconButton(onClick = { viewModel.requestDelete(group) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Șterge")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MergeGroupDialog(
    sourceGroup: FlashcardGroup,
    availableTargetGroups: List<FlashcardGroup>,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTargetId by remember { mutableStateOf(availableTargetGroups.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comasează grupul") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mută toate cardurile din '${sourceGroup.name}' în:")
                availableTargetGroups.forEach { target ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTargetId == target.id,
                            onClick = { selectedTargetId = target.id }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(target.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    selectedTargetId?.let { onConfirm(it) }
                },
                enabled = selectedTargetId != null
            ) { Text("Comasează") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anulează") }
        }
    )
}
