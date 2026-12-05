package com.sauerwein.booktracker.data.auth

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BearerAuthTest {
    private class FakeTokens(
        var token: String?,
        val fresh: String?,
    ) : AccessTokens {
        val rejected = mutableListOf<String>()

        override suspend fun validAccessToken(): String? = token

        override suspend fun refreshAfterRejection(rejected: String): String? {
            this.rejected += rejected
            return fresh
        }
    }

    private val sentTokens = mutableListOf<String?>()

    private fun client(
        tokens: AccessTokens,
        status: (String?) -> HttpStatusCode,
    ) = HttpClient(
        MockEngine { request ->
            val header = request.headers[HttpHeaders.Authorization]
            sentTokens += header

            respond("", status(header))
        },
    ) { installBearerAuth(tokens, apiHost = { "api.example" }) }

    @Test
    fun sendsTheToken() =
        runTest {
            client(FakeTokens("t1", fresh = null)) { HttpStatusCode.OK }.get("https://api.example/books")

            assertEquals(listOf<String?>("Bearer t1"), sentTokens)
        }

    @Test
    fun retriesOnceWithAFreshTokenAfter401() =
        runTest {
            val tokens = FakeTokens("old", fresh = "new")
            val onlyNewTokenWorks = { header: String? ->
                if (header == "Bearer new") HttpStatusCode.OK else HttpStatusCode.Unauthorized
            }

            val response = client(tokens, onlyNewTokenWorks).get("https://api.example/books")

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(listOf<String?>("Bearer old", "Bearer new"), sentTokens)
            assertEquals(listOf("old"), tokens.rejected)
        }

    @Test
    fun withoutAFreshTokenThe401Stays() =
        runTest {
            val client = client(FakeTokens("old", fresh = null)) { HttpStatusCode.Unauthorized }

            val response = client.get("https://api.example/books")

            assertEquals(HttpStatusCode.Unauthorized, response.status)
            assertEquals(1, sentTokens.size)
        }

    @Test
    fun otherHostsNeverGetTheToken() =
        runTest {
            client(FakeTokens("t1", fresh = "t2")) { HttpStatusCode.Unauthorized }.get("https://covers.example/1.jpg")

            assertEquals(listOf<String?>(null), sentTokens)
        }

    @Test
    fun signedOutSendsNoHeaderAndDoesNotRetry() =
        runTest {
            client(FakeTokens(null, fresh = "new")) { HttpStatusCode.Unauthorized }.get("https://api.example/books")

            assertEquals(listOf<String?>(null), sentTokens)
        }
}
