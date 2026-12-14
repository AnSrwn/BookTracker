package com.sauerwein.booktracker.data.database

import androidx.room3.Room
import androidx.room3.RoomDatabase

internal actual fun appDatabaseBuilder(path: String): RoomDatabase.Builder<AppDatabase> = Room.databaseBuilder<AppDatabase>(name = path)
