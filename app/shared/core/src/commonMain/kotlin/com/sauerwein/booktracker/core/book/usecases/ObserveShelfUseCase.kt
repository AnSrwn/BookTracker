package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.Shelf
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveShelfUseCase(
    private val repository: BookRepository,
) {
    operator fun invoke(): Flow<Shelf> = repository.shelf
}
