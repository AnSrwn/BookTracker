package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.core.book.usecases.RefreshBooksUseCase
import com.sauerwein.booktracker.data.ApplicationScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.annotation.Singleton

/** Decides when the books refresh without the user asking for it. */
@Singleton
class BookRefreshTrigger(
    observeSession: ObserveSessionUseCase,
    private val refreshBooks: RefreshBooksUseCase,
    private val scope: ApplicationScope,
) {
    private val session = observeSession()

    /** Call once at app start. Refreshes now if someone is signed in, and after every later sign-in. */
    fun start() {
        scope.launch {
            session
                .map { it is SessionState.SignedIn }
                .distinctUntilChanged()
                .collectLatest { signedIn -> if (signedIn) refreshBooks() }
        }
    }

    /** Call when the app comes back to the foreground. */
    fun onForeground() {
        if (session.value is SessionState.SignedIn) scope.launch { refreshBooks() }
    }
}
