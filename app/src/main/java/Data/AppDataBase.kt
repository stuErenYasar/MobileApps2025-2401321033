package com.totimind.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GameResult::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun gameResultDao(): GameResultDao
}