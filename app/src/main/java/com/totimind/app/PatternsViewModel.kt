
package com.totimind.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PatternQuestion(
    val number: Int,
    val question: String,
    val items: List<String>,
    val answers: List<String>,
    val correctAnswer: Int
)

data class PatternsUiState(
    val currentQuestion: Int = 1,
    val totalScore: Int = 0,
    val wrongAttempts: Int = 0,
    val question: PatternQuestion? = null,
    val isFinished: Boolean = false,
    val lastAnswerCorrect: Boolean? = null
)

class PatternsViewModel : ViewModel() {

    private val questions = listOf(
        PatternQuestion(1, "What comes next?",
            listOf("🔴", "🔵", "🔴", "🔵", "❓"),
            listOf("A 🔴", "B 🔵", "C 🟢", "D ⭐"), 0),

        PatternQuestion(2, "Which one is different?",
            listOf("🍐", "🍎", "🍐", "🍎", "❓"),
            listOf("A 🍎", "B 🍌", "C 🍐", "D 🍇"), 2),

        PatternQuestion(3, "What comes next?",
            listOf("⭐", "🌙", "⭐", "🌙", "❓"),
            listOf("A ⭐", "B 🌙", "C ☀️", "D ❤️"), 0),

        PatternQuestion(4, "What comes next?",
            listOf("🔺", "🔵", "🔺", "🔵", "❓"),
            listOf("A 🔺", "B 🔵", "C 🟢", "D ⭐"), 0),

        PatternQuestion(5, "What comes next?",
            listOf("🟢", "🟢", "🟡", "🟢", "🟢"),
            listOf("A 🔵", "B 🟡", "C 🔴", "D 🟣"), 1),

        PatternQuestion(6, "Which shape comes next?",
            listOf("🔺", "🔺", "🔵", "🔺", "🔺"),
            listOf("A 🔺", "B ⭐", "C 🟢", "D 🔵"), 3),

        PatternQuestion(7, "Which shape comes next?",
            listOf("❤️", "💙", "💚", "❤️", "💙"),
            listOf("A ❤️", "B 💙", "C 💚", "D ⭐"), 2),

        PatternQuestion(8, "What comes next?",
            listOf("🐱", "🐶", "🐱", "🐶", "🐱"),
            listOf("A 🐱", "B 🐶", "C 🐰", "D 🐻"), 1),

        PatternQuestion(9, "What number comes next?",
            listOf("1", "2", "1", "2", "1"),
            listOf("1", "2", "3", "4"), 1),

        PatternQuestion(10, "What comes next?",
            listOf("🌞", "🌙", "🌞", "🌙", "🌞"),
            listOf("A 🌞", "B 🌙", "C ⭐", "D ☁️"), 1)
    )

    private val _uiState = MutableStateFlow(
        PatternsUiState(question = questions.first())
    )
    val uiState: StateFlow<PatternsUiState> = _uiState.asStateFlow()

    fun submitAnswer(answerIndex: Int) {
        val state = _uiState.value
        if (state.isFinished || answerIndex !in 0..3) return

        val correct = answerIndex == state.question?.correctAnswer

        if (!correct) {
            _uiState.value = state.copy(
                wrongAttempts = state.wrongAttempts + 1,
                lastAnswerCorrect = false
            )
            return
        }

        val questionScore = (100 - state.wrongAttempts * 15).coerceAtLeast(10)
        val newTotalScore = state.totalScore + questionScore

        if (state.currentQuestion == questions.size) {
            _uiState.value = state.copy(
                totalScore = newTotalScore,
                lastAnswerCorrect = true,
                isFinished = true
            )
        } else {
            val nextQuestionNumber = state.currentQuestion + 1
            _uiState.value = PatternsUiState(
                currentQuestion = nextQuestionNumber,
                totalScore = newTotalScore,
                question = questions[nextQuestionNumber - 1],
                lastAnswerCorrect = true
            )
        }
    }
}
