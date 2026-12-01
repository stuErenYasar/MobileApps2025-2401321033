
package com.totimind.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.totimind.app.data.GameRepository
import com.totimind.app.data.GameResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

class HistoryViewModel(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _allResults = MutableStateFlow<List<GameResult>>(emptyList())
    val allResults: StateFlow<List<GameResult>> = _allResults.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All Categories")
    private val _selectedTime = MutableStateFlow("All Time")
    private val _selectedSort = MutableStateFlow("Newest First")

    private val _displayedResults = MutableStateFlow<List<GameResult>>(emptyList())
    val displayedResults: StateFlow<List<GameResult>> =
        _displayedResults.asStateFlow()

    init {
        loadResults()
        observeFilters()
    }

    private fun loadResults() {
        viewModelScope.launch {
            gameRepository.allResults.collect { results ->
                _allResults.value = results
            }
        }
    }

    private fun observeFilters() {
        viewModelScope.launch {
            combine(
                _allResults,
                _selectedCategory,
                _selectedTime,
                _selectedSort
            ) { results, category, time, sort ->
                filterAndSort(results, category, time, sort)
            }.collect { results ->
                _displayedResults.value = results
            }
        }
    }

    private fun filterAndSort(
        results: List<GameResult>,
        category: String,
        time: String,
        sort: String
    ): List<GameResult> {

        var filtered = results.filter { result ->
            category == "All Categories" || result.category == category
        }

        val startTime = getStartTime(time)

        if (startTime != null) {
            filtered = filtered.filter { result ->
                result.completedAt >= startTime
            }
        }

        return when (sort) {
            "Oldest First" -> filtered.sortedBy { it.completedAt }
            "Highest Score" -> filtered.sortedByDescending { it.totalScore }
            "Lowest Score" -> filtered.sortedBy { it.totalScore }
            "Highest Accuracy" -> filtered.sortedByDescending { it.accuracy }
            "Lowest Accuracy" -> filtered.sortedBy { it.accuracy }
            else -> filtered.sortedByDescending { it.completedAt }
        }
    }

    private fun getStartTime(timePeriod: String): Long? {
        val calendar = Calendar.getInstance()

        when (timePeriod) {
            "Today" -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }

            "This Week" -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }

            "This Month" -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }

            else -> return null
        }

        return calendar.timeInMillis
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setTimePeriod(time: String) {
        _selectedTime.value = time
    }

    fun setSortOption(sort: String) {
        _selectedSort.value = sort
    }

    fun deleteResult(resultId: Int) {
        viewModelScope.launch {
            gameRepository.deleteResult(resultId)
        }
    }

    fun updateResult(result: GameResult) {
        viewModelScope.launch {
            gameRepository.updateResult(result)
        }
    }
}
