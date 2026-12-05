package com.sauerwein.booktracker.data.auth

import com.sauerwein.booktracker.data.config.AppEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Singleton

@Serializable
internal data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Long,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("id_token") val idToken: String? = null,
)

@Serializable
private data class TokenError(
    val error: String,
)

internal sealed interface TokenResult {
    data class Success(
        val tokens: TokenResponse,
    ) : TokenResult

    /** Keycloak refused the code or the refresh token (`invalid_grant`): it will never work again. */
    data object Rejected : TokenResult

    /** Network error, server error or any other refusal: trying again later may work. */
    data object Unavailable : TokenResult
}

/** Never throws, except for cancellation: every failure is a [TokenResult]. */
@Singleton
internal class TokenClient(
    private val http: HttpClient,
) {
    suspend fun exchangeCode(
        environment: AppEnvironment,
        code: String,
        verifier: String,
        redirectUri: String,
    ): TokenResult =
        tokenRequest(environment) {
            append("grant_type", "authorization_code")
            append("code", code)
            append("code_verifier", verifier)
            append("redirect_uri", redirectUri)
        }

    suspend fun refresh(
        environment: AppEnvironment,
        refreshToken: String,
    ): TokenResult =
        tokenRequest(environment) {
            append("grant_type", "refresh_token")
            append("refresh_token", refreshToken)
        }

    /** Returns false if the server could not be reached. */
    suspend fun revoke(
        environment: AppEnvironment,
        refreshToken: String,
    ): Boolean =
        attempt(fallback = false) {
            http
                .submitForm(
                    url = KeycloakEndpoints(environment).revocation,
                    formParameters =
                        parameters {
                            append("client_id", environment.clientId)
                            append("token", refreshToken)
                            append("token_type_hint", "refresh_token")
                        },
                ).status
                .isSuccess()
        }

    private suspend fun tokenRequest(
        environment: AppEnvironment,
        form: io.ktor.http.ParametersBuilder.() -> Unit,
    ): TokenResult =
        attempt(fallback = TokenResult.Unavailable) {
            val response =
                http.submitForm(
                    url = KeycloakEndpoints(environment).token,
                    formParameters =
                        parameters {
                            append("client_id", environment.clientId)
                            form()
                        },
                )

            when {
                response.status.isSuccess() -> TokenResult.Success(response.body())
                response.status == HttpStatusCode.BadRequest && response.errorCode() == "invalid_grant" -> TokenResult.Rejected
                else -> TokenResult.Unavailable
            }
        }

    private suspend fun io.ktor.client.statement.HttpResponse.errorCode(): String? = runCatching { body<TokenError>().error }.getOrNull()

    private inline fun <T> attempt(
        fallback: T,
        block: () -> T,
    ): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            fallback
        }
}
