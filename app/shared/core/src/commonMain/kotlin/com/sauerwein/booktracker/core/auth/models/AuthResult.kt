package com.sauerwein.booktracker.core.auth.models

enum class AuthResult {
    SUCCESS,

    /** The user closed the browser before the flow finished. */
    CANCELLED,
    FAILED,
}
