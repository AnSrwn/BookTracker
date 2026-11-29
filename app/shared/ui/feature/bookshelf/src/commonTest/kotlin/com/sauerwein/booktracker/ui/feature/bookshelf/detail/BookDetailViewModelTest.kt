package com.sauerwein.booktracker.ui.feature.bookshelf.detail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailViewModelTest {
    @Test
    fun theEventBecomesANavigationEffect() =
        runTest {
            val viewModel = BookDetailViewModel()
            val effects = mutableListOf<BookDetailEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(BookDetailEvent.BackClicked)

            assertEquals(listOf<BookDetailEffect>(BookDetailEffect.NavigateBack), effects)
        }
}
