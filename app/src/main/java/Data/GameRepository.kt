
package com.totimind.app.data

import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val gameResultDao: GameResultDao
) {

    val allResults: Flow<List<GameResult>> =
        gameResultDao.getAllResults()

    suspend fun insertResult(result: GameResult) {
        gameResultDao.insertResult(result)
    }

    suspend fun updateResult(result: GameResult) {
        gameResultDao.updateResult(result)
    }

    suspend fun deleteResult(resultId: Int) {
        gameResultDao.deleteResult(resultId)
    }

    suspend fun deleteAllResults() {
        gameResultDao.deleteAllResults()
    }
}
