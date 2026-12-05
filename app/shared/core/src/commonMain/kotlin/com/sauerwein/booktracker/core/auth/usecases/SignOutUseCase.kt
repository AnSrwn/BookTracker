package com.sauerwein.booktracker.core.auth.usecases

import com.sauerwein.booktracker.core.auth.AuthRepository
import org.koin.core.annotation.Factory

@Factory
class SignOutUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.signOut()
}
