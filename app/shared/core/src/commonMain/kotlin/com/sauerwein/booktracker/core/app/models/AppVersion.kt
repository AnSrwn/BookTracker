package com.sauerwein.booktracker.core.app.models

/** The version name the user sees, e.g. `0.1.0`. Known only at start, so not a Koin definition. */
data class AppVersion(
    val name: String,
)
