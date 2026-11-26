package com.example.flashcards.ui.screens.messages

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.Message
import com.example.flashcards.domain.model.MessagePriority
import com.example.flashcards.domain.repository.MessageRepository
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.EmptyStateMessage
import com.example.flashcards.util.formatRelativeTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── ViewModel ─────────────────────────────────────────────────────────────────

data class MessagesUiState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessagesUiState())
    val uiState: StateFlow<MessagesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            messageRepository.observeAll().collect { messages ->
                _uiState.update { it.copy(messages = messages, isLoading = false) }
            }
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch { messageRepository.markAsRead(id) }
    }

    fun markAllAsRead() {
        viewModelScope.launch { messageRepository.markAllAsRead() }
    }

    fun delete(id: String) {
        viewModelScope.launch { messageRepository.delete(id) }
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun MessagesScreen(
    onBack: () -> Unit,
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val unreadCount = uiState.messages.count { !it.isRead }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Mesaje${if (unreadCount > 0) " ($unreadCount necitite)" else ""}",
                onBack = onBack,
                actions = {
                    if (unreadCount > 0) {
                        IconButton(onClick = viewModel::markAllAsRead) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Marchează toate ca citite")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.messages.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        EmptyStateMessage(message = "Nu ai mesaje noi.")
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(padding)
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        MessageCard(
                            message = message,
                            onRead = { viewModel.markAsRead(message.id) },
                            onDelete = { viewModel.delete(message.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageCard(
    message: Message,
    onRead: () -> Unit,
    onDelete: () -> Unit
) {
    val containerColor = when {
        !message.isRead && message.priority == MessagePriority.HIGH ->
            MaterialTheme.colorScheme.errorContainer
        !message.isRead -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (!message.isRead) {
                        Icon(
                            Icons.Default.Circle,
                            contentDescription = "Necitit",
                            modifier = Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = message.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (!message.isRead) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
                Row {
                    if (!message.isRead) {
                        IconButton(onClick = onRead, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.MarkEmailRead, null, modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete, null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Text(message.body, style = MaterialTheme.typography.bodyMedium)
            Text(
                formatRelativeTime(message.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
