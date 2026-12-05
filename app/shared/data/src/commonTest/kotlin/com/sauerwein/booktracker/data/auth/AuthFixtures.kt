package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment
import com.sauerwein.booktracker.data.platform.AuthBrowser
import com.sauerwein.booktracker.data.platform.BrowserResult
import com.sauerwein.booktracker.data.platform.SecureStore
import com.sauerwein.booktracker.data.platform.SettingsStore
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.headersOf
import kotlin.time.Clock
import kotlin.time.Instant

internal class FakeSecureStore : SecureStore {
    val values = mutableMapOf<String, String>()

    var failReads = false

    var failWrites = false

    override fun read(key: String): String? {
        check(!failReads) { "Keystore busy" }

        return values[key]
    }

    override fun write(
        key: String,
        value: String,
    ) {
        check(!failWrites) { "Keystore busy" }

        values[key] = value
    }

    override fun delete(key: String) {
        values.remove(key)
    }
}

internal class FakeSettingsStore : SettingsStore {
    val values = mutableMapOf<String, String>()

    override fun read(key: String): String? = values[key]

    override fun write(
        key: String,
        value: String,
    ) {
        values[key] = value
    }
}

/** Answers each [open] with what [respond] returns for the authorization URL. */
internal class FakeAuthBrowser(
    var respond: (url: String) -> BrowserResult = { BrowserResult.Cancelled },
) : AuthBrowser {
    val openedUrls = mutableListOf<String>()

    override suspend fun open(
        url: String,
        redirectScheme: String,
    ): BrowserResult {
        openedUrls += url

        return respond(url)
    }
}

internal class FixedClock(
    var epochSeconds: Long = 1_000_000,
) : Clock {
    override fun now(): Instant = Instant.fromEpochSeconds(epochSeconds)
}

internal fun idToken(
    email: String = "jamie@example.com",
    name: String? = "Jamie Reader",
    issuer: String = AppEnvironment.DEV.issuerUrl,
    audience: String = "booktracker-app",
    expiresAt: Long? = 2_000_000,
): String {
    val nameClaim = name?.let { ""","name":"$it"""" }.orEmpty()
    val expClaim = expiresAt?.let { ""","exp":$it""" }.orEmpty()
    val payload = """{"iss":"$issuer","aud":"$audience","email":"$email"$nameClaim$expClaim}"""
    val header = """{"alg":"RS256"}"""

    return listOf(header, payload).joinToString(".") { Base64Url.encode(it.encodeToByteArray()) } + ".signature"
}

internal fun tokenJson(
    accessToken: String = "access-1",
    expiresIn: Long = 1800,
    refreshToken: String? = "refresh-1",
    idToken: String? = idToken(),
): String {
    val refresh = refreshToken?.let { ""","refresh_token":"$it"""" }.orEmpty()
    val id = idToken?.let { ""","id_token":"$it"""" }.orEmpty()

    return """{"access_token":"$accessToken","expires_in":$expiresIn$refresh$id,"token_type":"Bearer"}"""
}

internal fun MockRequestHandleScope.respondJson(
    json: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(json, status, headersOf(HttpHeaders.ContentType, "application/json"))

internal val HttpRequestData.form: Parameters get() = (body as FormDataContent).formData
