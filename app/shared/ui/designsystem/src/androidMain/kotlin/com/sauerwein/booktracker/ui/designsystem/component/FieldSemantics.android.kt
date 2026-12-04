package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.hintText

internal actual fun SemanticsPropertyReceiver.fieldName(name: String) {
    hintText = name
}
