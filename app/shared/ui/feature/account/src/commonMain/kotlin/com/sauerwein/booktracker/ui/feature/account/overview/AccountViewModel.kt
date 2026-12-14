package com.sauerwein.booktracker.ui.feature.account.overview

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.app.models.AppVersion
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.core.auth.usecases.SignOutUseCase
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
class AccountViewModel(
    observeSession: ObserveSessionUseCase,
    observeServer: ObserveServerUseCase,
    private val signOut: SignOutUseCase,
    @Provided appVersion: AppVersion,
) : ScreenViewModel<AccountState, AccountEvent, AccountEffect>(
        AccountState(version = appVersion.name, showDeveloper = observeServer.isSwitchAvailable),
    ) {
    init {
        // Keeps the last account after sign-out, so the screen does not flash empty while the tabs leave
        observeSession().filterIsInstance<SessionState.SignedIn>().collectIntoState { copy(account = it.account) }
    }

    override fun onEvent(event: AccountEvent) {
        when (event) {
            AccountEvent.AboutClicked -> sendEffect(AccountEffect.OpenAbout)
            AccountEvent.DeveloperClicked -> sendEffect(AccountEffect.OpenDeveloper)
            AccountEvent.SignOutClicked -> startSignOut()
        }
    }

    // The app shell swaps the tabs for the welcome screen once the session ends
    private fun startSignOut() {
        if (state.value.signingOut) return

        updateState { copy(signingOut = true) }

        viewModelScope.launch { signOut() }
    }
}
