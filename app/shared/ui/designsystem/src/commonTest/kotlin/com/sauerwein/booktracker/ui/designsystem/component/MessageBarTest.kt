package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.material3.SnackbarDuration
import kotlin.test.Test
import kotlin.test.assertEquals

class MessageBarTest {
    @Test
    fun aPlainMessageIsShort() {
        assertEquals(SnackbarDuration.Short, messageDuration(actionLabel = null))
    }

    @Test
    fun aMessageWithAnActionStaysLonger() {
        assertEquals(SnackbarDuration.Long, messageDuration(actionLabel = "Try again"))
    }
}
