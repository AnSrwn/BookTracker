package com.sauerwein.booktracker.ui.feature.account.overview

import com.sauerwein.booktracker.core.auth.models.Account

data class AccountState(
    /** Null only until the session is read; the tabs show only while someone is signed in. */
    val account: Account? = null,
    val version: String = "",
    val showDeveloper: Boolean = false,
    val signingOut: Boolean = false,
)

sealed interface AccountEvent {
    data object AboutClicked : AccountEvent

    data object DeveloperClicked : AccountEvent

    data object SignOutClicked : AccountEvent
}

sealed interface AccountEffect {
    data object OpenAbout : AccountEffect

    data object OpenDeveloper : AccountEffect
}
