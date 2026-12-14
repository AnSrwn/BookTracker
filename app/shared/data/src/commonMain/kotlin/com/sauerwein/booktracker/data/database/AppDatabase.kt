package com.sauerwein.booktracker.data.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.sauerwein.booktracker.data.book.AuthorsConverter
import com.sauerwein.booktracker.data.book.BookDao
import com.sauerwein.booktracker.data.book.BookEntity
import com.sauerwein.booktracker.data.book.ShelfEntity

/** A copy of what the backend knows, plus settings of the shelf. Emptied on sign out (ADR-004). */
@Database(entities = [BookEntity::class, ShelfEntity::class], version = 1, exportSchema = false)
@ColumnTypeConverters(AuthorsConverter::class)
@ConstructedBy(AppDatabaseConstructor::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

// Room generates the actual objects
@Suppress("KotlinNoActualForExpect")
internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/** Room has no common builder for a database file. */
internal expect fun appDatabaseBuilder(path: String): RoomDatabase.Builder<AppDatabase>
