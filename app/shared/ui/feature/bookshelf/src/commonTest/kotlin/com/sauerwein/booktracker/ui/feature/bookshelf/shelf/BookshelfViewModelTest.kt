package com.sauerwein.booktracker.ui.feature.bookshelf.shelf

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class BookshelfViewModelTest {
    @Test
    fun theEventBecomesANavigationEffect() =
        runTest {
            val viewModel = BookshelfViewModel()
            val effects = mutableListOf<BookshelfEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(BookshelfEvent.OpenSampleBookClicked)

            assertEquals(listOf<BookshelfEffect>(BookshelfEffect.OpenBook(bookId = "sample")), effects)
        }
}
