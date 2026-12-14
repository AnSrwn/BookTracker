package com.sauerwein.booktracker.data.book

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

/** A copy of what the backend knows, plus settings of the shelf. Emptied on sign out (ADR-004). */
@Database(entities = [BookEntity::class, ShelfEntity::class], version = 1, exportSchema = false)
@ColumnTypeConverters(AuthorsConverter::class)
@ConstructedBy(BookDatabaseConstructor::class)
internal abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

// Room generates the actual objects
@Suppress("KotlinNoActualForExpect")
internal expect object BookDatabaseConstructor : RoomDatabaseConstructor<BookDatabase> {
    override fun initialize(): BookDatabase
}

/** Room has no common builder for a database file. */
internal expect fun bookDatabaseBuilder(path: String): RoomDatabase.Builder<BookDatabase>
