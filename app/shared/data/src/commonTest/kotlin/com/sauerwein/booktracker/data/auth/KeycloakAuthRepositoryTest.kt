package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.core.auth.models.Account
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.config.AppEnvironment
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeycloakAuthRepositoryTest {
    private val store = FakeSecureStore()
    private val clock = FixedClock()
    private val requests = mutableListOf<HttpRequestData>()
    private var tokenAnswer: () -> TokenAnswer = { TokenAnswer.Json(tokenJson()) }
    private val revoked = CompletableDeferred<String>()
    private val localData = FakeLocalUserData()

    /** While set, token requests wait until the test completes it. */
    private var tokenGate: CompletableDeferred<Unit>? = null

    private sealed interface TokenAnswer {
        data class Json(
            val body: String,
            val status: HttpStatusCode = HttpStatusCode.OK,
        ) : TokenAnswer

        data object Offline : TokenAnswer
    }

    private val http =
        HttpClient(
            MockEngine { request ->
                requests += request

                if (request.url.encodedPath.endsWith("/revoke")) {
                    revoked.complete(request.form["token"].orEmpty())
                    return@MockEngine respondError(HttpStatusCode.ServiceUnavailable)
                }

                tokenGate?.await()

                when (val answer = tokenAnswer()) {
                    is TokenAnswer.Json -> respondJson(answer.body, answer.status)
                    TokenAnswer.Offline -> throw IOException("offline")
                }
            },
        ) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } }

    private val tokenRequests get() = requests.filter { it.url.encodedPath.endsWith("/token") }

    private fun TestScope.repository(): KeycloakAuthRepository =
        KeycloakAuthRepository(
            tokenClient = TokenClient(http),
            environment = CurrentEnvironment(AppFlavor.DEV, FakeSettingsStore()),
            scope = ApplicationScope(backgroundScope),
            clock = clock,
            localData = localData,
            flavor = AppFlavor.DEV,
            store = store,
        ).also { runCurrent() }

    private fun storeSession(
        accessTokenExpiresAt: Long = clock.epochSeconds + 1800,
        environment: AppEnvironment = AppEnvironment.DEV,
    ) {
        val session =
            StoredSession(environment, "refresh-1", "access-1", accessTokenExpiresAt, name = "Jamie Reader", email = "jamie@example.com")
        store.values["session"] = Json.encodeToString(session)
    }

    /** The redirect Keycloak sends after a successful login, with the state of [request]. */
    private fun redirectFor(
        request: SignInRequest,
        state: (Url) -> String? = { it.parameters["state"] },
    ): String = "booktracker-dev://auth/callback?code=abc&state=${state(Url(request.url))}&iss=${AppEnvironment.DEV.issuerUrl}"

    private suspend fun KeycloakAuthRepository.signInWithCode(): AuthResult = finishSignIn(redirectFor(startSignIn(SignInKind.SIGN_IN)))

    @Test
    fun withNothingStoredTheUserIsSignedOut() =
        runTest {
            assertEquals(SessionState.SignedOut, repository().session.value)
        }

    @Test
    fun aStoredSessionSignsInWithoutNetwork() =
        runTest {
            storeSession()

            assertEquals(SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com")), repository().session.value)
            assertTrue(requests.isEmpty())
        }

    @Test
    fun aSessionOfTheOtherServerIsDropped() =
        runTest {
            storeSession(environment = AppEnvironment.PROD)

            assertEquals(SessionState.SignedOut, repository().session.value)
            assertTrue(store.values.isEmpty())
        }

    @Test
    fun signInExchangesTheCodeWithTheMatchingVerifierAndStoresTheSession() =
        runTest {
            val repository = repository()
            val request = repository.startSignIn(SignInKind.SIGN_IN)

            assertEquals(AuthResult.SUCCESS, repository.finishSignIn(redirectFor(request)))

            assertEquals(SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com")), repository.session.value)
            assertTrue("session" in store.values)

            assertEquals("booktracker-dev", request.redirectScheme)
            val opened = Url(request.url)
            val verifier = tokenRequests.single().form["code_verifier"]!!
            assertEquals(opened.parameters["code_challenge"], Pkce(verifier).challenge)
            assertEquals("login", opened.parameters["prompt"])
        }

    @Test
    fun createAccountOpensTheRegistration() =
        runTest {
            val request = repository().startSignIn(SignInKind.CREATE_ACCOUNT)

            assertEquals("create", Url(request.url).parameters["prompt"])
        }

    @Test
    fun aRedirectWithAnotherStateSendsNoTokenRequest() =
        runTest {
            val repository = repository()
            val request = repository.startSignIn(SignInKind.SIGN_IN)

            assertEquals(AuthResult.FAILED, repository.finishSignIn(redirectFor(request) { "forged" }))
            assertTrue(tokenRequests.isEmpty())
            assertEquals(SessionState.SignedOut, repository.session.value)
        }

    @Test
    fun aRedirectWithoutAStartedLoginFails() =
        runTest {
            val redirect = "booktracker-dev://auth/callback?code=abc&state=abc&iss=${AppEnvironment.DEV.issuerUrl}"

            assertEquals(AuthResult.FAILED, repository().finishSignIn(redirect))
            assertTrue(tokenRequests.isEmpty())
        }

    @Test
    fun aRedirectWorksOnlyOnce() =
        runTest {
            val repository = repository()
            val redirect = redirectFor(repository.startSignIn(SignInKind.SIGN_IN))
            assertEquals(AuthResult.SUCCESS, repository.finishSignIn(redirect))

            assertEquals(AuthResult.FAILED, repository.finishSignIn(redirect))
            assertEquals(1, tokenRequests.size)
        }

    @Test
    fun aNewerLoginMakesTheOlderRedirectFail() =
        runTest {
            val repository = repository()
            val older = repository.startSignIn(SignInKind.SIGN_IN)
            repository.startSignIn(SignInKind.SIGN_IN)

            assertEquals(AuthResult.FAILED, repository.finishSignIn(redirectFor(older)))
            assertTrue(tokenRequests.isEmpty())
        }

    @Test
    fun aRefusedCodeFails() =
        runTest {
            val repository = repository()
            tokenAnswer = { TokenAnswer.Json("""{"error":"invalid_grant"}""", HttpStatusCode.BadRequest) }

            assertEquals(AuthResult.FAILED, repository.signInWithCode())
            assertEquals(SessionState.SignedOut, repository.session.value)
        }

    @Test
    fun aValidTokenIsReturnedWithoutRefresh() =
        runTest {
            storeSession()

            assertEquals("access-1", repository().validAccessToken())
            assertTrue(requests.isEmpty())
        }

    @Test
    fun concurrentCallersShareOneRefresh() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds + 30)
            tokenAnswer = { TokenAnswer.Json(tokenJson(accessToken = "access-2", refreshToken = "refresh-2")) }
            val repository = repository()

            val tokens = List(3) { async { repository.validAccessToken() } }.awaitAll()

            assertEquals(listOf("access-2", "access-2", "access-2"), tokens)
            assertEquals(1, tokenRequests.size)
            assertTrue(store.values.getValue("session").contains("refresh-2"))
        }

    @Test
    fun aRejectedRefreshSignsOut() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds)
            tokenAnswer = { TokenAnswer.Json("""{"error":"invalid_grant"}""", HttpStatusCode.BadRequest) }
            val repository = repository()

            assertNull(repository.validAccessToken())
            assertEquals(SessionState.SignedOut, repository.session.value)
            assertTrue(store.values.isEmpty())
        }

    @Test
    fun anUnreachableServerKeepsTheSession() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds)
            tokenAnswer = { TokenAnswer.Offline }
            val repository = repository()

            assertNull(repository.validAccessToken())
            assertEquals(SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com")), repository.session.value)
            assertTrue("session" in store.values)
        }

    @Test
    fun aRejectedTokenThatWasAlreadyReplacedNeedsNoRefresh() =
        runTest {
            storeSession()

            assertEquals("access-1", repository().refreshAfterRejection("access-0"))
            assertTrue(requests.isEmpty())
        }

    @Test
    fun a401RefreshesTheCurrentToken() =
        runTest {
            storeSession()
            tokenAnswer = { TokenAnswer.Json(tokenJson(accessToken = "access-2")) }

            assertEquals("access-2", repository().refreshAfterRejection("access-1"))
        }

    @Test
    fun signOutEndsTheSessionAtOnceAndRevokesTheToken() =
        runTest {
            storeSession()
            val repository = repository()

            repository.signOut()

            assertEquals(SessionState.SignedOut, repository.session.value)
            assertTrue(store.values.isEmpty())

            // The revocation answers 503 in this test: the user is signed out anyway
            assertEquals("refresh-1", revoked.await())
        }

    @Test
    fun anIdTokenOfAnotherServerFailsTheSignIn() =
        runTest {
            val repository = repository()
            tokenAnswer = { TokenAnswer.Json(tokenJson(idToken = idToken(issuer = AppEnvironment.PROD.issuerUrl))) }

            assertEquals(AuthResult.FAILED, repository.signInWithCode())

            assertEquals(SessionState.SignedOut, repository.session.value)
        }

    @Test
    fun aSessionThatCannotBeStoredFailsTheSignInAndIsRevoked() =
        runTest {
            val repository = repository()
            store.failWrites = true

            assertEquals(AuthResult.FAILED, repository.signInWithCode())

            assertEquals(SessionState.SignedOut, repository.session.value)
            assertEquals("refresh-1", revoked.await())
        }

    @Test
    fun aFailedWriteDuringARefreshKeepsTheSession() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds + 30)
            tokenAnswer = { TokenAnswer.Json(tokenJson(accessToken = "access-2", refreshToken = "refresh-2")) }
            val repository = repository()
            store.failWrites = true

            assertEquals("access-2", repository.validAccessToken())

            assertEquals(SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com")), repository.session.value)
            assertTrue(store.values.getValue("session").contains("refresh-1"))
        }

    @Test
    fun aTemporaryReadErrorKeepsTheStoredSessionForTheNextStart() =
        runTest {
            storeSession()
            store.failReads = true

            assertEquals(SessionState.SignedOut, repository().session.value)

            assertTrue("session" in store.values)
        }

    @Test
    fun anUnreachableServerKeepsATokenThatStillWorks() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds + 30)
            tokenAnswer = { TokenAnswer.Offline }

            assertEquals("access-1", repository().validAccessToken())
        }

    @Test
    fun aRefreshWithoutANewRefreshTokenKeepsTheOldOne() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds)
            tokenAnswer = { TokenAnswer.Json(tokenJson(accessToken = "access-2", refreshToken = null)) }

            assertEquals("access-2", repository().validAccessToken())

            assertTrue(store.values.getValue("session").contains("refresh-1"))
        }

    @Test
    fun signOutDoesNotWaitForARunningRefresh() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds)
            tokenGate = CompletableDeferred()
            val repository = repository()
            val token = async { repository.validAccessToken() }
            runCurrent()

            repository.signOut()

            assertEquals(SessionState.SignedOut, repository.session.value)

            tokenGate?.complete(Unit)

            assertNull(token.await())
            assertEquals(SessionState.SignedOut, repository.session.value)
            assertTrue(store.values.isEmpty())
        }

    @Test
    fun signOutWhileSignedOutSendsNothing() =
        runTest {
            val repository = repository()

            repository.signOut()
            runCurrent()

            assertTrue(requests.isEmpty())
        }

    @Test
    fun signOutClearsTheLocalDataBeforeItShows() =
        runTest {
            storeSession()
            val repository = repository()
            val sessionsDuringClear = mutableListOf<SessionState>()
            localData.onClear = { sessionsDuringClear += repository.session.value }

            repository.signOut()

            assertEquals(listOf<SessionState>(SessionState.SignedIn(Account("Jamie Reader", "jamie@example.com"))), sessionsDuringClear)
            assertEquals(SessionState.SignedOut, repository.session.value)
        }

    @Test
    fun aSessionEndedByKeycloakClearsTheLocalData() =
        runTest {
            storeSession(accessTokenExpiresAt = clock.epochSeconds)
            tokenAnswer = { TokenAnswer.Json("""{"error":"invalid_grant"}""", HttpStatusCode.BadRequest) }

            repository().validAccessToken()

            assertEquals(1, localData.clears)
        }

    @Test
    fun aStoredSessionKeepsTheLocalData() =
        runTest {
            storeSession()

            repository()

            assertEquals(0, localData.clears)
        }

    @Test
    fun signInClearsWhatAnEarlierUserLeft() =
        runTest {
            storeSession()
            store.failReads = true
            val repository = repository()
            assertEquals(0, localData.clears)
            val sessionsDuringClear = mutableListOf<SessionState>()
            localData.onClear = { sessionsDuringClear += repository.session.value }

            assertEquals(AuthResult.SUCCESS, repository.signInWithCode())

            assertEquals(listOf<SessionState>(SessionState.SignedOut), sessionsDuringClear)
        }

    @Test
    fun aFailedClearStillSignsOut() =
        runTest {
            storeSession()
            val repository = repository()
            localData.onClear = { error("Disk error") }

            repository.signOut()

            assertEquals(SessionState.SignedOut, repository.session.value)
            assertTrue(store.values.isEmpty())
        }

    @Test
    fun aFailedClearFailsTheSignInInsteadOfShowingOldData() =
        runTest {
            val repository = repository()
            localData.onClear = { error("Disk error") }

            assertEquals(AuthResult.FAILED, repository.signInWithCode())
            assertEquals(SessionState.SignedOut, repository.session.value)
        }
}
