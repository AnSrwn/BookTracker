package com.sauerwein.booktracker.data.book

import androidx.room3.Room
import androidx.room3.RoomDatabase

internal actual fun bookDatabaseBuilder(path: String): RoomDatabase.Builder<BookDatabase> = Room.databaseBuilder<BookDatabase>(name = path)
