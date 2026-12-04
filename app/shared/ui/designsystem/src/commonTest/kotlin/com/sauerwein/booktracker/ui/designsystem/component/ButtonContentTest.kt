package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ButtonContentTest {
    @Test
    fun aTapRunsTheActionWhenNotLoading() {
        var clicks = 0
        guardedClick(loading = false) { clicks++ }()
        assertEquals(1, clicks)
    }

    @Test
    fun aTapDoesNothingWhileLoading() {
        var clicks = 0
        guardedClick(loading = true) { clicks++ }()
        assertEquals(0, clicks)
    }

    @Test
    fun screenReadersHearLoadingOnlyWhenTheLabelStaysTheSame() {
        assertTrue(needsBusyDescription(loading = true, loadingLabel = null))
        assertFalse(needsBusyDescription(loading = true, loadingLabel = "Adding"))
        assertFalse(needsBusyDescription(loading = false, loadingLabel = null))
    }

    @Test
    fun onlyAButtonThatCanLoadKeepsRoomForTheLoadingContent() {
        assertTrue(reservesLoadingSpace(loading = false, loadingLabel = "Adding"))
        assertTrue(reservesLoadingSpace(loading = true, loadingLabel = null))
        assertFalse(reservesLoadingSpace(loading = false, loadingLabel = null))
    }

    @Test
    fun buttonSizesMatchTheBoard() {
        assertEquals(listOf(40.dp, 18.dp), listOf(ButtonSize.SMALL.height, ButtonSize.SMALL.progress))
        assertEquals(listOf(56.dp, 24.dp), listOf(ButtonSize.MEDIUM.height, ButtonSize.MEDIUM.progress))
    }
}
