
package com.totimind.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.totimind.app.data.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardStats(
    val gamesCompleted: Int = 0,
    val starsEarned: Int = 0,
    val averageAccuracy: Int = 0,
    val dayStreak: Int = 0
)

class MainViewModel(
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats.asStateFlow()

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            gameRepository.allResults.collect { results ->

                val totalStars = results.sumOf { result ->
                    when {
                        result.accuracy >= 90 -> 3
                        result.accuracy >= 70 -> 2
                        else -> 1
                    }
                }

                val averageAccuracy = if (results.isNotEmpty()) {
                    results.map { it.accuracy }.average().toInt()
                } else {
                    0
                }

                val completedDays = results.map { result ->
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = result.completedAt
                    }

                    calendar.get(Calendar.YEAR) * 1000 +
                            calendar.get(Calendar.DAY_OF_YEAR)
                }.toSet()

                var streak = 0
                val today = Calendar.getInstance()

                while (true) {
                    val dayKey = today.get(Calendar.YEAR) * 1000 +
                            today.get(Calendar.DAY_OF_YEAR)

                    if (dayKey in completedDays) {
                        streak++
                        today.add(Calendar.DAY_OF_YEAR, -1)
                    } else {
                        break
                    }
                }

                _stats.value = DashboardStats(
                    gamesCompleted = results.size,
                    starsEarned = totalStars,
                    averageAccuracy = averageAccuracy,
                    dayStreak = streak
                )
            }
        }
    }
}
