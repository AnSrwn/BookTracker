package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.core.auth.AuthRepository
import com.sauerwein.booktracker.core.auth.models.AuthResult
import com.sauerwein.booktracker.core.auth.models.SessionState
import com.sauerwein.booktracker.core.auth.models.SignInKind
import com.sauerwein.booktracker.core.auth.models.SignInRequest
import com.sauerwein.booktracker.data.ApplicationScope
import com.sauerwein.booktracker.data.config.AppEnvironment
import com.sauerwein.booktracker.data.config.AppFlavor
import com.sauerwein.booktracker.data.config.CurrentEnvironment
import com.sauerwein.booktracker.data.local.LocalUserData
import com.sauerwein.booktracker.data.platform.SecureStore
import com.sauerwein.booktracker.data.platform.deviceLanguage
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton
import kotlin.time.Clock

/** Why our own code and how long a session lasts: ADR-005 and ADR-009. */
@Singleton
internal class KeycloakAuthRepository(
    private val tokenClient: TokenClient,
    private val environment: CurrentEnvironment,
    private val scope: ApplicationScope,
    private val clock: Clock,
    private val localData: LocalUserData,
    @Provided private val flavor: AppFlavor,
    @Provided private val store: SecureStore,
) : AuthRepository,
    AccessTokens {
    // Guards the fields below. Held only for short changes, never during a network call, so sign
    // out never waits for a refresh.
    private val mutex = Mutex()

    private var loaded = false

    private var stored: StoredSession? = null

    private var refreshing: InFlightRefresh? = null

    private var pendingSignIn: PendingSignIn? = null

    private val state = MutableStateFlow<SessionState>(SessionState.Loading)

    override val session: StateFlow<SessionState> = state.asStateFlow()

    init {
        scope.launch { mutex.withLock { ensureLoaded() } }
    }

    override suspend fun startSignIn(kind: SignInKind): SignInRequest {
        val env = environment.value
        val pkce = Pkce.create()
        val state = randomState()

        val url =
            AuthorizationRequest.url(
                endpoints = KeycloakEndpoints(env),
                clientId = env.clientId,
                redirectUri = flavor.authRedirectUri,
                pkce = pkce,
                state = state,
                prompt = kind.prompt,
                language = deviceLanguage(),
            )

        mutex.withLock { pendingSignIn = PendingSignIn(env, pkce.verifier, state) }

        return SignInRequest(url, flavor.redirectScheme)
    }

    override suspend fun finishSignIn(redirectUri: String): AuthResult {
        // Taken once, so a redirect cannot be used twice
        val pending = mutex.withLock { pendingSignIn.also { pendingSignIn = null } } ?: return AuthResult.FAILED
        val env = pending.environment

        val code =
            when (val callback = CallbackParser.parse(redirectUri, flavor.authRedirectUri, pending.state, env.issuerUrl)) {
                is Callback.Code -> callback.code
                Callback.Invalid -> return AuthResult.FAILED
            }

        val tokens =
            when (val result = tokenClient.exchangeCode(env, code, pending.verifier, flavor.authRedirectUri)) {
                is TokenResult.Success -> result.tokens
                else -> return AuthResult.FAILED
            }

        val refreshToken = tokens.refreshToken ?: return AuthResult.FAILED
        val claims =
            tokens.idToken?.let { IdTokenClaims.parse(it, env.issuerUrl, env.clientId, now()) }
                ?: return AuthResult.FAILED

        val session =
            StoredSession(
                environment = env,
                refreshToken = refreshToken,
                accessToken = tokens.accessToken,
                accessTokenExpiresAt = now() + tokens.expiresIn,
                name = claims.name,
                email = claims.email,
            )

        val saved =
            mutex.withLock {
                ensureLoaded()

                // Data of an earlier user can still be there if their session could not be read at start
                (clearLocalData() && write(session)).also { saved -> if (saved) use(session) }
            }

        if (!saved) {
            // A session only in memory would be gone at the next start, so end it at Keycloak too
            scope.launch { tokenClient.revoke(env, refreshToken) }
            return AuthResult.FAILED
        }

        return AuthResult.SUCCESS
    }

    override suspend fun signOut() {
        val ended =
            mutex.withLock {
                ensureLoaded()
                stored.also { endSession() }
            } ?: return

        // After the local sign-out, so it is instant; offline, the server session expires by itself
        scope.launch { tokenClient.revoke(ended.environment, ended.refreshToken) }
    }

    override suspend fun validAccessToken(): String? {
        val current: StoredSession
        val pending =
            mutex.withLock {
                ensureLoaded()
                current = stored ?: return null
                if (current.accessTokenExpiresAt - now() > MIN_VALIDITY_SECONDS) return current.accessToken

                startRefresh(current)
            }

        return when (val result = pending.await()) {
            is RefreshResult.Refreshed -> result.accessToken

            RefreshResult.SessionEnded -> null

            // Keycloak is unreachable, but the old token may still work for a few seconds
            RefreshResult.Failed -> current.accessToken.takeIf { current.accessTokenExpiresAt > now() }
        }
    }

    override suspend fun refreshAfterRejection(rejected: String): String? {
        val pending =
            mutex.withLock {
                ensureLoaded()
                val current = stored ?: return null
                if (current.accessToken != rejected) return current.accessToken

                startRefresh(current)
            }

        return (pending.await() as? RefreshResult.Refreshed)?.accessToken
    }

    /** Call with the mutex held. Callers for the same session share one request. */
    private fun startRefresh(current: StoredSession): Deferred<RefreshResult> {
        refreshing?.takeIf { it.session === current }?.let { return it.result }

        val result = scope.async { refresh(current) }
        refreshing = InFlightRefresh(current, result)

        return result
    }

    private suspend fun refresh(current: StoredSession): RefreshResult {
        val response = tokenClient.refresh(current.environment, current.refreshToken)

        return mutex.withLock {
            if (refreshing?.session === current) refreshing = null

            // Signed out, or signed in again, while the request ran: the answer belongs to a session that is gone
            if (stored !== current) return@withLock RefreshResult.SessionEnded

            when (response) {
                is TokenResult.Success -> {
                    val tokens = response.tokens
                    val env = current.environment
                    val claims = tokens.idToken?.let { IdTokenClaims.parse(it, env.issuerUrl, env.clientId, now()) }

                    val refreshed =
                        current.copy(
                            refreshToken = tokens.refreshToken ?: current.refreshToken,
                            accessToken = tokens.accessToken,
                            accessTokenExpiresAt = now() + tokens.expiresIn,
                            name = claims?.name ?: current.name,
                            email = claims?.email ?: current.email,
                        )

                    // If the write fails, the stored refresh token usually still works at the next start. It
                    // is lost only if Android had to replace a broken key, and then the next start is signed out
                    write(refreshed)
                    use(refreshed)

                    RefreshResult.Refreshed(tokens.accessToken)
                }

                // Expired after 30 days unused, or revoked. Only this signs the user out; offline must not (ADR-009)
                TokenResult.Rejected -> {
                    endSession()
                    RefreshResult.SessionEnded
                }

                TokenResult.Unavailable -> {
                    RefreshResult.Failed
                }
            }
        }
    }

    /** Call with the mutex held. */
    private suspend fun ensureLoaded() {
        if (loaded) return
        loaded = true

        val text =
            try {
                store.read(KEY)
            } catch (_: Exception) {
                // Likely a temporary Keystore or Keychain error: signed out for now, but the stored
                // session stays, so the next start can read it (ADR-009: only Keycloak ends a session)
                state.value = SessionState.SignedOut
                return
            }

        val restored = text?.let { runCatching { json.decodeFromString<StoredSession>(it) }.getOrNull() }

        if (restored == null || restored.environment != environment.value) {
            endSession()
        } else {
            use(restored)
        }
    }

    private fun write(session: StoredSession): Boolean = runCatching { store.write(KEY, json.encodeToString(session)) }.isSuccess

    /** Call with the mutex held. */
    private fun use(session: StoredSession) {
        stored = session
        state.value = SessionState.SignedIn(session.account)
    }

    /** Call with the mutex held. */
    private suspend fun endSession() {
        store.delete(KEY)
        stored = null
        refreshing = null

        // Before anyone sees "signed out". If it fails, the next sign-in clears again
        clearLocalData()
        state.value = SessionState.SignedOut
    }

    // Not cancellable: a sign-out that started must not leave half of the data behind
    private suspend fun clearLocalData(): Boolean = withContext(NonCancellable) { runCatching { localData.clear() }.isSuccess }

    private fun now(): Long = clock.now().epochSeconds

    private val SignInKind.prompt: Prompt
        get() =
            when (this) {
                SignInKind.SIGN_IN -> Prompt.LOGIN
                SignInKind.CREATE_ACCOUNT -> Prompt.CREATE
            }

    private class PendingSignIn(
        val environment: AppEnvironment,
        val verifier: String,
        val state: String,
    )

    private class InFlightRefresh(
        val session: StoredSession,
        val result: Deferred<RefreshResult>,
    )

    private sealed interface RefreshResult {
        data class Refreshed(
            val accessToken: String,
        ) : RefreshResult

        data object SessionEnded : RefreshResult

        data object Failed : RefreshResult
    }

    private companion object {
        const val KEY = "session"

        const val MIN_VALIDITY_SECONDS = 60

        val json = Json { ignoreUnknownKeys = true }
    }
}
