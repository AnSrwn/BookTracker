package com.sauerwein.booktracker.ui.feature.account.about

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

/** Receives every event of [AboutScreen] and turns it into navigation effects (D53, D54). Placeholder: no state yet. */
@KoinViewModel
class AboutViewModel : ScreenViewModel<Unit, AboutEvent, AboutEffect>(Unit) {
    override fun onEvent(event: AboutEvent) {
        when (event) {
            AboutEvent.BackClicked -> sendEffect(AboutEffect.NavigateBack)
        }
    }
}
