package com.sauerwein.booktracker.core.server.usecases

import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import org.koin.core.annotation.Factory

@Factory
class SwitchServerUseCase(
    private val repository: ServerRepository,
) {
    suspend operator fun invoke(server: Server) = repository.switchTo(server)
}
