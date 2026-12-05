package com.sauerwein.booktracker.core.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<SessionState>

    suspend fun signIn(): AuthResult

    suspend fun createAccount(): AuthResult

    /** Ends the session on the server where possible and always on the device, local data included. */
    suspend fun signOut()
}
