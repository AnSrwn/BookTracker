package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription

// VoiceOver reads the content description as the field's label and the typed text as its value
internal actual fun SemanticsPropertyReceiver.fieldName(name: String) {
    contentDescription = name
}
