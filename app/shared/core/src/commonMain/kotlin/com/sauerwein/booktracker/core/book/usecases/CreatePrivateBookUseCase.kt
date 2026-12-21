package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.PrivateBookDraft
import com.sauerwein.booktracker.core.book.models.SaveResult
import org.koin.core.annotation.Factory

@Factory
class CreatePrivateBookUseCase(
    private val repository: BookRepository,
) {
    suspend operator fun invoke(draft: PrivateBookDraft): SaveResult = repository.createPrivateBook(draft)
}
