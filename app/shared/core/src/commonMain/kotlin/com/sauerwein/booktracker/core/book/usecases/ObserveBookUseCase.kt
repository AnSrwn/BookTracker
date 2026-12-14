package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.Book
import com.sauerwein.booktracker.core.book.BookId
import com.sauerwein.booktracker.core.book.BookRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveBookUseCase(
    private val repository: BookRepository,
) {
    operator fun invoke(id: BookId): Flow<Book?> = repository.book(id)
}
