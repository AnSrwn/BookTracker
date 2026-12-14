package com.sauerwein.booktracker.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene

internal typealias StackTransition = AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform

/** Animation after the back key or the back button. The back gesture has its own. */
internal expect fun backTransition(): StackTransition
