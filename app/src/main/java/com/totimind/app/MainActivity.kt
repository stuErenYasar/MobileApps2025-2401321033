
package com.totimind.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.totimind.app.data.DatabaseProvider
import com.totimind.app.data.GameRepository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val database = DatabaseProvider.getDatabase(this)
        val repository = GameRepository(database.gameResultDao())

        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return MainViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        observeStats()
        setupNavigation()
        setupTryImage()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    private fun observeStats() {
        lifecycleScope.launch {
            viewModel.stats.collect { stats ->

                findViewById<TextView>(R.id.gamesCompletedText).text =
                    stats.gamesCompleted.toString()

                findViewById<TextView>(R.id.starsEarnedText).text =
                    "${stats.starsEarned} ⭐"

                findViewById<TextView>(R.id.correctAnswersText).text =
                    "${stats.averageAccuracy}%"

                findViewById<TextView>(R.id.dayStreakText).text =
                    "${stats.dayStreak} 🔥"
            }
        }
    }

    private fun setupNavigation() {
        findViewById<TextView>(R.id.patternsCard).setOnClickListener {
            startActivity(Intent(this, PatternsActivity::class.java))
        }

        findViewById<TextView>(R.id.visualAttentionCard).setOnClickListener {
            startActivity(Intent(this, VisualAttentionActivity::class.java))
        }

        findViewById<TextView>(R.id.shapesCard).setOnClickListener {
            startActivity(Intent(this, ShapesActivity::class.java))
        }

        findViewById<TextView>(R.id.memoryCard).setOnClickListener {
            startActivity(Intent(this, MemoryActivity::class.java))
        }

        findViewById<Button>(R.id.historyButton).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun setupTryImage() {
        findViewById<ImageView>(R.id.tryImage).setOnClickListener {
            val url =
                "https://play.google.com/store/apps/dev?id=6093747608551706885&hl=bg"

            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
            startActivity(intent)
        }
    }
}
