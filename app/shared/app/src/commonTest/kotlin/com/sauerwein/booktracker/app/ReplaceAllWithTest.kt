package com.sauerwein.booktracker.app

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.sauerwein.booktracker.ui.navigation.AddBookKey
import com.sauerwein.booktracker.ui.navigation.ManualBookKey
import kotlin.test.Test
import kotlin.test.assertEquals

class ReplaceAllWithTest {
    @Test
    fun leavesOnlyTheNewRoot() {
        val backStack = NavBackStack<NavKey>(AddBookKey(), ManualBookKey(title = "Opas Gedichte"))
        val root = AddBookKey.fresh("dune")

        backStack.replaceAllWith(root)

        assertEquals(listOf<NavKey>(root), backStack.toList())
    }
}
