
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

class VisualAttentionActivity : AppCompatActivity() {

    private val viewModel: VisualAttentionViewModel by viewModels()

    private lateinit var questionProgress: ProgressBar
    private lateinit var questionText: TextView
    private lateinit var questionHint: TextView
    private lateinit var questionCounter: TextView

    private lateinit var items: List<TextView>
    private lateinit var answers: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_visual_attention)

        questionText = findViewById(R.id.questionText)
        questionHint = findViewById(R.id.questionHint)
        questionCounter = findViewById(R.id.questionCounter)
        questionProgress = findViewById(R.id.questionProgress)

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

                        questionProgress.progress =
                            state.currentQuestion + 1

                        questionText.text = question.title
                        questionHint.text = question.hint

                        question.objects.forEachIndexed { index, item ->
                            items[index].text = item
                        }

                        question.options.forEachIndexed { index, option ->
                            answers[index].text = option
                        }
                    }

                    when (state.lastAnswerCorrect) {
                        true -> Toast.makeText(
                            this@VisualAttentionActivity,
                            "Correct! Great job! ⭐",
                            Toast.LENGTH_SHORT
                        ).show()

                        false -> Toast.makeText(
                            this@VisualAttentionActivity,
                            "Try again! You can do it! 💪",
                            Toast.LENGTH_SHORT
                        ).show()

                        null -> Unit
                    }

                    if (state.isFinished) {
                        val resultIntent = Intent(
                            this@VisualAttentionActivity,
                            ResultActivity::class.java
                        )

                        resultIntent.putExtra(
                            "TOTAL_SCORE",
                            state.totalScore
                        )
                        resultIntent.putExtra(
                            "CATEGORY",
                            "Visual Attention"
                        )

                        startActivity(resultIntent)
                        finish()
                    }
                }
            }
        }
    }
}

