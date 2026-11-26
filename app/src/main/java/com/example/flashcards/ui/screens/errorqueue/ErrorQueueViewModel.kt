package com.example.flashcards.ui.screens.errorqueue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.repository.FlashcardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ErrorQueueUiState(
    val incorrectCards: List<Flashcard> = emptyList(),
    val isLoading: Boolean = true,
    val snackbarMessage: String? = null
)

@HiltViewModel
class ErrorQueueViewModel @Inject constructor(
    private val flashcardRepository: FlashcardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ErrorQueueUiState())
    val uiState: StateFlow<ErrorQueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            flashcardRepository.observeIncorrectCards().collect { list ->
                _uiState.update { it.copy(incorrectCards = list, isLoading = false) }
            }
        }
    }

    fun resetCardStatus(cardId: Long) {
        viewModelScope.launch {
            flashcardRepository.updateCardStatus(cardId, "UNSOLVED", null)
            _uiState.update { it.copy(snackbarMessage = "Întrebarea a fost scoasă din coada de greșeli.") }
        }
    }

    fun resetAllIncorrect() {
        viewModelScope.launch {
            flashcardRepository.resetAllStatus()
            _uiState.update { it.copy(snackbarMessage = "Toate întrebările greșite au fost resetate.") }
        }
    }

    fun snackbarShown() = _uiState.update { it.copy(snackbarMessage = null) }
}
