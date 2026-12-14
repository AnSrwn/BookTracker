package com.sauerwein.booktracker.data.cover

import coil3.annotation.ExperimentalCoilApi
import coil3.network.CacheStrategy.WriteResult
import coil3.network.NetworkResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

@OptIn(ExperimentalCoilApi::class)
class CoverCacheStrategyTest {
    private val received = Instant.parse("2026-12-01T10:00:00Z")

    private fun response(code: Int) = NetworkResponse(code = code, responseMillis = received.toEpochMilliseconds())

    @Test
    fun aMissingCoverIsAskedForAgainAfterADay() {
        assertFalse(response(404).isOldFailure(received + 23.hours))
        assertTrue(response(404).isOldFailure(received + 1.days))
    }

    @Test
    fun aStoredCoverNeverGetsOld() {
        assertFalse(response(200).isOldFailure(received + 1000.days))
    }

    @Test
    fun anAnswerThatIsNotStoredKeepsTheOldOne() {
        assertEquals(WriteResult(response(404)), WriteResult.DISABLED.orKeep(response(404)))
        assertEquals(WriteResult.DISABLED, WriteResult.DISABLED.orKeep(null))
    }

    @Test
    fun aNewAnswerReplacesTheOldOne() {
        assertEquals(WriteResult(response(200)), WriteResult(response(200)).orKeep(response(404)))
    }
}
