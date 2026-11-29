package com.sauerwein.booktracker.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel of one screen: takes [Event]s, publishes one [State] and sends one-off [Effect]s. */
abstract class ScreenViewModel<State : Any, Event : Any, Effect : Any>(
    initialState: State,
) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<State> = mutableState.asStateFlow()

    // Unlimited, so sendEffect never fails or suspends. An effect waits here until the screen
    // collects again, e.g. while the app is in the background or an iOS tab is not visible.
    private val effectChannel = Channel<Effect>(Channel.UNLIMITED)

    /** Collected once by [ScreenHost]. Every effect is delivered to exactly one collector. */
    val effects: Flow<Effect> = effectChannel.receiveAsFlow()

    abstract fun onEvent(event: Event)

    protected fun updateState(transform: State.() -> State) {
        mutableState.update(transform)
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }

    /** Keeps the state in step with [this] flow, e.g. from the database, as long as the ViewModel lives. */
    protected fun <T> Flow<T>.collectIntoState(reduce: State.(T) -> State): Job =
        viewModelScope.launch {
            collect { value -> updateState { reduce(value) } }
        }
}
