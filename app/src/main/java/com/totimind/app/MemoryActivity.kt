
package com.totimind.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MemoryActivity : AppCompatActivity() {

    private val viewModel: MemoryViewModel by viewModels()

    private lateinit var questionProgress: ProgressBar
    private lateinit var questionText: TextView
    private lateinit var questionHint: TextView
    private lateinit var questionCounter: TextView
    private lateinit var countdownText: TextView

    private lateinit var items: List<TextView>
    private lateinit var answers: List<Button>

    private var resultOpened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_memory)

        questionProgress = findViewById(R.id.questionProgress)
        questionText = findViewById(R.id.questionText)
        questionHint = findViewById(R.id.questionHint)
        questionCounter = findViewById(R.id.questionCounter)
        countdownText = findViewById(R.id.countdownText)

        items = listOf(
            findViewById(R.id.patternItem1),
            findViewById(R.id.patternItem2),
            findViewById(R.id.patternItem3),
            findViewById(R.id.patternItem4),
            findViewById(R.id.patternItem5)
        )

        answers = listOf(
            findViewById(R.id.answerA),
            findViewById(R.id.answerB),
            findViewById(R.id.answerC),
            findViewById(R.id.answerD)
        )

        findViewById<TextView>(R.id.backButton).setOnClickListener {
            finish()
        }

        setupAnswerButtons()
        observeUiState()
        observeAnswerFeedback()
    }

    private fun setupAnswerButtons() {
        answers.forEachIndexed { index, button ->
            button.setOnClickListener {
                viewModel.submitAnswer(index)
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    val question = state.question

                    if (question != null) {
                        questionCounter.text =
                            "Question ${state.currentQuestion + 1} of 10"

                        questionProgress.max = 10
                        questionProgress.progress =
                            state.currentQuestion + 1

                        question.objects.forEachIndexed { index, item ->
                            items[index].text = item
                            items[index].visibility =
                                if (state.areItemsVisible) {
                                    View.VISIBLE
                                } else {
                                    View.INVISIBLE
                                }
                        }

                        countdownText.visibility =
                            if (state.isCountdownVisible) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                        if (state.isCountdownVisible) {
                            countdownText.text =
                                state.countdownValue.toString()
                        }

                        questionText.text = question.title
                        questionHint.text = question.hint

                        questionText.visibility =
                            if (state.isQuestionVisible) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                        questionHint.visibility =
                            if (state.isQuestionVisible) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                        answers.forEachIndexed { index, button ->
                            button.text = question.options[index]
                            button.visibility =
                                if (state.isQuestionVisible) {
                                    View.VISIBLE
                                } else {
                                    View.GONE
                                }
                            button.isEnabled = state.isQuestionVisible
                        }
                    }

                    if (state.isFinished && !resultOpened) {
                        resultOpened = true

                        val resultIntent = Intent(
                            this@MemoryActivity,
                            ResultActivity::class.java
                        )

                        resultIntent.putExtra(
                            "TOTAL_SCORE",
                            state.totalScore
                        )

                        resultIntent.putExtra(
                            "CATEGORY",
                            "Memory"
                        )

                        startActivity(resultIntent)
                        finish()
                    }
                }
            }
        }
    }

    private fun observeAnswerFeedback() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.answerFeedback.collect { isCorrect ->
                    val message = if (isCorrect) {
                        "Correct! Great job! ⭐"
                    } else {
                        "Try again! You can do it! 💪"
                    }

                    Toast.makeText(
                        this@MemoryActivity,
                        message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
