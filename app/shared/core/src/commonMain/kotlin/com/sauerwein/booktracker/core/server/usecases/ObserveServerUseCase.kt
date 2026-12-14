package com.sauerwein.booktracker.core.server.usecases

import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.Factory

@Factory
class ObserveServerUseCase(
    private val repository: ServerRepository,
) {
    val isSwitchAvailable: Boolean get() = repository.isSwitchAvailable

    operator fun invoke(): StateFlow<Server> = repository.current
}
