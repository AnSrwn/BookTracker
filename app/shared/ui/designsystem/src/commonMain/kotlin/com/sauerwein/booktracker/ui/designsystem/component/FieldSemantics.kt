package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.ui.semantics.SemanticsPropertyReceiver

/**
 * Names a text field for screen readers without hiding what the user typed. Each platform reads a
 * different property: Android a content description would stop TalkBack from moving through the
 * typed text, and iOS ignores the hint text.
 */
internal expect fun SemanticsPropertyReceiver.fieldName(name: String)
