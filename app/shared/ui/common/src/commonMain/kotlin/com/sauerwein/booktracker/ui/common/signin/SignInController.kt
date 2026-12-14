package com.sauerwein.booktracker.ui.common.signin

import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.auth.usecases.FinishSignInUseCase
import com.sauerwein.booktracker.core.auth.usecases.StartSignInUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import org.koin.core.annotation.Singleton

/**
 * App-wide login. Any screen calls [signIn]; the [SignInBrowserHost] in the app shell shows the
 * browser. It lives outside the screens, so a login survives an Android rotation. The login runs in
 * the caller's coroutine: when the calling screen goes away, the login ends and a late redirect is ignored.
 */
@Singleton
class SignInController(
    private val startSignIn: StartSignInUseCase,
    private val finishSignIn: FinishSignInUseCase,
) {
    private data class Open(
        val request: SignInRequest,
        val result: CompletableDeferred<BrowserResult>,
        val claimed: Boolean = false,
    )

    private val running = Mutex()

    // Updated atomically, so several hosts can race for the same request
    private val open = MutableStateFlow<Open?>(null)

    /** The page a host should show, or null. */
    val request: Flow<SignInRequest?> = open.map { it?.request }.distinctUntilChanged()

    /** One login at a time: a second call while one runs returns [AuthResult.CANCELLED] at once. */
    suspend fun signIn(kind: SignInKind): AuthResult {
        if (!running.tryLock()) return AuthResult.CANCELLED

        try {
            val result = CompletableDeferred<BrowserResult>()
            open.value = Open(startSignIn(kind), result)

            val browser =
                try {
                    result.await()
                } finally {
                    open.value = null
                }

            return when (browser) {
                is BrowserResult.Redirect -> finishSignIn(browser.uri)
                BrowserResult.Cancelled -> AuthResult.CANCELLED
                BrowserResult.Failed -> AuthResult.FAILED
            }
        } finally {
            running.unlock()
        }
    }

    /**
     * True for the first host that asks for [request]; only that host opens the browser. A host
     * rebuilt after a rotation gets false, so the browser does not open twice.
     */
    fun claim(request: SignInRequest): Boolean {
        var won = false
        open.update { current ->
            won = current != null && current.request == request && !current.claimed
            if (won) current?.copy(claimed = true) else current
        }

        return won
    }

    /** A result after the login ended, such as a late redirect, is ignored. */
    fun onBrowserResult(result: BrowserResult) {
        open.value?.result?.complete(result)
    }
}
