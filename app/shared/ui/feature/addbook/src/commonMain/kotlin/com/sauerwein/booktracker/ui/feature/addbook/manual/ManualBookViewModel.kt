package com.sauerwein.booktracker.ui.feature.addbook.manual

import com.sauerwein.booktracker.ui.common.ScreenViewModel
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class ManualBookViewModel : ScreenViewModel<Unit, ManualBookEvent, ManualBookEffect>(Unit) {
    override fun onEvent(event: ManualBookEvent) {
        when (event) {
            ManualBookEvent.BackClicked -> sendEffect(ManualBookEffect.NavigateBack)
        }
    }
}
