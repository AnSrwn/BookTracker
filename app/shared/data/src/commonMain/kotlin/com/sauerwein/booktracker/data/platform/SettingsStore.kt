package com.sauerwein.booktracker.data.platform

/** Plain, unencrypted settings. Declared at start like [SecureStore]. */
interface SettingsStore {
    fun read(key: String): String?

    fun write(
        key: String,
        value: String,
    )
}
