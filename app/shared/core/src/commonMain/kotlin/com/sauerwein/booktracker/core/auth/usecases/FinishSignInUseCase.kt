package com.sauerwein.booktracker.core.auth.usecases

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.AuthResult
import org.koin.core.annotation.Factory

@Factory
class FinishSignInUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(redirectUri: String): AuthResult = repository.finishSignIn(redirectUri)
}
