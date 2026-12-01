
package com.totimind.app

import android.content.Intent
import android.os.Bundle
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

class PatternsActivity : AppCompatActivity() {

    private val viewModel: PatternsViewModel by viewModels()

    private lateinit var questionProgress: ProgressBar
    private lateinit var questionText: TextView
    private lateinit var questionCounter: TextView

    private lateinit var patternItems: List<TextView>
    private lateinit var answerButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patterns)

        questionText = findViewById(R.id.questionText)
        questionCounter = findViewById(R.id.questionCounter)
        questionProgress = findViewById(R.id.questionProgress)

        patternItems = listOf(
            findViewById(R.id.patternItem1),
            findViewById(R.id.patternItem2),
            findViewById(R.id.patternItem3),
            findViewById(R.id.patternItem4),
            findViewById(R.id.patternItem5)
        )

        answerButtons = listOf(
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
    }

    private fun setupAnswerButtons() {
        answerButtons.forEachIndexed { index, button ->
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
                            "Question ${state.currentQuestion} of 10"

                        questionProgress.progress = state.currentQuestion
                        questionText.text = question.question

                        question.items.forEachIndexed { index, item ->
                            patternItems[index].text = item
                        }

                        question.answers.forEachIndexed { index, answer ->
                            answerButtons[index].text = answer
                        }
                    }

                    when (state.lastAnswerCorrect) {
                        true -> Toast.makeText(
                            this@PatternsActivity,
                            "Correct! Great job! ⭐",
                            Toast.LENGTH_SHORT
                        ).show()

                        false -> Toast.makeText(
                            this@PatternsActivity,
                            "Try again! You can do it! 💪",
                            Toast.LENGTH_SHORT
                        ).show()

                        null -> Unit
                    }

                    if (state.isFinished) {
                        val resultIntent = Intent(
                            this@PatternsActivity,
                            ResultActivity::class.java
                        )

                        resultIntent.putExtra("TOTAL_SCORE", state.totalScore)
                        resultIntent.putExtra("CATEGORY", "Patterns")

                        startActivity(resultIntent)
                        finish()
                    }
                }
            }
        }
    }
}

