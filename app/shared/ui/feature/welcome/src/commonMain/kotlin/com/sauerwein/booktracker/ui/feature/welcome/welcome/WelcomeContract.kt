package com.sauerwein.booktracker.ui.feature.welcome.welcome

data class WelcomeState(
    val signingIn: Boolean = false,
    val creatingAccount: Boolean = false,
    val showDeveloper: Boolean = false,
) {
    /** One browser sheet at a time, so both buttons wait while one runs. */
    val busy: Boolean get() = signingIn || creatingAccount
}

sealed interface WelcomeEvent {
    data object SignInClicked : WelcomeEvent

    data object CreateAccountClicked : WelcomeEvent

    data object DeveloperClicked : WelcomeEvent
}

sealed interface WelcomeEffect {
    data object ShowSignInFailed : WelcomeEffect

    data object ShowConfirmEmailHint : WelcomeEffect

    data object OpenDeveloper : WelcomeEffect
}
