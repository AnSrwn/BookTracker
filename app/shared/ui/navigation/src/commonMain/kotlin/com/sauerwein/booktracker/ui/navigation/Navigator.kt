package com.sauerwein.booktracker.ui.navigation

/** Moves within the back stack of the current tab, or to another tab. */
interface Navigator {
    fun navigate(key: AppNavKey)

    fun goBack()

    /** Same as a tap on the tab: its back stack stays as the user left it. */
    fun openTab(tab: AppTab)

    /** Opens [tab] with [root] as its only screen; the screens the user left there are closed. */
    fun openTab(
        tab: AppTab,
        root: AppNavKey,
    )
}
