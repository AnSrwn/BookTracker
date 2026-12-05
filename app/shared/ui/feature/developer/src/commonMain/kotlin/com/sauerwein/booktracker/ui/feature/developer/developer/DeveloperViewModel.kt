package com.sauerwein.booktracker.ui.feature.developer.developer

import androidx.lifecycle.viewModelScope
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import com.sauerwein.booktracker.core.server.usecases.SwitchServerUseCase
import com.sauerwein.booktracker.ui.common.ScreenViewModel
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class DeveloperViewModel(
    observeServer: ObserveServerUseCase,
    private val switchServer: SwitchServerUseCase,
) : ScreenViewModel<DeveloperState, DeveloperEvent, DeveloperEffect>(DeveloperState(current = observeServer().value)) {
    init {
        observeServer().collectIntoState { copy(current = it) }
    }

    override fun onEvent(event: DeveloperEvent) {
        when (event) {
            DeveloperEvent.BackClicked -> {
                if (!state.value.switching) sendEffect(DeveloperEffect.NavigateBack)
            }

            is DeveloperEvent.ServerClicked -> {
                val state = state.value

                if (event.server != state.current && !state.switching) updateState { copy(pending = event.server) }
            }

            DeveloperEvent.SwitchConfirmed -> {
                confirmSwitch()
            }

            DeveloperEvent.SwitchDismissed -> {
                if (!state.value.switching) updateState { copy(pending = null) }
            }
        }
    }

    private fun confirmSwitch() {
        val target = state.value.pending ?: return
        if (state.value.switching) return

        updateState { copy(switching = true) }

        viewModelScope.launch {
            switchServer(target)

            updateState { copy(switching = false, pending = null) }
            sendEffect(DeveloperEffect.NavigateBack)
        }
    }
}
