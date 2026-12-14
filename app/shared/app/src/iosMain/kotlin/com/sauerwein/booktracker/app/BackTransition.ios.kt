package com.sauerwein.booktracker.app

import androidx.navigation3.ui.defaultPopTransitionSpec

internal actual fun backTransition(): StackTransition = defaultPopTransitionSpec()
