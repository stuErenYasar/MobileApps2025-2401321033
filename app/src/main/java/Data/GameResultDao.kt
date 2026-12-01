
package com.totimind.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameResultDao {

    @Insert
    suspend fun insertResult(result: GameResult)

    @Query("SELECT * FROM game_results ORDER BY completedAt DESC")
    fun getAllResults(): Flow<List<GameResult>>

    @Update
    suspend fun updateResult(result: GameResult)

    @Query("DELETE FROM game_results WHERE id = :resultId")
    suspend fun deleteResult(resultId: Int)

    @Query("DELETE FROM game_results")
    suspend fun deleteAllResults()
}
