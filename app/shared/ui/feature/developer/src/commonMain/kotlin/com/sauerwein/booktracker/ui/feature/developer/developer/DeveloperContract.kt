package com.sauerwein.booktracker.ui.feature.developer.developer

import com.sauerwein.booktracker.core.server.models.Server

data class DeveloperState(
    val current: Server = Server.DEV,
    /** The server the user picked; while set, the confirm dialog shows. */
    val pending: Server? = null,
    val switching: Boolean = false,
)

sealed interface DeveloperEvent {
    data object BackClicked : DeveloperEvent

    data class ServerClicked(
        val server: Server,
    ) : DeveloperEvent

    data object SwitchConfirmed : DeveloperEvent

    data object SwitchDismissed : DeveloperEvent
}

sealed interface DeveloperEffect {
    data object NavigateBack : DeveloperEffect
}
