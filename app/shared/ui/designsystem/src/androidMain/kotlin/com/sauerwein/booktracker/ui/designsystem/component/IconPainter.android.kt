package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import org.jetbrains.compose.resources.painterResource

@Composable
internal actual fun iconPainter(
    icon: IconToken,
    size: Dp,
): Painter = painterResource(icon.resource)
