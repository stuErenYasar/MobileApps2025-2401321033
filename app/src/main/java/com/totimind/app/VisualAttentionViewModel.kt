
package com.totimind.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VisualAttentionQuestion(
    val title: String,
    val hint: String,
    val objects: List<String>,
    val options: List<String>,
    val correctAnswer: Int
)

data class VisualAttentionUiState(
    val currentQuestion: Int = 0,
    val totalScore: Int = 0,
    val wrongAttempts: Int = 0,
    val question: VisualAttentionQuestion? = null,
    val isFinished: Boolean = false,
    val lastAnswerCorrect: Boolean? = null
)

class VisualAttentionViewModel : ViewModel() {

    private val questions = listOf(
        VisualAttentionQuestion(
            "Which item is different?",
            "Look carefully at all the objects!",
            listOf("⭐", "🍎", "⭐", "⭐", "⭐"),
            listOf("⭐", "🍎", "🌙", "❤️"),
            1
        ),
        VisualAttentionQuestion(
            "How many blue circles can you see?",
            "Count only the blue circles.",
            listOf("🔵", "🔺", "🔵", "🟢", "🔵"),
            listOf("2", "4", "3", "5"),
            2
        ),
        VisualAttentionQuestion(
            "Which animal is different?",
            "Find the animal that appears only once.",
            listOf("🐱", "🐱", "🐶", "🐱", "🐱"),
            listOf("🐶", "🐱", "🐰", "🐻"),
            0
        ),
        VisualAttentionQuestion(
            "Which color appears most often?",
            "Look at the colored circles.",
            listOf("🔴", "🔵", "🔴", "🟡", "🔴"),
            listOf("🔵", "🟡", "🟢", "🔴"),
            3
        ),
        VisualAttentionQuestion(
            "How many stars can you see?",
            "Count all the stars.",
            listOf("⭐", "🌙", "⭐", "🔵", "⭐"),
            listOf("2", "3", "4", "5"),
            1
        ),
        VisualAttentionQuestion(
            "Which shape is different?",
            "Find the shape that does not match.",
            listOf("🔺", "🔺", "🔵", "🔺", "🔺"),
            listOf("🔺", "⭐", "🔵", "🟢"),
            2
        ),
        VisualAttentionQuestion(
            "Which fruit appears twice?",
            "Look closely at the fruit.",
            listOf("🍎", "🍌", "🍇", "🍌", "🍐"),
            listOf("🍌", "🍎", "🍇", "🍐"),
            0
        ),
        VisualAttentionQuestion(
            "How many hearts can you see?",
            "Count the red hearts.",
            listOf("❤️", "⭐", "❤️", "🌙", "❤️"),
            listOf("1", "2", "4", "3"),
            3
        ),
        VisualAttentionQuestion(
            "Which object is not a fruit?",
            "Find the object that does not belong.",
            listOf("🍎", "🍐", "🚗", "🍌", "🍇"),
            listOf("🍎", "🚗", "🍐", "🍇"),
            1
        ),
        VisualAttentionQuestion(
            "Which symbol appears twice?",
            "Look at all five symbols.",
            listOf("🐟", "🐢", "🐟", "🦋", "🐸"),
            listOf("🐢", "🦋", "🐟", "🐸"),
            2
        )
    )

    private val _uiState = MutableStateFlow(
        VisualAttentionUiState(question = questions.first())
    )
    val uiState: StateFlow<VisualAttentionUiState> = _uiState.asStateFlow()

    fun submitAnswer(answerIndex: Int) {
        val state = _uiState.value

        if (state.isFinished || answerIndex !in 0..3) return

        val isCorrect = answerIndex == state.question?.correctAnswer

        if (!isCorrect) {
            _uiState.value = state.copy(
                wrongAttempts = state.wrongAttempts + 1,
                lastAnswerCorrect = false
            )
            return
        }

        val questionScore =
            (100 - state.wrongAttempts * 15).coerceAtLeast(10)

        val newTotalScore = state.totalScore + questionScore

        if (state.currentQuestion == questions.lastIndex) {
            _uiState.value = state.copy(
                totalScore = newTotalScore,
                lastAnswerCorrect = true,
                isFinished = true
            )
        } else {
            val nextQuestion = state.currentQuestion + 1

            _uiState.value = VisualAttentionUiState(
                currentQuestion = nextQuestion,
                totalScore = newTotalScore,
                question = questions[nextQuestion],
                lastAnswerCorrect = true
            )
        }
    }
}
