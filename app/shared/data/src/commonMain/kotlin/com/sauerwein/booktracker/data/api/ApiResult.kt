package com.sauerwein.booktracker.data.api

import kotlinx.serialization.Serializable

/** Outcome of one backend call, so each API can say what a status means for its caller. */
internal sealed interface ApiResult<out T> {
    data class Success<T>(
        val body: T,
    ) : ApiResult<T>

    /** [fieldErrors] come from the ProblemDetail body, where the backend sends one. */
    data class HttpError(
        val status: Int,
        val fieldErrors: Set<String> = emptySet(),
    ) : ApiResult<Nothing>

    /** No network, or the server could not be reached. */
    data object NoConnection : ApiResult<Nothing>

    /** A timeout or an answer the app can't read. */
    data object Failed : ApiResult<Nothing>
}

/** The parts of the backend's ProblemDetail the app uses. */
@Serializable
internal data class ProblemDto(
    val errors: List<FieldErrorDto> = emptyList(),
)

@Serializable
internal data class FieldErrorDto(
    val field: String,
)
