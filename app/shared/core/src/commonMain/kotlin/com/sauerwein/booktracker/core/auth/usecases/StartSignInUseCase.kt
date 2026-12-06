package com.sauerwein.booktracker.core.auth.usecases

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.SignInKind
import com.sauerwein.booktracker.core.auth.SignInRequest
import org.koin.core.annotation.Factory

@Factory
class StartSignInUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(kind: SignInKind): SignInRequest = repository.startSignIn(kind)
}
