
package com.totimind.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.totimind.app.data.GameRepository
import com.totimind.app.data.GameResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResultUiState(
    val accuracy: Int = 0,
    val scoreText: String = "0 / 100",
    val accuracyText: String = "0% Accuracy",
    val stars: String = "⭐",
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class ResultViewModel(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    private var hasSavedResult = false

    fun saveResult(totalScore: Int, category: String) {
        if (hasSavedResult) return

        hasSavedResult = true

        val accuracy = (totalScore / 10).coerceIn(0, 100)

        val stars = when {
            accuracy >= 90 -> "⭐⭐⭐"
            accuracy >= 70 -> "⭐⭐"
            else -> "⭐"
        }

        _uiState.value = ResultUiState(
            accuracy = accuracy,
            scoreText = "$accuracy / 100",
            accuracyText = "$accuracy% Accuracy",
            stars = stars
        )

        viewModelScope.launch {
            try {
                gameRepository.insertResult(
                    GameResult(
                        category = category,
                        totalScore = totalScore,
                        accuracy = accuracy
                    )
                )

                _uiState.value = _uiState.value.copy(
                    isSaved = true
                )
            } catch (e: Exception) {
                hasSavedResult = false

                _uiState.value = _uiState.value.copy(
                    errorMessage = "Database error: ${e.message}"
                )
            }
        }
    }
}
