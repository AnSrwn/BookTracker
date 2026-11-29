package com.sauerwein.booktracker.ui.feature.account.about

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AboutViewModelTest {
    @Test
    fun theEventBecomesANavigationEffect() =
        runTest {
            val viewModel = AboutViewModel()
            val effects = mutableListOf<AboutEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(AboutEvent.BackClicked)

            assertEquals(listOf<AboutEffect>(AboutEffect.NavigateBack), effects)
        }
}
