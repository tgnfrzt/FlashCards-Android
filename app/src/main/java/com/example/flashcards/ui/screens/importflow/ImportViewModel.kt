package com.example.flashcards.ui.screens.importflow

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.data.ImportStateHolder
import com.example.flashcards.data.ai.model.GeneratedFlashcard
import com.example.flashcards.domain.usecase.ImportDocumentUseCase
import com.example.flashcards.domain.usecase.SaveImportedFlashcardsUseCase
import com.example.flashcards.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── Import ────────────────────────────────────────────────────────────────────

data class ImportUiState(
    val isLoading: Boolean = false,
    val loadingMessage: String = "",
    val error: String? = null,
    val navigateToReview: Boolean = false
)

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val importDocumentUseCase: ImportDocumentUseCase,
    private val stateHolder: ImportStateHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    fun importDocument(uri: Uri, fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = "Se procesează documentul cu AI...", error = null) }

            val result = importDocumentUseCase(uri, fileName)

            when (result) {
                is AppResult.Success -> {
                    val data = result.data
                    val suggestedName = fileName
                        .substringBeforeLast('.')
                        .replace(Regex("[_\\-]+"), " ")
                        .trim()
                        .replaceFirstChar { it.uppercase() }
                        .take(60)
                        .ifBlank { "Grup nou" }
                    stateHolder.set(data.generatedCards, suggestedName, data.wasTextTruncated)
                    _uiState.update { it.copy(isLoading = false, navigateToReview = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun errorShown() = _uiState.update { it.copy(error = null) }
    fun navigationHandled() = _uiState.update { it.copy(navigateToReview = false) }
}

// ── Review ────────────────────────────────────────────────────────────────────

data class ReviewImportUiState(
    val groupName: String = "",
    val cards: List<GeneratedFlashcard> = emptyList(),
    val wasTextTruncated: Boolean = false,
    val isSaving: Boolean = false,
    val savedGroupId: Long? = null,
    val error: String? = null,
    val editingIndex: Int? = null   // which card is currently in edit mode
)

@HiltViewModel
class ReviewImportViewModel @Inject constructor(
    private val saveImportedFlashcards: SaveImportedFlashcardsUseCase,
    private val stateHolder: ImportStateHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewImportUiState())
    val uiState: StateFlow<ReviewImportUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                groupName = stateHolder.suggestedGroupName,
                cards = stateHolder.pendingCards.toMutableList(),
                wasTextTruncated = stateHolder.wasTextTruncated
            )
        }
    }

    fun onGroupNameChange(name: String) = _uiState.update { it.copy(groupName = name) }

    fun updateCard(index: Int, question: String, answer: String, hint: String? = null) {
        val updated = _uiState.value.cards.toMutableList()
        if (index in updated.indices) {
            updated[index] = GeneratedFlashcard(question = question, answer = answer, hint = hint)
            _uiState.update { it.copy(cards = updated, editingIndex = null) }
        }
    }

    fun deleteCard(index: Int) {
        val updated = _uiState.value.cards.toMutableList()
        if (index in updated.indices) {
            updated.removeAt(index)
            _uiState.update { it.copy(cards = updated) }
        }
    }

    fun addBlankCard() {
        val updated = _uiState.value.cards.toMutableList()
        updated.add(GeneratedFlashcard(question = "", answer = ""))
        _uiState.update { it.copy(cards = updated, editingIndex = updated.lastIndex) }
    }

    fun startEditing(index: Int) = _uiState.update { it.copy(editingIndex = index) }
    fun cancelEditing() = _uiState.update { it.copy(editingIndex = null) }

    fun save() {
        val state = _uiState.value
        val validCards = state.cards.filter { it.question.isNotBlank() && it.answer.isNotBlank() }
        if (validCards.isEmpty()) {
            _uiState.update { it.copy(error = "Nu există carduri valide de salvat.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = saveImportedFlashcards(groupName = state.groupName, cards = validCards)
            when (result) {
                is AppResult.Success -> {
                    stateHolder.clear()
                    _uiState.update { it.copy(isSaving = false, savedGroupId = result.data) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, error = result.message) }
                }
            }
        }
    }

    fun errorShown() = _uiState.update { it.copy(error = null) }
}
