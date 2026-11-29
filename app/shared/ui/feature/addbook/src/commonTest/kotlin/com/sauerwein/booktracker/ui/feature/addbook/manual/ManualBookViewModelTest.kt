package com.sauerwein.booktracker.ui.feature.addbook.manual

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ManualBookViewModelTest {
    @Test
    fun theEventBecomesANavigationEffect() =
        runTest {
            val viewModel = ManualBookViewModel()
            val effects = mutableListOf<ManualBookEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(ManualBookEvent.BackClicked)

            assertEquals(listOf<ManualBookEffect>(ManualBookEffect.NavigateBack), effects)
        }
}
