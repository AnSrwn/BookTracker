package com.sauerwein.booktracker.core.auth.usecases

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.AuthResult
import org.koin.core.annotation.Factory

@Factory
class SignInUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): AuthResult = repository.signIn()
}
