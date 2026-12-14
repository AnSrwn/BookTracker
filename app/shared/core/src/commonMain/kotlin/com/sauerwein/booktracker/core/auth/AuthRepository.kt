package com.sauerwein.booktracker.core.auth

import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<SessionState>

    /** Starts a login and returns the page to show. A new start replaces one that has not finished. */
    suspend fun startSignIn(kind: SignInKind): SignInRequest

    /** Checks the redirect the browser returned for the last started login and signs in with it. */
    suspend fun finishSignIn(redirectUri: String): AuthResult

    /** Ends the session on the server where possible and always on the device, local data included. */
    suspend fun signOut()
}
