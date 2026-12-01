
package com.totimind.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ShapesQuestion(
    val title: String,
    val hint: String,
    val objects: List<String>,
    val options: List<String>,
    val correctAnswer: Int
)

data class ShapesUiState(
    val currentQuestion: Int = 0,
    val totalScore: Int = 0,
    val wrongAttempts: Int = 0,
    val question: ShapesQuestion? = null,
    val isFinished: Boolean = false,
    val lastAnswerCorrect: Boolean? = null
)

class ShapesViewModel : ViewModel() {

    private val questions = listOf(
        ShapesQuestion(
            "Which shape has 4 equal sides?",
            "Look at the shapes carefully!",
            listOf("🔺", "🟦", "🔵", "⭐", "❓"),
            listOf("Triangle", "Square", "Circle", "Star"),
            1
        ),
        ShapesQuestion(
            "How many corners does a triangle have?",
            "Count the corners!",
            listOf("", "", "🔺", "", ""),
            listOf("2", "3", "4", "5"),
            1
        ),
        ShapesQuestion(
            "Which shape is round?",
            "Find the shape with no corners!",
            listOf("🔺", "🟦", "🔵", "⭐", "❓"),
            listOf("Triangle", "Square", "Circle", "Star"),
            2
        ),
        ShapesQuestion(
            "Which shape has 3 sides?",
            "Count the straight sides!",
            listOf("🔺", "🟦", "🔵", "⭐", "❓"),
            listOf("Circle", "Square", "Star", "Triangle"),
            3
        ),
        ShapesQuestion(
            "Which 3D shape looks like a ball?",
            "Think about your football!",
            listOf("⚽", "📦", "🥫", "🔺", "❓"),
            listOf("Cube", "Sphere", "Cylinder", "Triangle"),
            1
        ),
        ShapesQuestion(
            "Which arrow points up?",
            "Look at the direction!",
            listOf("⬆️", "➡️", "⬇️", "⬅️", "❓"),
            listOf("A ⬆️", "B ➡️", "C ⬇️", "D ⬅️"),
            0
        ),
        ShapesQuestion(
            "Which shape is bigger?",
            "Compare the two squares!",
            listOf("🟦", "◽", "", "❓", ""),
            listOf("◽ square", "🟦  square", "🔵 Circle", "🔺 Triangle"),
            1
        ),
        ShapesQuestion(
            "Which shape fits in the empty space?",
            "Complete the simple shape!",
            listOf("🔺", "🔺", "🔺", "", "❓"),
            listOf("🔵", "⭐", "🔺", "❤️"),
            2
        ),
        ShapesQuestion(
            "Which two triangles can make a square?",
            "Imagine putting two equal triangles together!",
            listOf("🔺 + 🔺", "🔵 + 🔵", "⭐ + ⭐", "❤️ + ❤️", "❓"),
            listOf("🔵 + 🔵", "⭐ + ⭐", "🔺 + 🔺", "❤️ + ❤️"),
            2
        ),
        ShapesQuestion(
            "Which shape completes the picture?",
            "Look at the missing shape!",
            listOf("🟦", "🔺", "🟦", "❓", ""),
            listOf("🔵", "⭐", "❤️", "🔺"),
            3
        )
    )

    private val _uiState = MutableStateFlow(
        ShapesUiState(question = questions.first())
    )

    val uiState: StateFlow<ShapesUiState> = _uiState.asStateFlow()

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

            _uiState.value = ShapesUiState(
                currentQuestion = nextQuestion,
                totalScore = newTotalScore,
                wrongAttempts = 0,
                question = questions[nextQuestion],
                lastAnswerCorrect = true
            )
        }
    }
}
