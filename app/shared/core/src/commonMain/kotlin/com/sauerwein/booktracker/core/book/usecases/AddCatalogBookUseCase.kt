package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.AddResult
import org.koin.core.annotation.Factory

@Factory
class AddCatalogBookUseCase(
    private val repository: BookRepository,
) {
    /** [hitId] is the id of a catalog hit, unchanged. */
    suspend operator fun invoke(hitId: String): AddResult = repository.addCatalogBook(hitId)
}
