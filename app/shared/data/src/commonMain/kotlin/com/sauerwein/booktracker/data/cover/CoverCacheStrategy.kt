package com.sauerwein.booktracker.data.cover

import coil3.annotation.ExperimentalCoilApi
import coil3.network.CacheStrategy
import coil3.network.CacheStrategy.ReadResult
import coil3.network.CacheStrategy.WriteResult
import coil3.network.NetworkRequest
import coil3.network.NetworkResponse
import coil3.request.Options
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/**
 * Coil also stores "not found" and keeps it forever. Here it counts for a day, so a cover that is
 * added later shows up, and scrolling does not ask for each missing cover again.
 */
@OptIn(ExperimentalCoilApi::class)
internal class CoverCacheStrategy(
    private val clock: Clock,
) : CacheStrategy by CacheStrategy.DEFAULT {
    override suspend fun read(
        cacheResponse: NetworkResponse,
        networkRequest: NetworkRequest,
        options: Options,
    ): ReadResult = if (cacheResponse.isOldFailure(clock.now())) ReadResult(networkRequest) else ReadResult(cacheResponse)

    override suspend fun write(
        cacheResponse: NetworkResponse?,
        networkRequest: NetworkRequest,
        networkResponse: NetworkResponse,
        options: Options,
    ): WriteResult = CacheStrategy.DEFAULT.write(cacheResponse, networkRequest, networkResponse, options).orKeep(cacheResponse)
}

@OptIn(ExperimentalCoilApi::class)
internal fun NetworkResponse.isOldFailure(now: Instant): Boolean {
    val isFailure = code !in 200..299

    return isFailure && now - Instant.fromEpochMilliseconds(responseMillis) >= 1.days
}

/**
 * If the new answer is not stored, e.g. a server error, this stores the old one again. Coil closes
 * the old entry only when it writes, and an open entry can be neither replaced nor deleted.
 */
@OptIn(ExperimentalCoilApi::class)
internal fun WriteResult.orKeep(cacheResponse: NetworkResponse?): WriteResult =
    if (response == null && cacheResponse != null) WriteResult(cacheResponse) else this
