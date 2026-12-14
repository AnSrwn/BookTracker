package com.sauerwein.booktracker.app

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

private const val BACK_FADE_MILLIS = 200

/**
 * The closing screen stays on top and takes all taps until the fade ends. With the 700 ms of
 * Navigation 3, a quick tap after going back would be lost.
 */
internal actual fun backTransition(): StackTransition =
    {
        ContentTransform(
            targetContentEnter = fadeIn(tween(BACK_FADE_MILLIS)),
            initialContentExit = fadeOut(tween(BACK_FADE_MILLIS)),
        )
    }
