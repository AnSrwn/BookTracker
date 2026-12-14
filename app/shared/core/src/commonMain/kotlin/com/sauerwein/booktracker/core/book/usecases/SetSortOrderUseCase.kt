package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.SortOrder
import org.koin.core.annotation.Factory

@Factory
class SetSortOrderUseCase(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(order: SortOrder) = repository.setSortOrder(order)
}
