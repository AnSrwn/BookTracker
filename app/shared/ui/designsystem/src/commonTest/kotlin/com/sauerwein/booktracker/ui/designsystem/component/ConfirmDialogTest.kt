package com.sauerwein.booktracker.ui.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals

class ConfirmDialogTest {
    @Test
    fun aNormalDialogMakesTheActionTheFilledButtonAtTheEnd() {
        assertEquals(
            DialogButtonRoles(
                start = DialogSlot(DialogAction.DISMISS, DialogButtonStyle.INLINE),
                end = DialogSlot(DialogAction.CONFIRM, DialogButtonStyle.FILLED),
            ),
            dialogButtonRoles(destructive = false),
        )
    }

    @Test
    fun aDestructiveDialogMakesCancelTheFilledButtonAndTheActionRed() {
        assertEquals(
            DialogButtonRoles(
                start = DialogSlot(DialogAction.CONFIRM, DialogButtonStyle.INLINE_DESTRUCTIVE),
                end = DialogSlot(DialogAction.DISMISS, DialogButtonStyle.FILLED),
            ),
            dialogButtonRoles(destructive = true),
        )
    }

    @Test
    fun bothButtonsWorkWhileNothingLoads() {
        assertEquals(DialogButtonState(enabled = true, loading = false), dialogButtonState(DialogAction.CONFIRM, confirmLoading = false))
        assertEquals(DialogButtonState(enabled = true, loading = false), dialogButtonState(DialogAction.DISMISS, confirmLoading = false))
    }

    @Test
    fun whileTheActionLoadsCancelIsDisabled() {
        assertEquals(DialogButtonState(enabled = true, loading = true), dialogButtonState(DialogAction.CONFIRM, confirmLoading = true))
        assertEquals(DialogButtonState(enabled = false, loading = false), dialogButtonState(DialogAction.DISMISS, confirmLoading = true))
    }
}
