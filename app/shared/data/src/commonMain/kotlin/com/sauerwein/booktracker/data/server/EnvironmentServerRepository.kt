package com.sauerwein.booktracker.data.server

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.config.AppEnvironment
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton

@Singleton
internal class EnvironmentServerRepository(
    private val environment: CurrentEnvironment,
    private val auth: AuthRepository,
    scope: ApplicationScope,
) : ServerRepository {
    override val isSwitchAvailable: Boolean get() = environment.canSwitch

    override val current: StateFlow<Server> =
        environment.flow.map { it.server }.stateIn(scope, SharingStarted.Eagerly, environment.value.server)

    override suspend fun switchTo(server: Server) {
        if (server == environment.value.server) return
        check(environment.canSwitch) { "Only the dev app can switch the server" }

        // The sign-out removes the screen that called this, which cancels its scope; the switch must finish anyway
        withContext(NonCancellable) {
            // Tokens and local data belong to one server, so data of two servers never mix
            auth.signOut()
            environment.switchTo(AppEnvironment.of(server))
        }
    }
}
