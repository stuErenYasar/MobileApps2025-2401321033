
package com.totimind.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: MemoryViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = MemoryViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_isCorrect() = runTest {
        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(0, state.totalScore)
        assertEquals(0, state.wrongAttempts)
        assertNotNull(state.question)
        assertTrue(state.isShowingMemory)
        assertTrue(state.isCountdownVisible)
        assertTrue(state.areItemsVisible)
        assertFalse(state.isFinished)
    }

    @Test
    fun countdown_finishesAndShowsQuestion() = runTest {
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isShowingMemory)
        assertFalse(state.isCountdownVisible)
        assertFalse(state.areItemsVisible)
        assertTrue(state.isQuestionVisible)
    }

    @Test
    fun answerDuringMemoryDisplay_isIgnored() = runTest {
        viewModel.submitAnswer(3)

        assertEquals(0, viewModel.uiState.value.totalScore)
        assertEquals(0, viewModel.uiState.value.wrongAttempts)
        assertEquals(0, viewModel.uiState.value.currentQuestion)
    }

    @Test
    fun wrongAnswer_increasesWrongAttempts() = runTest {
        advanceUntilIdle()

        viewModel.submitAnswer(0)

        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(1, state.wrongAttempts)
        assertEquals(0, state.totalScore)
    }

    @Test
    fun correctAnswer_advancesToNextQuestion() = runTest {
        advanceUntilIdle()

        viewModel.submitAnswer(3)

        val state = viewModel.uiState.value

        assertEquals(1, state.currentQuestion)
        assertEquals(100, state.totalScore)
        assertEquals(0, state.wrongAttempts)
        assertNotNull(state.question)
    }

    @Test
    fun oneWrongAttempt_followedByCorrectAnswer_gives85Points() = runTest {
        advanceUntilIdle()

        viewModel.submitAnswer(0)
        viewModel.submitAnswer(3)

        assertEquals(85, viewModel.uiState.value.totalScore)
        assertEquals(1, viewModel.uiState.value.currentQuestion)
    }

    @Test
    fun score_neverFallsBelow10Points() = runTest {
        advanceUntilIdle()

        repeat(7) {
            viewModel.submitAnswer(0)
        }

        viewModel.submitAnswer(3)

        assertEquals(10, viewModel.uiState.value.totalScore)
    }

    @Test
    fun invalidAnswerIndex_isIgnored() = runTest {
        advanceUntilIdle()

        viewModel.submitAnswer(-1)
        viewModel.submitAnswer(4)

        val state = viewModel.uiState.value

        assertEquals(0, state.currentQuestion)
        assertEquals(0, state.wrongAttempts)
        assertEquals(0, state.totalScore)
    }

    @Test
    fun gameFinishesAfterTenCorrectAnswers() = runTest {
        repeat(10) { questionIndex ->
            advanceUntilIdle()

            val correctAnswer = when (questionIndex) {
                0 -> 3
                1 -> 1
                2 -> 2
                3 -> 2
                4 -> 3
                5 -> 2
                6 -> 0
                7 -> 0
                8 -> 2
                else -> 1
            }

            viewModel.submitAnswer(correctAnswer)
        }

        val state = viewModel.uiState.value

        assertTrue(state.isFinished)
        assertEquals(9, state.currentQuestion)
        assertEquals(1000, state.totalScore)
    }

    @Test
    fun answerAfterGameFinished_doesNotChangeScore() = runTest {
        repeat(10) { questionIndex ->
            advanceUntilIdle()

            val correctAnswer = when (questionIndex) {
                0 -> 3
                1 -> 1
                2 -> 2
                3 -> 2
                4 -> 3
                5 -> 2
                6 -> 0
                7 -> 0
                8 -> 2
                else -> 1
            }

            viewModel.submitAnswer(correctAnswer)
        }

        val scoreBefore = viewModel.uiState.value.totalScore

        viewModel.submitAnswer(0)

        assertEquals(scoreBefore, viewModel.uiState.value.totalScore)
        assertTrue(viewModel.uiState.value.isFinished)
    }
}
