
package com.totimind.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MemoryQuestion(
    val title: String,
    val hint: String,
    val objects: List<String>,
    val options: List<String>,
    val correctAnswer: Int
)

data class MemoryUiState(
    val currentQuestion: Int = 0,
    val totalScore: Int = 0,
    val wrongAttempts: Int = 0,
    val question: MemoryQuestion? = null,
    val isShowingMemory: Boolean = true,
    val countdownValue: Int = 3,
    val isCountdownVisible: Boolean = true,
    val areItemsVisible: Boolean = true,
    val isQuestionVisible: Boolean = false,
    val isFinished: Boolean = false
)

class MemoryViewModel : ViewModel() {

    private val questions = listOf(
        MemoryQuestion(
            "Which animal didn't see?",
            "Remember the animals!",
            listOf("🐶", "🐱", "🐰", "🐸", "🐻"),
            listOf("🐱", "🐸", "🐰", "🦁"),
            3
        ),
        MemoryQuestion(
            "Which fruit didn't see?",
            "Try to remember!",
            listOf("🍎", "🍌", "🍇", "🍓", "🍊"),
            listOf("🍎", "🍐", "🍌", "🍇"),
            1
        ),
        MemoryQuestion(
            "How many present can you see?",
            "Look carefully and remember!",
            listOf("🎁", "🐸", "🎁", "🎈", "⚽"),
            listOf("1", "0", "2", "3"),
            2
        ),
        MemoryQuestion(
            "Which animal was missing?",
            "Remember the animals!",
            listOf("🐶", "🐱", "🐰", "🐸", "🐻"),
            listOf("🐶", "🐱", "🐢", "🐻"),
            2
        ),
        MemoryQuestion(
            "Which color didn't see?",
            "Try to remember the objects!",
            listOf("🔴", "🔵", "🔴", "🟡", "🟢"),
            listOf("🔵", "🟡", "🔴", "🟣"),
            3
        ),
        MemoryQuestion(
            "Which shape was missing?",
            "Remember the shapes!",
            listOf("🔺", "🟦", "🔵", "⭐", "❤️"),
            listOf("🟦", "⭐", "🌙", "❤️"),
            2
        ),
        MemoryQuestion(
            "How many bear can you see?",
            "Think carefully!",
            listOf("🦁", "🐼", "🐵", "🐧", "🐢"),
            listOf("0", "2", "1", "3"),
            0
        ),
        MemoryQuestion(
            "Which food didn't see?",
            "Remember the food!",
            listOf("🍕", "🍔", "🍩", "🌭", "🍩"),
            listOf("🍟", "🍕", "🍔", "🍩"),
            0
        ),
        MemoryQuestion(
            "Which symbol didn't see?",
            "Try to remember!",
            listOf("⭐", "❤️", "🌙", "☀️", "☁️"),
            listOf("☀️", "⭐", "✈️", "❤️"),
            2
        ),
        MemoryQuestion(
            "How many train can you see?",
            "Remember the vehicles!",
            listOf("🚗", "🚲", "🚌", "🚂", "✈️"),
            listOf("2", "1", "0", "3"),
            1
        )
    )

    private val _uiState = MutableStateFlow(
        MemoryUiState(question = questions.first())
    )

    val uiState: StateFlow<MemoryUiState> = _uiState.asStateFlow()

    private val _answerFeedback = MutableSharedFlow<Boolean>(
        extraBufferCapacity = 1
    )

    val answerFeedback: SharedFlow<Boolean> =
        _answerFeedback.asSharedFlow()

    init {
        startCountdown()
    }

    private fun startCountdown() {
        viewModelScope.launch {
            for (number in 3 downTo 0) {
                _uiState.value = _uiState.value.copy(
                    countdownValue = number,
                    isShowingMemory = true,
                    isCountdownVisible = true,
                    areItemsVisible = true,
                    isQuestionVisible = false
                )
                delay(1000)
            }

            delay(500)

            _uiState.value = _uiState.value.copy(
                isShowingMemory = false,
                isCountdownVisible = false,
                areItemsVisible = false,
                isQuestionVisible = true
            )
        }
    }

    fun submitAnswer(answerIndex: Int) {
        val state = _uiState.value

        if (
            state.isFinished ||
            state.isShowingMemory ||
            answerIndex !in 0..3
        ) return

        val isCorrect =
            answerIndex == state.question?.correctAnswer

        if (!isCorrect) {
            _uiState.value = state.copy(
                wrongAttempts = state.wrongAttempts + 1
            )
            _answerFeedback.tryEmit(false)
            return
        }

        _answerFeedback.tryEmit(true)

        val questionScore =
            (100 - state.wrongAttempts * 15).coerceAtLeast(10)

        val newTotalScore = state.totalScore + questionScore

        if (state.currentQuestion == questions.lastIndex) {
            _uiState.value = state.copy(
                totalScore = newTotalScore,
                isFinished = true
            )
        } else {
            val nextQuestion = state.currentQuestion + 1

            _uiState.value = MemoryUiState(
                currentQuestion = nextQuestion,
                totalScore = newTotalScore,
                wrongAttempts = 0,
                question = questions[nextQuestion]
            )

            startCountdown()
        }
    }
}
