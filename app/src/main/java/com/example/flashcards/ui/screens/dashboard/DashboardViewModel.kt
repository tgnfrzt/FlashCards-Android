package com.example.flashcards.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.domain.repository.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class DashboardUiState(
    val totalCards: Int = 0,
    val correctCards: Int = 0,
    val incorrectCards: Int = 0,
    val unsolvedCards: Int = 0,
    val groupCount: Int = 0,
    val unreadMessagesCount: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    flashcardRepository: FlashcardRepository,
    groupRepository: FlashcardGroupRepository,
    messageRepository: MessageRepository
) : ViewModel() {

    private val cardStatsFlow = combine(
        flashcardRepository.observeTotalCardCount(),
        flashcardRepository.observeCorrectCardCount(),
        flashcardRepository.observeIncorrectCardCount(),
        flashcardRepository.observeUnsolvedCardCount()
    ) { total, correct, incorrect, unsolved ->
        Triple(total, correct, Pair(incorrect, unsolved))
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        cardStatsFlow,
        groupRepository.observeAll(),
        messageRepository.observeUnreadCount()
    ) { stats, groups, unread ->
        val (total, correct, pair) = stats
        val (incorrect, unsolved) = pair
        DashboardUiState(
            totalCards = total,
            correctCards = correct,
            incorrectCards = incorrect,
            unsolvedCards = unsolved,
            groupCount = groups.size,
            unreadMessagesCount = unread,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}
