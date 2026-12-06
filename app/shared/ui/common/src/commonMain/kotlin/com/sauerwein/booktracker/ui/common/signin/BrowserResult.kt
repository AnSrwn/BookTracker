package com.sauerwein.booktracker.ui.common.signin

sealed interface BrowserResult {
    data class Redirect(
        val uri: String,
    ) : BrowserResult

    data object Cancelled : BrowserResult

    /** No browser, or the platform refused to show it. */
    data object Failed : BrowserResult
}
