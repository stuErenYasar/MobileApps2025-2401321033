
package com.totimind.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.totimind.app.data.DatabaseProvider
import com.totimind.app.data.GameRepository
import kotlinx.coroutines.launch

class ResultActivity : AppCompatActivity() {

    private val viewModel: ResultViewModel by viewModels {
        val database = DatabaseProvider.getDatabase(applicationContext)
        val repository = GameRepository(database.gameResultDao())

        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ResultViewModel::class.java)) {
                    return ResultViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val totalScore = intent.getIntExtra("TOTAL_SCORE", 0)
        val category = intent.getStringExtra("CATEGORY") ?: "Patterns"

        viewModel.saveResult(totalScore, category)

        val scoreText = findViewById<TextView>(R.id.scoreText)
        val accuracyText = findViewById<TextView>(R.id.accuracyText)
        val starsText = findViewById<TextView>(R.id.starsText)

        val homeButton = findViewById<Button>(R.id.homeButton)
        val shareButton = findViewById<Button>(R.id.shareButton)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    scoreText.text = state.scoreText
                    accuracyText.text = state.accuracyText
                    starsText.text = state.stars

                    if (state.isSaved) {
                        Toast.makeText(
                            this@ResultActivity,
                            "Result saved successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    state.errorMessage?.let { message ->
                        Toast.makeText(
                            this@ResultActivity,
                            message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        shareButton.setOnClickListener {
            val shareMessage = """
                🎉 I just completed a TotiMind game!

                🧩 Category: $category
                🏆 Score: ${scoreText.text}
                🎯 ${accuracyText.text}
                ⭐ Stars: ${starsText.text}

                Keep learning and shining with TotiMind! 🐭
            """.trimIndent()

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareMessage)
            }

            startActivity(
                Intent.createChooser(shareIntent, "Share My Result")
            )
        }

        homeButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}

