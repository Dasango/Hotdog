package com.example.hotdog.core.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers

object DatabaseFactory {
    const val NOMBRE = "hotdog.db"

    fun crear(context: Context): HotdogDatabase =
        Room.databaseBuilder<HotdogDatabase>(context.applicationContext, NOMBRE)
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
}
