package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.Singleton

/** Carries a screen's wish to open another tab to the tab bar, which is native on iOS. */
@Singleton
class TabRequests {
    private val mutableRequests = MutableSharedFlow<AppTab>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val requests: SharedFlow<AppTab> = mutableRequests.asSharedFlow()

    // Held until the tab's stack takes it: on iOS a tab that was never shown has no stack yet
    private val mutablePendingRoots = MutableStateFlow<Map<AppTab, AppNavKey>>(emptyMap())

    val pendingRoots: StateFlow<Map<AppTab, AppNavKey>> = mutablePendingRoots.asStateFlow()

    fun open(tab: AppTab) {
        mutableRequests.tryEmit(tab)
    }

    /** Opens [tab] and asks its stack to start anew with [root]. */
    fun open(
        tab: AppTab,
        root: AppNavKey,
    ) {
        mutablePendingRoots.update { it + (tab to root) }
        open(tab)
    }

    /** Returns the root asked for [tab] and forgets it, so it is applied once. */
    fun takePendingRoot(tab: AppTab): AppNavKey? {
        var taken: AppNavKey? = null
        mutablePendingRoots.update { pending ->
            taken = pending[tab]
            pending - tab
        }
        return taken
    }
}
