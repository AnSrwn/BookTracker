package com.sauerwein.booktracker.ui.feature.welcome.welcome

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.auth.usecases.FinishSignInUseCase
import com.sauerwein.booktracker.core.auth.usecases.StartSignInUseCase
import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import com.sauerwein.booktracker.ui.common.signin.BrowserResult
import com.sauerwein.booktracker.ui.common.signin.SignInController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {
    private val auth = FakeAuthRepository()

    private val signIn = SignInController(StartSignInUseCase(auth), FinishSignInUseCase(auth))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(switchAvailable: Boolean = false) =
        WelcomeViewModel(
            signIn = signIn,
            observeServer = ObserveServerUseCase(FakeServerRepository(switchAvailable)),
        )

    @Test
    fun signInShowsLoadingUntilTheBrowserCloses() =
        runTest {
            val viewModel = viewModel()

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            assertTrue(viewModel.state.value.signingIn)
            assertTrue(viewModel.state.value.busy)

            finish(AuthResult.SUCCESS)

            assertFalse(viewModel.state.value.signingIn)
        }

    @Test
    fun aSecondTapWhileBusyStartsNothing() =
        runTest {
            val viewModel = viewModel()

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            viewModel.onEvent(WelcomeEvent.SignInClicked)

            assertEquals(1, auth.calls)
            assertFalse(viewModel.state.value.creatingAccount)
        }

    @Test
    fun aFailedSignInShowsAMessage() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            finish(AuthResult.FAILED)

            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowSignInFailed), effects)
        }

    @Test
    fun aCancelledSignInShowsNothing() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            finish(AuthResult.CANCELLED)

            assertEquals(emptyList(), effects)
        }

    @Test
    fun createAccountWithoutASessionShowsTheConfirmEmailHint() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            assertTrue(viewModel.state.value.creatingAccount)

            finish(AuthResult.CANCELLED)

            assertFalse(viewModel.state.value.creatingAccount)
            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowConfirmEmailHint), effects)
        }

    @Test
    fun aFailedCreateAccountAlsoShowsTheConfirmEmailHint() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            finish(AuthResult.FAILED)

            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowConfirmEmailHint), effects)
        }

    @Test
    fun createAccountWithASessionShowsNothing() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            finish(AuthResult.SUCCESS)

            assertEquals(emptyList(), effects)
        }

    @Test
    fun theDeveloperButtonShowsOnlyWhenTheServerCanBeSwitched() {
        assertTrue(viewModel(switchAvailable = true).state.value.showDeveloper)
        assertFalse(viewModel(switchAvailable = false).state.value.showDeveloper)
    }

    @Test
    fun theDeveloperButtonOpensTheDeveloperScreen() =
        runTest {
            val viewModel = viewModel(switchAvailable = true)
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.DeveloperClicked)

            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.OpenDeveloper), effects)
        }

    /** Closes the browser so that the login ends with [result]. */
    private fun finish(result: AuthResult) {
        if (result == AuthResult.CANCELLED) {
            signIn.onBrowserResult(BrowserResult.Cancelled)
        } else {
            auth.finishResult = result
            signIn.onBrowserResult(BrowserResult.Redirect("booktracker-dev://auth/callback"))
        }
    }

    private fun kotlinx.coroutines.test.TestScope.collectEffects(viewModel: WelcomeViewModel): List<WelcomeEffect> {
        val effects = mutableListOf<WelcomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

        return effects
    }
}

/** Counts started logins; a redirect ends with [finishResult]. */
private class FakeAuthRepository : AuthRepository {
    override val session: StateFlow<SessionState> = MutableStateFlow(SessionState.SignedOut)

    var calls = 0

    var finishResult = AuthResult.SUCCESS

    override suspend fun startSignIn(kind: SignInKind): SignInRequest {
        calls++

        return SignInRequest("https://keycloak.example/auth?n=$calls", "booktracker-dev")
    }

    override suspend fun finishSignIn(redirectUri: String): AuthResult = finishResult

    override suspend fun signOut() = Unit
}

private class FakeServerRepository(
    override val isSwitchAvailable: Boolean,
) : ServerRepository {
    override val current: StateFlow<Server> = MutableStateFlow(Server.DEV)

    override suspend fun switchTo(server: Server) = Unit
}
