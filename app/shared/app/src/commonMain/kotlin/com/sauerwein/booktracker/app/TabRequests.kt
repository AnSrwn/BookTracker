package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.ui.navigation.AppTab
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.koin.core.annotation.Singleton

/** Carries a screen's wish to open another tab to the tab bar, which is native on iOS. */
@Singleton
class TabRequests {
    private val mutableRequests = MutableSharedFlow<AppTab>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val requests: SharedFlow<AppTab> = mutableRequests.asSharedFlow()

    fun open(tab: AppTab) {
        mutableRequests.tryEmit(tab)
    }
}
