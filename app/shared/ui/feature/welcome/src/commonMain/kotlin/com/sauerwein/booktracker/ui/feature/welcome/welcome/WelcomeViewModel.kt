package com.sauerwein.booktracker.ui.feature.welcome.welcome

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.auth.AuthResult
import com.sauerwein.booktracker.core.auth.usecases.CreateAccountUseCase
import com.sauerwein.booktracker.core.auth.usecases.SignInUseCase
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class WelcomeViewModel(
    private val signIn: SignInUseCase,
    private val createAccount: CreateAccountUseCase,
    observeServer: ObserveServerUseCase,
) : ScreenViewModel<WelcomeState, WelcomeEvent, WelcomeEffect>(WelcomeState(showDeveloper = observeServer.isSwitchAvailable)) {
    override fun onEvent(event: WelcomeEvent) {
        when (event) {
            WelcomeEvent.SignInClicked -> startSignIn()
            WelcomeEvent.CreateAccountClicked -> startCreateAccount()
            WelcomeEvent.DeveloperClicked -> if (!state.value.busy) sendEffect(WelcomeEffect.OpenDeveloper)
        }
    }

    // On success the app shell swaps this screen for the tabs, so success needs no effect here
    private fun startSignIn() {
        if (state.value.busy) return

        updateState { copy(signingIn = true) }

        viewModelScope.launch {
            val result = signIn()
            updateState { copy(signingIn = false) }

            if (result == AuthResult.FAILED) sendEffect(WelcomeEffect.ShowSignInFailed)
        }
    }

    // Keycloak asks a new user to confirm the email before the first sign-in, so the sheet usually
    // closes without a session. The hint tells the user what to do next.
    private fun startCreateAccount() {
        if (state.value.busy) return

        updateState { copy(creatingAccount = true) }

        viewModelScope.launch {
            val result = createAccount()
            updateState { copy(creatingAccount = false) }

            if (result != AuthResult.SUCCESS) sendEffect(WelcomeEffect.ShowConfirmEmailHint)
        }
    }
}
