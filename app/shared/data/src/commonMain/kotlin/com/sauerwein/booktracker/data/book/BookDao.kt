package com.sauerwein.booktracker.data.book

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/** Use it only through [BookLocalDataSource], which drops writes that come after a sign-out. */
@Dao
internal interface BookDao {
    @Transaction
    @Query("SELECT * FROM shelf WHERE id = $SHELF_ID")
    fun observeShelf(): Flow<ShelfWithBooks?>

    @Query("SELECT * FROM book WHERE id = :id")
    fun observeBook(id: String): Flow<BookEntity?>

    @Query("SELECT * FROM shelf WHERE id = $SHELF_ID")
    suspend fun findShelf(): ShelfEntity?

    @Query("SELECT * FROM book WHERE id = :id")
    suspend fun findBook(id: String): BookEntity?

    @Upsert
    suspend fun saveShelf(shelf: ShelfEntity)

    @Upsert
    suspend fun saveBooks(books: List<BookEntity>)

    @Query("SELECT MIN(position) FROM book")
    suspend fun findFirstPosition(): Int?

    @Query("DELETE FROM shelf")
    suspend fun deleteShelf()

    @Query("DELETE FROM book")
    suspend fun deleteBooks()

    @Transaction
    suspend fun replaceBooks(books: List<BookEntity>) {
        deleteBooks()
        saveBooks(books)
        saveShelf((findShelf() ?: ShelfEntity()).copy(isLoaded = true))
    }

    /** Puts [book] before all others; a stored copy is replaced. Whether the shelf counts as loaded stays as it is. */
    @Transaction
    suspend fun addOnTop(book: BookEntity) {
        val first = findFirstPosition()
        saveBooks(listOf(book.copy(position = if (first == null) 0 else first - 1)))
    }

    /** Keeps the book's place. Does nothing if the book is not on the shelf. */
    @Transaction
    suspend fun updateBook(book: BookEntity) {
        val current = findBook(book.id) ?: return
        saveBooks(listOf(book.copy(position = current.position)))
    }

    @Transaction
    suspend fun saveSortOrder(sortOrder: String) {
        saveShelf((findShelf() ?: ShelfEntity()).copy(sortOrder = sortOrder))
    }

    @Transaction
    suspend fun deleteAll() {
        deleteBooks()
        deleteShelf()
    }
}
