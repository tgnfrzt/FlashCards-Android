package com.example.flashcards.ui.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.data.local.database.dao.FlashcardDao
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageGroupsUiState(
    val groups: List<FlashcardGroup> = emptyList(),
    val isLoading: Boolean = true,
    val selectedGroupIdsForStudy: Set<Long> = emptySet(),
    val groupToRename: FlashcardGroup? = null,
    val groupToDelete: FlashcardGroup? = null,
    val groupToMerge: FlashcardGroup? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class ManageGroupsViewModel @Inject constructor(
    private val groupRepository: FlashcardGroupRepository,
    private val flashcardDao: FlashcardDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageGroupsUiState())
    val uiState: StateFlow<ManageGroupsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            groupRepository.observeAll().collect { list ->
                _uiState.update { it.copy(groups = list, isLoading = false) }
            }
        }
    }

    fun toggleStudySelection(groupId: Long) {
        _uiState.update { state ->
            val updated = state.selectedGroupIdsForStudy.toMutableSet()
            if (updated.contains(groupId)) {
                updated.remove(groupId)
            } else {
                updated.add(groupId)
            }
            state.copy(selectedGroupIdsForStudy = updated)
        }
    }

    fun selectAllForStudy() {
        _uiState.update { state ->
            state.copy(selectedGroupIdsForStudy = state.groups.map { it.id }.toSet())
        }
    }

    fun clearStudySelection() {
        _uiState.update { it.copy(selectedGroupIdsForStudy = emptySet()) }
    }

    fun requestRename(group: FlashcardGroup) = _uiState.update { it.copy(groupToRename = group) }
    fun cancelRename() = _uiState.update { it.copy(groupToRename = null) }

    fun confirmRename(newName: String) {
        val group = _uiState.value.groupToRename ?: return
        viewModelScope.launch {
            groupRepository.rename(group.id, newName)
            _uiState.update { it.copy(groupToRename = null, snackbarMessage = "Grup redenumit în $newName") }
        }
    }

    fun requestDelete(group: FlashcardGroup) = _uiState.update { it.copy(groupToDelete = group) }
    fun cancelDelete() = _uiState.update { it.copy(groupToDelete = null) }

    fun confirmDelete() {
        val group = _uiState.value.groupToDelete ?: return
        viewModelScope.launch {
            groupRepository.delete(group.id)
            _uiState.update { it.copy(groupToDelete = null, snackbarMessage = "Grupul ${group.name} a fost șters.") }
        }
    }

    fun createGroup(name: String, onCreated: (Long) -> Unit = {}) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = groupRepository.create(name.trim(), null)
            _uiState.update { it.copy(snackbarMessage = "Grupul '${name.trim()}' a fost creat.") }
            onCreated(id)
        }
    }

    fun requestMerge(group: FlashcardGroup) = _uiState.update { it.copy(groupToMerge = group) }
    fun cancelMerge() = _uiState.update { it.copy(groupToMerge = null) }

    fun confirmMerge(targetGroupId: Long) {
        val source = _uiState.value.groupToMerge ?: return
        viewModelScope.launch {
            flashcardDao.mergeGroups(source.id, targetGroupId)
            groupRepository.delete(source.id)
            _uiState.update { it.copy(groupToMerge = null, snackbarMessage = "Grupul a fost comasat cu succes.") }
        }
    }

    fun snackbarShown() = _uiState.update { it.copy(snackbarMessage = null) }
}
