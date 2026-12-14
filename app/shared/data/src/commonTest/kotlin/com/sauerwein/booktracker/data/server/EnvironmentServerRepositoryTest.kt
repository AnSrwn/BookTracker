package com.sauerwein.booktracker.data.server

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.core.server.models.Server
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.auth.FakeSettingsStore
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EnvironmentServerRepositoryTest {
    private val settings = FakeSettingsStore()
    private val events = mutableListOf<String>()

    private val auth =
        object : AuthRepository {
            override val session: StateFlow<SessionState> = MutableStateFlow(SessionState.SignedOut)

            override suspend fun startSignIn(kind: SignInKind) = SignInRequest("https://keycloak.example/auth", "booktracker-dev")

            override suspend fun finishSignIn(redirectUri: String) = AuthResult.SUCCESS

            override suspend fun signOut() {
                events += "signed out while on ${environment.value.server}"
            }
        }

    private lateinit var environment: CurrentEnvironment

    private fun TestScope.repository(flavor: AppFlavor = AppFlavor.DEV): EnvironmentServerRepository {
        environment = CurrentEnvironment(flavor, settings)

        return EnvironmentServerRepository(environment, auth, ApplicationScope(backgroundScope))
    }

    @Test
    fun switchingSignsOutFirstAndIsRemembered() =
        runTest {
            val repository = repository()

            repository.switchTo(Server.PROD)
            runCurrent()

            assertEquals(listOf("signed out while on DEV"), events)
            assertEquals(Server.PROD, repository.current.value)
            assertEquals(Server.PROD, repository().current.value)
        }

    @Test
    fun switchingToTheCurrentServerDoesNothing() =
        runTest {
            repository().switchTo(Server.DEV)

            assertTrue(events.isEmpty())
        }

    @Test
    fun theProdAppCannotSwitch() =
        runTest {
            val repository = repository(AppFlavor.PROD)

            assertFalse(repository.isSwitchAvailable)
            assertEquals(Server.PROD, repository.current.value)
            assertFailsWith<IllegalStateException> { repository.switchTo(Server.DEV) }
            assertTrue(events.isEmpty())
        }

    @Test
    fun theProdAppIgnoresAStoredServer() =
        runTest {
            settings.values["environment"] = "DEV"

            assertEquals(Server.PROD, repository(AppFlavor.PROD).current.value)
        }
}
