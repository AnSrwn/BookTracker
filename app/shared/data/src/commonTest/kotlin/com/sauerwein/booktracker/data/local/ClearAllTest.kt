package com.sauerwein.booktracker.data.local

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ClearAllTest {
    private val cleared = mutableListOf<String>()

    @Test
    fun aFailingStoreDoesNotKeepTheOthersFromClearing() =
        runTest {
            assertFailsWith<IllegalStateException> {
                clearAll({ error("Disk full") }, { cleared += "covers" })
            }

            assertEquals(listOf("covers"), cleared)
        }

    @Test
    fun theCallerGetsTheFirstFailure() =
        runTest {
            val failure = assertFailsWith<IllegalStateException> { clearAll({ error("first") }, { error("second") }) }

            assertEquals("first", failure.message)
        }

    @Test
    fun withoutAFailureAllStoresAreCleared() =
        runTest {
            clearAll({ cleared += "books" }, { cleared += "covers" })

            assertEquals(listOf("books", "covers"), cleared)
        }
}
