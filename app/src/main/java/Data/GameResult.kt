package com.totimind.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_results")
data class GameResult(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String,
    val totalScore: Int,
    val accuracy: Int,
    val completedAt: Long = System.currentTimeMillis()
)