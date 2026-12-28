package com.sauerwein.booktracker.ui.common

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SnackbarControllerTest {
    private val controller = SnackbarController()

    @Test
    fun messagesComeOneAfterAnotherUntilDismissed() =
        runTest {
            controller.show("first")
            controller.show("second")

            val first = controller.current.first()
            assertEquals("first", first?.text)

            controller.dismiss(first!!)
            val second = controller.current.first()
            assertEquals("second", second?.text)

            controller.dismiss(second!!)
            assertNull(controller.current.first())
        }

    @Test
    fun aStaleDismissKeepsTheCurrentMessage() =
        runTest {
            controller.show("same")
            val stale = controller.current.first()!!
            controller.dismiss(stale)
            controller.show("same")

            controller.dismiss(stale)

            assertEquals("same", controller.current.first()?.text)
        }

    @Test
    fun aMessageCarriesItsAction() =
        runTest {
            var tapped = false
            controller.show("Couldn't add", actionLabel = "Try again", onAction = { tapped = true })

            val message = controller.current.first()!!
            assertEquals("Try again", message.actionLabel)

            message.onAction()
            assertEquals(true, tapped)
        }
}
