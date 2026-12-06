package com.sauerwein.booktracker.data.platform

import io.ktor.client.engine.HttpClientEngineFactory

internal expect fun secureRandomBytes(size: Int): ByteArray

internal expect fun sha256(input: ByteArray): ByteArray

/** ISO 639 code of the device's first language, e.g. `de`. */
internal expect fun deviceLanguage(): String

internal expect val httpEngine: HttpClientEngineFactory<*>
