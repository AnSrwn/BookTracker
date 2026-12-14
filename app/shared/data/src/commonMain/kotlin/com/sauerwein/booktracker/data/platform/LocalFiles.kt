package com.sauerwein.booktracker.data.platform

/** Absolute paths for what the app stores. Declared at start like [SecureStore]. */
class LocalFiles(
    val databasePath: String,
    /** The system may empty this folder at any time. */
    val coverCachePath: String,
)
