package com.sauerwein.booktracker.ui.feature.account.overview

import com.sauerwein.booktracker.core.app.models.AppVersion
import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.Account
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.auth.usecases.ObserveSessionUseCase
import com.sauerwein.booktracker.core.auth.usecases.SignOutUseCase
import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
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
class AccountViewModelTest {
    private val jamie = Account(name = "Jamie Reader", email = "jamie@example.com")
    private val auth = FakeAuthRepository(SessionState.SignedIn(jamie))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(switchAvailable: Boolean = false) =
        AccountViewModel(
            observeSession = ObserveSessionUseCase(auth),
            observeServer = ObserveServerUseCase(FakeServerRepository(switchAvailable)),
            signOut = SignOutUseCase(auth),
            appVersion = AppVersion("1.2.3"),
        )

    @Test
    fun theStateShowsTheAccountAndTheVersion() {
        val state = viewModel().state.value

        assertEquals(jamie, state.account)
        assertEquals("1.2.3", state.version)
    }

    @Test
    fun theAccountStaysAfterSignOutWhileTheTabsLeave() {
        val viewModel = viewModel()

        auth.session.value = SessionState.SignedOut

        assertEquals(jamie, viewModel.state.value.account)
    }

    @Test
    fun theDeveloperRowShowsOnlyWhenTheServerCanBeSwitched() {
        assertTrue(viewModel(switchAvailable = true).state.value.showDeveloper)
        assertFalse(viewModel(switchAvailable = false).state.value.showDeveloper)
    }

    @Test
    fun signOutRunsOnceEvenOnTwoTaps() {
        val viewModel = viewModel()

        viewModel.onEvent(AccountEvent.SignOutClicked)
        viewModel.onEvent(AccountEvent.SignOutClicked)

        assertEquals(1, auth.signOuts)
        assertTrue(viewModel.state.value.signingOut)
    }

    @Test
    fun rowsBecomeNavigationEffects() =
        runTest {
            val viewModel = viewModel(switchAvailable = true)
            val effects = mutableListOf<AccountEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(AccountEvent.AboutClicked)
            viewModel.onEvent(AccountEvent.DeveloperClicked)

            assertEquals(listOf(AccountEffect.OpenAbout, AccountEffect.OpenDeveloper), effects)
        }
}

private class FakeAuthRepository(
    initial: SessionState,
) : AuthRepository {
    override val session = MutableStateFlow(initial)

    var signOuts = 0

    override suspend fun startSignIn(kind: SignInKind) = SignInRequest("https://keycloak.example/auth", "booktracker-dev")

    override suspend fun finishSignIn(redirectUri: String) = AuthResult.SUCCESS

    override suspend fun signOut() {
        signOuts++

        session.value = SessionState.SignedOut
    }
}

private class FakeServerRepository(
    override val isSwitchAvailable: Boolean,
) : ServerRepository {
    override val current: StateFlow<Server> = MutableStateFlow(Server.DEV)

    override suspend fun switchTo(server: Server) = Unit
}
