package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import org.koin.core.annotation.Factory

@Factory
class RefreshBooksUseCase(
    private val repository: BookRepository,
) {
    /** Returns false if the books could not be loaded. */
    suspend operator fun invoke(): Boolean = repository.refresh()
}
