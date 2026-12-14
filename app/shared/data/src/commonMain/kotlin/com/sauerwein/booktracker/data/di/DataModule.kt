package com.sauerwein.booktracker.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.book.BookDao
import com.sauerwein.booktracker.data.book.bookDatabaseBuilder
import com.sauerwein.booktracker.data.platform.LocalFiles
import com.sauerwein.booktracker.data.platform.httpEngine
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton
import kotlin.time.Clock

@Module
@Configuration
@ComponentScan("com.sauerwein.booktracker.data")
class DataModule {
    @Singleton
    fun applicationScope(): ApplicationScope = ApplicationScope(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    @Singleton
    fun clock(): Clock = Clock.System

    /** Shared by all clients, so they share their connections. */
    @Singleton
    fun httpClientEngine(): HttpClientEngine = httpEngine.create()

    /**
     * For Keycloak only, without an `Authorization` header: its endpoints know the app by its client
     * id. The API has its own client with `installBearerAuth`; on this one, a refresh would wait for
     * itself forever.
     */
    @Singleton
    fun httpClient(engine: HttpClientEngine): HttpClient =
        HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }

            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 20_000
            }
        }

    /** The database only copies what the backend has, so after a schema change it starts empty (ADR-004). */
    @Singleton
    internal fun bookDao(
        @Provided files: LocalFiles,
    ): BookDao =
        bookDatabaseBuilder(files.databasePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
            .bookDao()
}
