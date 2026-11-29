package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

/** Receives every event of [ManualBookScreen] and turns it into navigation effects (D53, D54). Placeholder: no state yet. */
@KoinViewModel
class ManualBookViewModel : ScreenViewModel<Unit, ManualBookEvent, ManualBookEffect>(Unit) {
    override fun onEvent(event: ManualBookEvent) {
        when (event) {
            ManualBookEvent.BackClicked -> sendEffect(ManualBookEffect.NavigateBack)
        }
    }
}
