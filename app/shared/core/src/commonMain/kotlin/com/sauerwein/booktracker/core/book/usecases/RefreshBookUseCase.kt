package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.BookId
import org.koin.core.annotation.Factory

@Factory
class RefreshBookUseCase(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(id: BookId) = repository.refreshBook(id)
}
