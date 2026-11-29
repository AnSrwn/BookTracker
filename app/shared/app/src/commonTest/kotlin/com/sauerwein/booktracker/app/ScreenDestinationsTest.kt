package com.sauerwein.booktracker.app

import androidx.compose.runtime.Composable
import com.sauerwein.booktracker.ui.common.ScreenDestination
import com.sauerwein.booktracker.ui.navigation.AboutKey
import com.sauerwein.booktracker.ui.navigation.AppNavKey
import com.sauerwein.booktracker.ui.navigation.BookshelfKey
import com.sauerwein.booktracker.ui.navigation.Navigator
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ScreenDestinationsTest {
    private class FakeDestination<K : AppNavKey>(
        keyClass: KClass<K>,
    ) : ScreenDestination<K>(keyClass) {
        @Composable
        override fun Content(
            key: K,
            navigator: Navigator,
        ) = Unit
    }

    @Test
    fun destinationsForDifferentKeysAreAccepted() {
        val destinations = ScreenDestinations(listOf(FakeDestination(BookshelfKey::class), FakeDestination(AboutKey::class)))

        assertEquals(2, destinations.all.size)
    }

    @Test
    fun twoDestinationsForOneKeyFailWithTheKeyName() {
        val error =
            assertFailsWith<IllegalArgumentException> {
                ScreenDestinations(listOf(FakeDestination(AboutKey::class), FakeDestination(AboutKey::class)))
            }

        assertTrue("AboutKey" in error.message.orEmpty(), "message names the key: ${error.message}")
    }
}
