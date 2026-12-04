package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Closes the keyboard and clears the focus when the user taps on this element outside an input
 * field. Put it on the root of a screen; [ScreenScaffold] already does.
 *
 * Children that handle a tap (buttons, tabs, fields) take it first, so they keep working, and a
 * scroll is not a tap. Only taps on empty space or plain text reach this listener.
 */
@Composable
fun Modifier.hideKeyboardOnTapOutside(): Modifier {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    return pointerInput(focusManager, keyboard) {
        detectTapGestures(
            onTap = {
                focusManager.clearFocus()
                keyboard?.hide()
            },
        )
    }
}
