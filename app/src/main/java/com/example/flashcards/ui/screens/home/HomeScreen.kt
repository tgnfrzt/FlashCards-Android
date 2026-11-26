package com.example.flashcards.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onImportClick: () -> Unit,
    onGroupClick: (Long) -> Unit,
    onStudyClick: (Long) -> Unit,
    onStatsClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onManageGroupsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.snackbarShown()
        }
    }

    // Confirm delete dialog
    uiState.groupToDelete?.let { group ->
        ConfirmDeleteDialog(
            itemName = group.name,
            onConfirm = { viewModel.confirmDelete() },
            onDismiss = { viewModel.cancelDelete() }
        )
    }

    // Rename dialog
    uiState.groupToRename?.let { groupToRename ->
        RenameGroupDialog(
            currentName = groupToRename.name,
            onConfirm = { newName -> viewModel.confirmRename(newName) },
            onDismiss = { viewModel.cancelRename() }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Flashcards",
                actions = {
                    IconButton(onClick = onManageGroupsClick) {
                        Icon(Icons.Default.Folder, contentDescription = "Gestionare Grupuri")
                    }
                    // Messages bell with badge
                    BadgedBox(
                        badge = {
                            if (uiState.unreadMessageCount > 0) {
                                Badge { Text(uiState.unreadMessageCount.toString()) }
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onImportClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Importă document") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {
            when {
                uiState.isLoading -> FullScreenLoading()
                uiState.groups.isEmpty() -> {
                    EmptyStateMessage(
                        message = "Nu ai niciun grup de flashcarduri.\nApasă butonul + pentru a importa un document.",
                        modifier = Modifier.align(Alignment.Center),
                        action = {
                            Button(onClick = onImportClick) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Importă document")
                            }
                        }
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 96.dp // space for FAB
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.groups, key = { it.id }) { group ->
                            FlashcardGroupCard(
                                group = group,
                                onStudyClick = { onStudyClick(group.id) },
                                onEditClick = { onGroupClick(group.id) },
                                onDeleteClick = { viewModel.requestDelete(group) },
                                onRenameClick = { viewModel.requestRename(group) }
                            )
                        }
                    }
                }
            }
        }
    }
}
