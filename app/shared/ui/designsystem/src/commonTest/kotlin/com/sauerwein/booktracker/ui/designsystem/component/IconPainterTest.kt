package com.sauerwein.booktracker.ui.designsystem.component

import kotlin.test.Test
import kotlin.test.assertEquals

class IconPainterTest {
    @Test
    fun aSquareSymbolGetsTheMaterialInset() {
        assertEquals(
            SymbolRect(x = 2.0, y = 2.0, width = 20.0, height = 20.0),
            symbolRect(box = 24.0, symbolWidth = 10.0, symbolHeight = 10.0),
        )
    }

    @Test
    fun aWideSymbolFitsItsWidthAndIsCenteredVertically() {
        assertEquals(
            SymbolRect(x = 2.0, y = 7.0, width = 20.0, height = 10.0),
            symbolRect(box = 24.0, symbolWidth = 40.0, symbolHeight = 20.0),
        )
    }

    @Test
    fun aTallSymbolFitsItsHeightAndIsCenteredHorizontally() {
        assertEquals(
            SymbolRect(x = 7.0, y = 2.0, width = 10.0, height = 20.0),
            symbolRect(box = 24.0, symbolWidth = 5.0, symbolHeight = 10.0),
        )
    }
}
