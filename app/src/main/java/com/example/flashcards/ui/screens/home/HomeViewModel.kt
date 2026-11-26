package com.example.flashcards.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.MessageRepository
import com.example.flashcards.domain.usecase.GetGroupsWithStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val groups: List<FlashcardGroup> = emptyList(),
    val isLoading: Boolean = true,
    val unreadMessageCount: Int = 0,
    val groupToDelete: FlashcardGroup? = null,
    val groupToRename: FlashcardGroup? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getGroupsWithStats: GetGroupsWithStatsUseCase,
    private val groupRepository: FlashcardGroupRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getGroupsWithStats(),
                messageRepository.observeUnreadCount()
            ) { groups, unread ->
                _uiState.update {
                    it.copy(groups = groups, isLoading = false, unreadMessageCount = unread)
                }
            }.collect()
        }
    }

    fun requestDelete(group: FlashcardGroup) {
        _uiState.update { it.copy(groupToDelete = group) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(groupToDelete = null) }
    }

    fun confirmDelete() {
        val group = _uiState.value.groupToDelete ?: return
        viewModelScope.launch {
            groupRepository.delete(group.id)
            _uiState.update {
                it.copy(
                    groupToDelete = null,
                    snackbarMessage = "\"${group.name}\" a fost șters"
                )
            }
        }
    }

    fun requestRename(group: FlashcardGroup) {
        _uiState.update { it.copy(groupToRename = group) }
    }

    fun cancelRename() {
        _uiState.update { it.copy(groupToRename = null) }
    }

    fun confirmRename(newName: String) {
        val group = _uiState.value.groupToRename ?: return
        viewModelScope.launch {
            groupRepository.rename(group.id, newName)
            _uiState.update { it.copy(groupToRename = null, snackbarMessage = "Grup redenumit") }
        }
    }

    fun snackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
