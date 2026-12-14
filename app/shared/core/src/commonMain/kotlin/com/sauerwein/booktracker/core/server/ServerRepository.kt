package com.sauerwein.booktracker.core.server

import com.sauerwein.booktracker.core.server.models.Server
import kotlinx.coroutines.flow.StateFlow

interface ServerRepository {
    /** True in dev builds only. */
    val isSwitchAvailable: Boolean

    val current: StateFlow<Server>

    /** Signs out and clears local data first, so data of two servers never mix. */
    suspend fun switchTo(server: Server)
}
