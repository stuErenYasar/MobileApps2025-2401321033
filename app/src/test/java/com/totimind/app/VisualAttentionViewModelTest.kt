
package com.totimind.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualAttentionViewModelTest {

    @Test
    fun initialStateStartsWithFirstQuestion() {
        val viewModel = VisualAttentionViewModel()
        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.wrongAttempts)
        assertFalse(state.isFinished)
        assertTrue(state.question != null)
    }

    @Test
    fun correctAnswerAdds100Points() {
        val viewModel = VisualAttentionViewModel()
        val correctAnswer = viewModel.uiState.value.question!!.correctAnswer

        viewModel.submitAnswer(correctAnswer)

        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestion)
        assertEquals(100, state.totalScore)
        assertTrue(state.lastAnswerCorrect == true)
    }

    @Test
    fun wrongAnswerKeepsSameQuestion() {
        val viewModel = VisualAttentionViewModel()
        viewModel.submitAnswer(0)

        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(1, state.wrongAttempts)
        assertFalse(state.lastAnswerCorrect!!)
    }

    @Test
    fun oneWrongAttemptReducesScoreTo85() {
        val viewModel = VisualAttentionViewModel()
        val correctAnswer = viewModel.uiState.value.question!!.correctAnswer

        viewModel.submitAnswer((correctAnswer + 1) % 4)
        viewModel.submitAnswer(correctAnswer)

        assertEquals(85, viewModel.uiState.value.totalScore)
    }

    @Test
    fun scoreNeverFallsBelow10() {
        val viewModel = VisualAttentionViewModel()

        repeat(7) {
            val correctAnswer = viewModel.uiState.value.question!!.correctAnswer
            viewModel.submitAnswer((correctAnswer + 1) % 4)
        }

        val correctAnswer = viewModel.uiState.value.question!!.correctAnswer
        viewModel.submitAnswer(correctAnswer)

        assertEquals(10, viewModel.uiState.value.totalScore)
    }

    @Test
    fun invalidAnswerIndexDoesNotChangeState() {
        val viewModel = VisualAttentionViewModel()

        viewModel.submitAnswer(5)

        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.wrongAttempts)
    }

    @Test
    fun gameFinishesAfterLastQuestion() {
        val viewModel = VisualAttentionViewModel()

        repeat(10) {
            val correctAnswer = viewModel.uiState.value.question!!.correctAnswer
            viewModel.submitAnswer(correctAnswer)
        }

        val state = viewModel.uiState.value

        assertTrue(state.isFinished)
        assertEquals(9, state.currentQuestion)
        assertEquals(1000, state.totalScore)
    }

    @Test
    fun answersAfterGameFinishedDoNotChangeScore() {
        val viewModel = VisualAttentionViewModel()

        repeat(10) {
            val correctAnswer = viewModel.uiState.value.question!!.correctAnswer
            viewModel.submitAnswer(correctAnswer)
        }

        val scoreBefore = viewModel.uiState.value.totalScore

        viewModel.submitAnswer(0)

        assertEquals(scoreBefore, viewModel.uiState.value.totalScore)
    }
}
