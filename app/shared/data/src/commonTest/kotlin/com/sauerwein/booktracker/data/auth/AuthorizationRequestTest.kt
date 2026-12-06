package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment
import io.ktor.http.Url
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthorizationRequestTest {
    private val pkce = Pkce("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk")

    private fun request(
        prompt: Prompt,
        language: String = "de",
    ) = Url(
        AuthorizationRequest.url(
            endpoints = KeycloakEndpoints(AppEnvironment.DEV),
            clientId = "booktracker-app",
            redirectUri = "booktracker-dev://auth/callback",
            pkce = pkce,
            state = "state-1",
            prompt = prompt,
            language = language,
        ),
    )

    @Test
    fun signInAsksForTheCodeWithPkceAndAnOfflineToken() {
        val url = request(Prompt.LOGIN)
        assertEquals(
            "https://auth.booktracker.sauerwein.me/realms/booktracker-dev/protocol/openid-connect/auth",
            url.toString().substringBefore('?'),
        )
        val params = url.parameters
        assertEquals("code", params["response_type"])
        assertEquals("booktracker-app", params["client_id"])
        assertEquals("booktracker-dev://auth/callback", params["redirect_uri"])
        assertEquals("openid profile email offline_access", params["scope"])
        assertEquals("state-1", params["state"])
        assertEquals(pkce.challenge, params["code_challenge"])
        assertEquals("S256", params["code_challenge_method"])
        assertEquals("login", params["prompt"])
        assertEquals("de", params["ui_locales"])
    }

    @Test
    fun createAccountOpensTheRegistration() {
        assertEquals("create", request(Prompt.CREATE).parameters["prompt"])
    }

    @Test
    fun everyLanguageButGermanGetsEnglishPages() {
        assertEquals("en", request(Prompt.LOGIN, language = "fr").parameters["ui_locales"])
        assertEquals("de", AuthorizationRequest.loginLanguage("DE"))
    }
}
