package com.sauerwein.booktracker.app

import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.AppTab
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TabRequestsTest {
    @Test
    fun aRootIsKeptUntilTheTabTakesItAndThenOnlyOnce() =
        runTest {
            val requests = TabRequests()
            val opened = mutableListOf<AppTab>()
            backgroundScope.launch { requests.requests.collect { opened += it } }
            runCurrent()

            requests.open(AppTab.ADD_BOOK, AddBookKey("dune", 1))
            runCurrent()

            assertEquals(listOf(AppTab.ADD_BOOK), opened)
            assertNull(requests.takePendingRoot(AppTab.BOOKSHELF))
            assertEquals(AddBookKey("dune", 1), requests.takePendingRoot(AppTab.ADD_BOOK))
            assertNull(requests.takePendingRoot(AppTab.ADD_BOOK))
        }

    @Test
    fun theLatestRootForATabWins() =
        runTest {
            val requests = TabRequests()

            requests.open(AppTab.ADD_BOOK, AddBookKey("dune", 1))
            requests.open(AppTab.ADD_BOOK, AddBookKey("momo", 2))

            assertEquals(mapOf(AppTab.ADD_BOOK to AddBookKey("momo", 2)), requests.pendingRoots.first())
        }
}
