package com.sauerwein.booktracker.ui.feature.developer.developer

import com.sauerwein.booktracker.core.server.ServerRepository
import com.sauerwein.booktracker.core.server.models.Server
import com.sauerwein.booktracker.core.server.usecases.ObserveServerUseCase
import com.sauerwein.booktracker.core.server.usecases.SwitchServerUseCase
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DeveloperViewModelTest {
    private val servers = FakeServerRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = DeveloperViewModel(ObserveServerUseCase(servers), SwitchServerUseCase(servers))

    @Test
    fun theStateShowsTheCurrentServer() {
        assertEquals(Server.DEV, viewModel().state.value.current)
    }

    @Test
    fun pickingTheCurrentServerAsksNothing() {
        val viewModel = viewModel()

        viewModel.onEvent(DeveloperEvent.ServerClicked(Server.DEV))

        assertNull(viewModel.state.value.pending)
    }

    @Test
    fun pickingAnotherServerAsksFirst() {
        val viewModel = viewModel()

        viewModel.onEvent(DeveloperEvent.ServerClicked(Server.PROD))

        assertEquals(Server.PROD, viewModel.state.value.pending)
        assertEquals(emptyList(), servers.switches)
    }

    @Test
    fun dismissingTheDialogKeepsTheServer() {
        val viewModel = viewModel()

        viewModel.onEvent(DeveloperEvent.ServerClicked(Server.PROD))
        viewModel.onEvent(DeveloperEvent.SwitchDismissed)

        assertNull(viewModel.state.value.pending)
        assertEquals(emptyList(), servers.switches)
    }

    @Test
    fun backAndCancelWaitWhileTheSwitchRuns() =
        runTest {
            val viewModel = viewModel()
            val effects = mutableListOf<DeveloperEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
            servers.gate = CompletableDeferred()

            viewModel.onEvent(DeveloperEvent.ServerClicked(Server.PROD))
            viewModel.onEvent(DeveloperEvent.SwitchConfirmed)
            viewModel.onEvent(DeveloperEvent.BackClicked)
            viewModel.onEvent(DeveloperEvent.SwitchDismissed)

            assertTrue(viewModel.state.value.switching)
            assertEquals(Server.PROD, viewModel.state.value.pending)
            assertEquals(emptyList(), effects)
        }

    @Test
    fun confirmingSwitchesTheServerAndGoesBack() =
        runTest {
            val viewModel = viewModel()
            val effects = mutableListOf<DeveloperEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(DeveloperEvent.ServerClicked(Server.PROD))
            viewModel.onEvent(DeveloperEvent.SwitchConfirmed)

            assertEquals(listOf(Server.PROD), servers.switches)
            assertEquals(Server.PROD, viewModel.state.value.current)
            assertNull(viewModel.state.value.pending)

            assertEquals(listOf<DeveloperEffect>(DeveloperEffect.NavigateBack), effects)
        }
}

private class FakeServerRepository : ServerRepository {
    override val isSwitchAvailable = true

    private val server = MutableStateFlow(Server.DEV)

    override val current: StateFlow<Server> = server

    val switches = mutableListOf<Server>()

    /** While set, a switch waits until the test completes it. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun switchTo(server: Server) {
        switches += server
        gate?.await()

        this.server.value = server
    }
}
