package com.example.flashcards.ui.screens.flashcards

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.model.FlashcardGroup
import com.example.flashcards.domain.repository.FlashcardGroupRepository
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.domain.usecase.ManageFlashcardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── List ViewModel ────────────────────────────────────────────────────────────

data class FlashcardListUiState(
    val group: FlashcardGroup? = null,
    val cards: List<Flashcard> = emptyList(),
    val isLoading: Boolean = true,
    val cardToDelete: Flashcard? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class FlashcardListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val flashcardRepository: FlashcardRepository,
    private val groupRepository: FlashcardGroupRepository,
    private val manageFlashcards: ManageFlashcardsUseCase
) : ViewModel() {

    private val groupId: Long = checkNotNull(savedStateHandle["groupId"])

    private val _uiState = MutableStateFlow(FlashcardListUiState())
    val uiState: StateFlow<FlashcardListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                flashcardRepository.observeByGroup(groupId),
                flow { emit(groupRepository.getById(groupId)) }
            ) { cards, group ->
                _uiState.update { it.copy(cards = cards, group = group, isLoading = false) }
            }.collect()
        }
    }

    fun requestDelete(card: Flashcard) = _uiState.update { it.copy(cardToDelete = card) }
    fun cancelDelete() = _uiState.update { it.copy(cardToDelete = null) }

    fun confirmDelete() {
        val card = _uiState.value.cardToDelete ?: return
        viewModelScope.launch {
            manageFlashcards.deleteCard(card.id)
            _uiState.update { it.copy(cardToDelete = null, snackbarMessage = "Card șters") }
        }
    }

    fun resetCollectionStatus() {
        viewModelScope.launch {
            flashcardRepository.resetGroupStatus(groupId)
            _uiState.update { it.copy(snackbarMessage = "Progresul colecției a fost resetat de la zero.") }
        }
    }

    fun snackbarShown() = _uiState.update { it.copy(snackbarMessage = null) }
}

// ── Edit ViewModel ────────────────────────────────────────────────────────────

data class EditFlashcardUiState(
    val question: String = "",
    val answer: String = "",
    val hint: String = "",
    val status: String = "UNSOLVED",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false
)

@HiltViewModel
class EditFlashcardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val flashcardRepository: FlashcardRepository,
    private val manageFlashcards: ManageFlashcardsUseCase
) : ViewModel() {

    private val groupId: Long = checkNotNull(savedStateHandle["groupId"])
    private val cardId: Long? = savedStateHandle.get<Long>("cardId")?.takeIf { it != -1L }

    private val _uiState = MutableStateFlow(EditFlashcardUiState(isEditMode = cardId != null))
    val uiState: StateFlow<EditFlashcardUiState> = _uiState.asStateFlow()

    init {
        cardId?.let { id ->
            viewModelScope.launch {
                val card = flashcardRepository.getById(id)
                card?.let { c ->
                    _uiState.update {
                        it.copy(
                            question = c.question,
                            answer = c.answer,
                            hint = c.hint ?: "",
                            status = c.status
                        )
                    }
                }
            }
        }
    }

    fun onQuestionChange(v: String) = _uiState.update { it.copy(question = v) }
    fun onAnswerChange(v: String) = _uiState.update { it.copy(answer = v) }
    fun onHintChange(v: String) = _uiState.update { it.copy(hint = v) }
    fun onStatusChange(v: String) = _uiState.update { it.copy(status = v) }

    fun save() {
        val state = _uiState.value
        if (state.question.isBlank() || state.answer.isBlank()) {
            _uiState.update { it.copy(error = "Întrebarea și răspunsul nu pot fi goale.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val cleanHint = state.hint.trim().ifBlank { null }
            val result = if (cardId != null) {
                val existing = flashcardRepository.getById(cardId)
                if (existing != null) {
                    manageFlashcards.updateCard(
                        existing.copy(
                            question = state.question.trim(),
                            answer = state.answer.trim(),
                            hint = cleanHint,
                            status = state.status
                        )
                    )
                } else {
                    manageFlashcards.addCard(groupId, state.question, state.answer)
                }
            } else {
                manageFlashcards.addCard(groupId, state.question, state.answer)
            }
            if (result.isSuccess) {
                _uiState.update { it.copy(isSaved = true, isLoading = false) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Nu s-a putut salva cardul.") }
            }
        }
    }

    fun errorShown() = _uiState.update { it.copy(error = null) }
}
