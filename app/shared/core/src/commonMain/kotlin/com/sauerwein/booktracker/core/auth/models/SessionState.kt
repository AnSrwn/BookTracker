package com.sauerwein.booktracker.core.auth.models

sealed interface SessionState {
    /** The stored session has not been read yet, right after the app starts. */
    data object Loading : SessionState

    data object SignedOut : SessionState

    data class SignedIn(
        val account: Account,
    ) : SessionState
}
