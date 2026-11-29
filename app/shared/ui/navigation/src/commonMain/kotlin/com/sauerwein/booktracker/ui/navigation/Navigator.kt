package com.sauerwein.booktracker.ui.navigation

/** Moves within the back stack of the current tab. */
interface Navigator {
    fun navigate(key: AppNavKey)

    fun goBack()
}
