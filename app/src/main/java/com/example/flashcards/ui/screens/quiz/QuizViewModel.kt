package com.example.flashcards.ui.screens.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.data.ai.model.EvaluationResult
import com.example.flashcards.domain.model.AnswerResult
import com.example.flashcards.domain.model.Flashcard
import com.example.flashcards.domain.repository.FlashcardRepository
import com.example.flashcards.domain.usecase.EvaluateAnswerUseCase
import com.example.flashcards.domain.usecase.StudySessionUseCase
import com.example.flashcards.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val isLoading: Boolean = true,
    val currentCard: Flashcard? = null,
    val currentIndex: Int = 0,
    val totalCards: Int = 0,
    val userAnswer: String = "",
    val isEvaluating: Boolean = false,
    val evaluation: EvaluationResult? = null,
    val sessionId: Long? = null,
    val isComplete: Boolean = false,
    val error: String? = null,
    val cards: List<Flashcard> = emptyList(),
    val results: List<AnswerResult> = emptyList()
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val studySessionUseCase: StudySessionUseCase,
    private val evaluateAnswerUseCase: EvaluateAnswerUseCase,
    private val flashcardRepository: FlashcardRepository
) : ViewModel() {

    private val rawGroupId: String = checkNotNull(savedStateHandle["groupId"])
    private val isErrorQueueMode: Boolean = rawGroupId == "incorrect"
    private val isAllGroupsMode: Boolean = rawGroupId == "0"
    private val groupIds: List<Long> = if (isErrorQueueMode || isAllGroupsMode) emptyList() else rawGroupId
        .split(",")
        .mapNotNull { it.trim().toLongOrNull()?.takeIf { id -> id > 0L } }
    private var activeGroupIds: List<Long> = groupIds
    private var primaryGroupId: Long = groupIds.firstOrNull() ?: 0L

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Load cards and start session
            val cards = when {
                isErrorQueueMode -> flashcardRepository.getIncorrectCards().shuffled()
                isAllGroupsMode -> {
                    val unsolved = flashcardRepository.getAllUnsolvedCards()
                    if (unsolved.isNotEmpty()) unsolved.shuffled()
                    else flashcardRepository.getAllCards().shuffled()
                }
                else -> {
                    val unsolved = flashcardRepository.getUnsolvedCardsForGroups(groupIds)
                    if (unsolved.isNotEmpty()) unsolved.shuffled()
                    else studySessionUseCase.getFlashcardsForGroups(groupIds)
                }
            }

            if (cards.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, error = "Nu există carduri disponibile de studiat.") }
                return@launch
            }
            if (activeGroupIds.isEmpty()) {
                activeGroupIds = cards.map { it.groupId }.distinct()
            }
            if (primaryGroupId == 0L) {
                primaryGroupId = cards.first().groupId
            }
            val sessionResult = studySessionUseCase.startSession(primaryGroupId)
            val sessionId = (sessionResult as? AppResult.Success)?.data
            _uiState.update {
                it.copy(
                    isLoading = false,
                    cards = cards,
                    currentCard = cards.firstOrNull(),
                    totalCards = cards.size,
                    sessionId = sessionId
                )
            }
        }
    }

    fun onAnswerChange(text: String) {
        if (_uiState.value.evaluation == null) {   // lock input after checking
            _uiState.update { it.copy(userAnswer = text) }
        }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val card = state.currentCard ?: return
        if (state.userAnswer.isBlank() || state.isEvaluating) return

        viewModelScope.launch {
            _uiState.update { it.copy(isEvaluating = true) }
            val result = evaluateAnswerUseCase(
                question = card.question,
                correctAnswer = card.answer,
                userAnswer = state.userAnswer
            )
            when (result) {
                is AppResult.Success -> {
                    val eval = result.data
                    val status = if (eval.correct) "CORRECT" else "INCORRECT"
                    flashcardRepository.updateCardStatus(card.id, status, eval.score)

                    val answerResult = AnswerResult(
                        sessionId = state.sessionId ?: 0L,
                        flashcardId = card.id,
                        userAnswer = state.userAnswer,
                        score = eval.score,
                        isCorrect = eval.correct,
                        feedback = eval.feedback
                    )
                    val updatedResults = state.results + answerResult
                    // Persist if we have a valid session
                    state.sessionId?.let {
                        studySessionUseCase.recordAnswer(answerResult)
                    }
                    _uiState.update {
                        it.copy(isEvaluating = false, evaluation = eval, results = updatedResults)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isEvaluating = false, error = result.message) }
                }
            }
        }
    }

    fun nextCard() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.cards.size) {
            // Session complete
            viewModelScope.launch {
                state.sessionId?.let {
                    studySessionUseCase.finishSessionForGroups(it, activeGroupIds, state.results)
                }
            }
            _uiState.update { it.copy(isComplete = true) }
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    currentCard = state.cards[nextIndex],
                    userAnswer = "",
                    evaluation = null
                )
            }
        }
    }

    fun markKnown() {
        val state = _uiState.value
        val card = state.currentCard ?: return
        if (state.evaluation != null || state.isEvaluating) return

        viewModelScope.launch {
            val eval = EvaluationResult(score = 100, correct = true, feedback = "Răspuns marcat ca știut!")
            flashcardRepository.updateCardStatus(card.id, "CORRECT", 100)

            val answerResult = AnswerResult(
                sessionId = state.sessionId ?: 0L,
                flashcardId = card.id,
                userAnswer = card.answer,
                score = 100,
                isCorrect = true,
                feedback = eval.feedback
            )
            val updatedResults = state.results + answerResult
            state.sessionId?.let { studySessionUseCase.recordAnswer(answerResult) }

            _uiState.update {
                it.copy(
                    isEvaluating = false,
                    userAnswer = card.answer,
                    evaluation = eval,
                    results = updatedResults
                )
            }
        }
    }

    fun markRepeat() {
        val state = _uiState.value
        val card = state.currentCard ?: return
        if (state.evaluation != null || state.isEvaluating) return

        viewModelScope.launch {
            val eval = EvaluationResult(score = 0, correct = false, feedback = "Adăugat în coada de reînvățare.")
            flashcardRepository.updateCardStatus(card.id, "INCORRECT", 0)

            val answerResult = AnswerResult(
                sessionId = state.sessionId ?: 0L,
                flashcardId = card.id,
                userAnswer = "De repetat",
                score = 0,
                isCorrect = false,
                feedback = eval.feedback
            )
            val updatedResults = state.results + answerResult
            state.sessionId?.let { studySessionUseCase.recordAnswer(answerResult) }

            _uiState.update {
                it.copy(
                    isEvaluating = false,
                    userAnswer = "De repetat",
                    evaluation = eval,
                    results = updatedResults
                )
            }
        }
    }

    fun errorShown() = _uiState.update { it.copy(error = null) }
}
