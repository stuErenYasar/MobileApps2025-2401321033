
package com.totimind.app

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.totimind.app.data.DatabaseProvider
import com.totimind.app.data.GameRepository
import com.totimind.app.data.GameResult
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var historySummary: TextView
    private lateinit var viewModel: HistoryViewModel

    private lateinit var categorySpinner: Spinner
    private lateinit var timeSpinner: Spinner
    private lateinit var sortSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val database = DatabaseProvider.getDatabase(this)
        val repository = GameRepository(database.gameResultDao())

        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return HistoryViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        viewModel = ViewModelProvider(this, factory)[HistoryViewModel::class.java]

        historySummary = findViewById(R.id.historySummary)
        categorySpinner = findViewById(R.id.categorySpinner)
        timeSpinner = findViewById(R.id.timeSpinner)
        sortSpinner = findViewById(R.id.sortSpinner)

        setupSpinners()

        val recyclerView = findViewById<RecyclerView>(R.id.historyRecyclerView)

        historyAdapter = HistoryAdapter(
            emptyList(),
            onDeleteClick = { result ->
                showDeleteConfirmation(result)
            },
            onEditClick = { result ->
                showEditDialog(result)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = historyAdapter

        findViewById<TextView>(R.id.backButton).setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            viewModel.displayedResults.collectLatest { results ->
                historyAdapter.updateResults(results)

                val totalCount = viewModel.allResults.value.size

                historySummary.text = if (results.isEmpty()) {
                    "No games found. Try changing your filters!"
                } else {
                    "Showing ${results.size} of $totalCount completed games."
                }
            }
        }
    }

    private fun setupSpinners() {
        val categories = listOf(
            "All Categories",
            "Patterns",
            "Visual Attention",
            "Shapes & Spatial Reasoning",
            "Memory"
        )

        val timePeriods = listOf(
            "All Time",
            "Today",
            "This Week",
            "This Month"
        )

        val sortOptions = listOf(
            "Newest First",
            "Oldest First",
            "Highest Score",
            "Lowest Score",
            "Highest Accuracy",
            "Lowest Accuracy"
        )

        categorySpinner.adapter = createSpinnerAdapter(categories)
        timeSpinner.adapter = createSpinnerAdapter(timePeriods)
        sortSpinner.adapter = createSpinnerAdapter(sortOptions)

        categorySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.setCategory(categories[position])
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        timeSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.setTimePeriod(timePeriods[position])
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        sortSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.setSortOption(sortOptions[position])
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun createSpinnerAdapter(items: List<String>): ArrayAdapter<String> {
        return ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        ).also {
            it.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    private fun showDeleteConfirmation(result: GameResult) {
        AlertDialog.Builder(this)
            .setTitle("Delete result?")
            .setMessage("Are you sure you want to delete this game result?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteResult(result.id)
            }
            .show()
    }

    private fun showEditDialog(result: GameResult) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(result.totalScore.toString())
            selectAll()
        }

        AlertDialog.Builder(this)
            .setTitle("Edit game score")
            .setMessage("Enter a new score (0–1000):")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val newScore = input.text.toString().toIntOrNull()

                if (newScore == null || newScore !in 0..1000) {
                    Toast.makeText(
                        this,
                        "Please enter a score between 0 and 1000.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    viewModel.updateResult(
                        result.copy(
                            totalScore = newScore,
                            accuracy = newScore / 10
                        )
                    )
                }
            }
            .show()
    }
}
