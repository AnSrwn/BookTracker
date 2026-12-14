package com.sauerwein.booktracker.ui.common.signin

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.auth.usecases.FinishSignInUseCase
import com.sauerwein.booktracker.core.auth.usecases.StartSignInUseCase
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SignInControllerTest {
    private val auth = FakeAuthRepository()

    private val controller = SignInController(StartSignInUseCase(auth), FinishSignInUseCase(auth))

    private fun TestScope.startSignIn(kind: SignInKind = SignInKind.SIGN_IN): Deferred<AuthResult> =
        backgroundScope.async(UnconfinedTestDispatcher(testScheduler)) { controller.signIn(kind) }

    @Test
    fun aRedirectFinishesTheLoginWithIt() =
        runTest {
            val result = startSignIn(SignInKind.CREATE_ACCOUNT)
            assertEquals(auth.request, controller.request.first())
            assertEquals(listOf(SignInKind.CREATE_ACCOUNT), auth.started)

            controller.onBrowserResult(BrowserResult.Redirect("booktracker-dev://auth/callback?code=abc"))

            assertEquals(AuthResult.SUCCESS, result.await())
            assertEquals(listOf("booktracker-dev://auth/callback?code=abc"), auth.finished)
            assertNull(controller.request.first())
        }

    @Test
    fun closingTheBrowserCancelsWithoutFinishing() =
        runTest {
            val result = startSignIn()

            controller.onBrowserResult(BrowserResult.Cancelled)

            assertEquals(AuthResult.CANCELLED, result.await())
            assertTrue(auth.finished.isEmpty())
        }

    @Test
    fun aBrowserThatCannotOpenFails() =
        runTest {
            val result = startSignIn()

            controller.onBrowserResult(BrowserResult.Failed)

            assertEquals(AuthResult.FAILED, result.await())
            assertTrue(auth.finished.isEmpty())
        }

    @Test
    fun aSecondLoginWhileOneRunsIsCancelledAtOnce() =
        runTest {
            val first = startSignIn()

            assertEquals(AuthResult.CANCELLED, controller.signIn(SignInKind.SIGN_IN))
            assertEquals(1, auth.started.size)

            controller.onBrowserResult(BrowserResult.Redirect("booktracker-dev://auth/callback"))
            assertEquals(AuthResult.SUCCESS, first.await())
        }

    @Test
    fun onlyTheFirstHostClaimsTheRequest() =
        runTest {
            startSignIn()

            assertTrue(controller.claim(auth.request))
            assertFalse(controller.claim(auth.request))
        }

    @Test
    fun anOldRequestCannotBeClaimed() =
        runTest {
            assertFalse(controller.claim(auth.request))
        }

    @Test
    fun aLoginEndsWhenItsCallerGoesAway() =
        runTest {
            startSignIn().cancel()
            testScheduler.runCurrent()

            // No host opens the browser for it, and a late redirect is ignored
            assertNull(controller.request.first())
            assertFalse(controller.claim(auth.request))

            controller.onBrowserResult(BrowserResult.Redirect("booktracker-dev://auth/callback"))
            assertTrue(auth.finished.isEmpty())

            // The next login is not blocked by the old one
            val next = startSignIn()
            assertEquals(2, auth.started.size)

            controller.onBrowserResult(BrowserResult.Cancelled)
            assertEquals(AuthResult.CANCELLED, next.await())
        }

    @Test
    fun aResultAfterTheLoginEndedIsIgnored() =
        runTest {
            controller.onBrowserResult(BrowserResult.Redirect("booktracker-dev://auth/callback"))

            assertTrue(auth.finished.isEmpty())
        }
}

private class FakeAuthRepository : AuthRepository {
    override val session: StateFlow<SessionState> = MutableStateFlow(SessionState.SignedOut)

    val request = SignInRequest("https://keycloak.example/auth", "booktracker-dev")

    val started = mutableListOf<SignInKind>()

    val finished = mutableListOf<String>()

    override suspend fun startSignIn(kind: SignInKind): SignInRequest {
        started += kind

        return request
    }

    override suspend fun finishSignIn(redirectUri: String): AuthResult {
        finished += redirectUri

        return AuthResult.SUCCESS
    }

    override suspend fun signOut() = Unit
}
