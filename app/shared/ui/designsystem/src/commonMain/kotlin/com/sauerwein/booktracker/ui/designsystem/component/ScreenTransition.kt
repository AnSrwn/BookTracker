package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Transition
import androidx.compose.runtime.compositionLocalOf

/**
 * The change between two screens, seen from the screen that reads it. The app shell provides it;
 * null where no screen change can happen, e.g. in previews.
 */
val LocalScreenTransition = compositionLocalOf<Transition<EnterExitState>?> { null }
