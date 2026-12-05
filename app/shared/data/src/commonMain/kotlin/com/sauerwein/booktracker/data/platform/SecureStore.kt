package com.sauerwein.booktracker.data.platform

/**
 * Encrypted storage for secrets such as tokens: Keychain on iOS, a Keystore key on Android. Each
 * platform creates one at start, since it needs platform objects.
 */
interface SecureStore {
    /**
     * Null if nothing is stored, or if the value can never be read again (its key is gone); then
     * the value is deleted. Throws on a temporary error and keeps the value.
     */
    fun read(key: String): String?

    /**
     * Throws if the value could not be stored. On Android a broken key is replaced first, which loses
     * the values stored with it.
     */
    fun write(
        key: String,
        value: String,
    )

    fun delete(key: String)
}
