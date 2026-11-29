package com.sauerwein.booktracker.ui.feature.account.overview

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
    @Test
    fun theEventBecomesANavigationEffect() =
        runTest {
            val viewModel = AccountViewModel()
            val effects = mutableListOf<AccountEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }

            viewModel.onEvent(AccountEvent.AboutClicked)

            assertEquals(listOf<AccountEffect>(AccountEffect.OpenAbout), effects)
        }
}
