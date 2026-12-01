
package com.totimind.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternsViewModelTest {

    @Test
    fun initialStateStartsWithFirstQuestion() {
        val viewModel = PatternsViewModel()

        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.wrongAttempts)
        assertFalse(state.isFinished)
    }

    @Test
    fun correctAnswerAdds100Points() {
        val viewModel = PatternsViewModel()

        val correctAnswer =
            viewModel.uiState.value.question!!.correctAnswer

        viewModel.submitAnswer(correctAnswer)

        val state = viewModel.uiState.value

        assertEquals(2, state.currentQuestion)
        assertEquals(100, state.totalScore)
        assertTrue(state.lastAnswerCorrect == true)
    }

    @Test
    fun wrongAnswerKeepsSameQuestion() {
        val viewModel = PatternsViewModel()

        viewModel.submitAnswer(3)

        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(1, state.wrongAttempts)
        assertFalse(state.lastAnswerCorrect!!)
    }

    @Test
    fun oneWrongAttemptReducesScoreTo85() {
        val viewModel = PatternsViewModel()

        val correctAnswer =
            viewModel.uiState.value.question!!.correctAnswer

        viewModel.submitAnswer((correctAnswer + 1) % 4)
        viewModel.submitAnswer(correctAnswer)

        assertEquals(85, viewModel.uiState.value.totalScore)
    }

    @Test
    fun scoreNeverFallsBelow10() {
        val viewModel = PatternsViewModel()

        repeat(7) {
            val correctAnswer =
                viewModel.uiState.value.question!!.correctAnswer

            viewModel.submitAnswer((correctAnswer + 1) % 4)
        }

        val correctAnswer =
            viewModel.uiState.value.question!!.correctAnswer

        viewModel.submitAnswer(correctAnswer)

        assertEquals(10, viewModel.uiState.value.totalScore)
    }

    @Test
    fun invalidAnswerIndexDoesNotChangeState() {
        val viewModel = PatternsViewModel()

        viewModel.submitAnswer(5)

        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.wrongAttempts)
    }

    @Test
    fun gameFinishesAfterLastQuestion() {
        val viewModel = PatternsViewModel()

        repeat(10) {
            val correctAnswer =
                viewModel.uiState.value.question!!.correctAnswer

            viewModel.submitAnswer(correctAnswer)
        }

        assertTrue(viewModel.uiState.value.isFinished)
        assertEquals(10, viewModel.uiState.value.currentQuestion)
    }

    @Test
    fun answersAfterGameFinishedDoNotChangeScore() {
        val viewModel = PatternsViewModel()

        repeat(10) {
            val correctAnswer =
                viewModel.uiState.value.question!!.correctAnswer

            viewModel.submitAnswer(correctAnswer)
        }

        val scoreBefore = viewModel.uiState.value.totalScore

        viewModel.submitAnswer(0)

        assertEquals(scoreBefore, viewModel.uiState.value.totalScore)
    }
}
