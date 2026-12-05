package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TokenClientTest {
    private val requests = mutableListOf<HttpRequestData>()

    private fun client(answer: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        TokenClient(
            HttpClient(
                MockEngine { request ->
                    requests += request

                    answer(request)
                },
            ) { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } },
        )

    @Test
    fun exchangesTheCodeWithTheVerifier() =
        runTest {
            val client = client { respondJson(tokenJson()) }

            val result = client.exchangeCode(AppEnvironment.DEV, "abc", "verifier", "booktracker-dev://auth/callback")

            assertEquals("access-1", assertIs<TokenResult.Success>(result).tokens.accessToken)

            val request = requests.single()
            assertEquals(KeycloakEndpoints(AppEnvironment.DEV).token, request.url.toString())
            assertEquals("authorization_code", request.form["grant_type"])
            assertEquals("abc", request.form["code"])
            assertEquals("verifier", request.form["code_verifier"])
            assertEquals("booktracker-dev://auth/callback", request.form["redirect_uri"])
            assertEquals("booktracker-app", request.form["client_id"])
        }

    @Test
    fun refreshesWithTheRefreshToken() =
        runTest {
            val client = client { respondJson(tokenJson(accessToken = "access-2")) }

            val result = client.refresh(AppEnvironment.DEV, "refresh-1")

            assertEquals("access-2", assertIs<TokenResult.Success>(result).tokens.accessToken)
            assertEquals("refresh_token", requests.single().form["grant_type"])
            assertEquals("refresh-1", requests.single().form["refresh_token"])
        }

    @Test
    fun invalidGrantMeansRejected() =
        runTest {
            val body = """{"error":"invalid_grant","error_description":"Token is not active"}"""
            val client = client { respondJson(body, HttpStatusCode.BadRequest) }

            val result = client.refresh(AppEnvironment.DEV, "refresh-1")

            assertEquals(TokenResult.Rejected, result)
        }

    @Test
    fun otherErrorsMeanUnavailable() =
        runTest {
            val serverError = client { respondError(HttpStatusCode.ServiceUnavailable) }
            val otherRefusal = client { respondJson("""{"error":"invalid_scope"}""", HttpStatusCode.BadRequest) }
            val offline = client { throw IOException("offline") }

            assertEquals(TokenResult.Unavailable, serverError.refresh(AppEnvironment.DEV, "r"))
            assertEquals(TokenResult.Unavailable, otherRefusal.refresh(AppEnvironment.DEV, "r"))
            assertEquals(TokenResult.Unavailable, offline.refresh(AppEnvironment.DEV, "r"))
        }

    @Test
    fun revokesTheRefreshToken() =
        runTest {
            assertTrue(client { respondJson("") }.revoke(AppEnvironment.DEV, "refresh-1"))

            val request = requests.single()
            assertEquals(KeycloakEndpoints(AppEnvironment.DEV).revocation, request.url.toString())
            assertEquals("refresh-1", request.form["token"])
            assertEquals("refresh_token", request.form["token_type_hint"])
        }

    @Test
    fun aFailedRevocationReturnsFalse() =
        runTest {
            assertFalse(client { throw IOException("offline") }.revoke(AppEnvironment.DEV, "refresh-1"))
        }
}
