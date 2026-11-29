package com.sauerwein.booktracker.ui.feature.account.overview

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

/** Receives every event of [AccountScreen] and turns it into navigation effects (D53, D54). Placeholder: no state yet. */
@KoinViewModel
class AccountViewModel : ScreenViewModel<Unit, AccountEvent, AccountEffect>(Unit) {
    override fun onEvent(event: AccountEvent) {
        when (event) {
            AccountEvent.AboutClicked -> sendEffect(AccountEffect.OpenAbout)
        }
    }
}
