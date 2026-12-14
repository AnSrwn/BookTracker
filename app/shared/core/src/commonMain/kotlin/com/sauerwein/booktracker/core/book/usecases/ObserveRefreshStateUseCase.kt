package com.sauerwein.booktracker.core.book.usecases

import com.sauerwein.booktracker.core.book.BookRepository
import com.sauerwein.booktracker.core.book.models.RefreshState
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Factory

@Factory
class ObserveRefreshStateUseCase(
    private val repository: BookRepository,
) {
    operator fun invoke(): StateFlow<RefreshState> = repository.refreshState
}
