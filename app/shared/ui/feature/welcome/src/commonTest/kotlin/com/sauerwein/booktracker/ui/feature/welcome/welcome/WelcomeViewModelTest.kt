package com.sauerwein.booktracker.ui.feature.welcome.welcome

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.AuthResult
import com.sauerwein.booktracker.core.auth.SessionState
import com.sauerwein.booktracker.core.auth.usecases.CreateAccountUseCase
import com.sauerwein.booktracker.core.auth.usecases.SignInUseCase
import com.sauerwein.booktracker.core.server.Server
import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import kotlinx.coroutines.CompletableDeferred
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
            signIn = SignInUseCase(auth),
            createAccount = CreateAccountUseCase(auth),
            observeServer = ObserveServerUseCase(FakeServerRepository(switchAvailable)),
        )

    @Test
    fun signInShowsLoadingUntilTheBrowserCloses() =
        runTest {
            val viewModel = viewModel()

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            assertTrue(viewModel.state.value.signingIn)
            assertTrue(viewModel.state.value.busy)

            auth.finish(AuthResult.SUCCESS)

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
            auth.finish(AuthResult.FAILED)

            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowSignInFailed), effects)
        }

    @Test
    fun aCancelledSignInShowsNothing() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.SignInClicked)
            auth.finish(AuthResult.CANCELLED)

            assertEquals(emptyList(), effects)
        }

    @Test
    fun createAccountWithoutASessionShowsTheConfirmEmailHint() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            assertTrue(viewModel.state.value.creatingAccount)

            auth.finish(AuthResult.CANCELLED)

            assertFalse(viewModel.state.value.creatingAccount)
            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowConfirmEmailHint), effects)
        }

    @Test
    fun aFailedCreateAccountAlsoShowsTheConfirmEmailHint() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            auth.finish(AuthResult.FAILED)

            assertEquals(listOf<WelcomeEffect>(WelcomeEffect.ShowConfirmEmailHint), effects)
        }

    @Test
    fun createAccountWithASessionShowsNothing() =
        runTest {
            val viewModel = viewModel()
            val effects = collectEffects(viewModel)

            viewModel.onEvent(WelcomeEvent.CreateAccountClicked)
            auth.finish(AuthResult.SUCCESS)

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

    private fun kotlinx.coroutines.test.TestScope.collectEffects(viewModel: WelcomeViewModel): List<WelcomeEffect> {
        val effects = mutableListOf<WelcomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

        return effects
    }
}

/** Each sign-in or create-account call waits until the test calls [finish]. */
private class FakeAuthRepository : AuthRepository {
    override val session: StateFlow<SessionState> = MutableStateFlow(SessionState.SignedOut)

    var calls = 0

    private var result = CompletableDeferred<AuthResult>()

    fun finish(value: AuthResult) {
        result.complete(value)
    }

    override suspend fun signIn(): AuthResult = await()

    override suspend fun createAccount(): AuthResult = await()

    override suspend fun signOut() = Unit

    private suspend fun await(): AuthResult {
        calls++

        return result.await().also { result = CompletableDeferred() }
    }
}

private class FakeServerRepository(
    override val isSwitchAvailable: Boolean,
) : ServerRepository {
    override val current: StateFlow<Server> = MutableStateFlow(Server.DEV)

    override suspend fun switchTo(server: Server) = Unit
}
