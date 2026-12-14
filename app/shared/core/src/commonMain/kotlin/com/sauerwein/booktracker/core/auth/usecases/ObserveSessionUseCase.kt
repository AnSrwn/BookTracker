package com.sauerwein.booktracker.core.auth.usecases

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.SessionState
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Factory

@Factory
class ObserveSessionUseCase(
    private val repository: AuthRepository,
) {
    operator fun invoke(): StateFlow<SessionState> = repository.session
}
