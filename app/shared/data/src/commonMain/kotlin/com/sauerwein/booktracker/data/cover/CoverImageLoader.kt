package com.sauerwein.booktracker.data.cover

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.annotation.ExperimentalCoilApi
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import org.koin.core.annotation.Singleton
import kotlin.time.Clock

/** Covers come from public book sites, so this client never sends the access token. */
@Singleton
class CoverImageLoader internal constructor(
    private val engine: HttpClientEngine,
    private val cache: CoverCache,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoilApi::class)
    fun create(context: PlatformContext): ImageLoader =
        ImageLoader
            .Builder(context)
            .memoryCache { cache.memory }
            .diskCache { cache.disk }
            .components {
                add(KtorNetworkFetcherFactory(httpClient = { httpClient() }, cacheStrategy = { CoverCacheStrategy(clock) }))
            }.build()

    private fun httpClient() =
        HttpClient(engine) {
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 30_000
            }
        }
}
