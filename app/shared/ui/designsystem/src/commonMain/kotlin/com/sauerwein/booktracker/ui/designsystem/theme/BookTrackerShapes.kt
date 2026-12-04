package com.sauerwein.booktracker.ui.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

object CornerRadii {
    val small = 10.dp
    val medium = 16.dp
    val large = 24.dp
    val extraLarge = 28.dp
}

@Immutable
internal data class BookTrackerShapes(
    val small: CornerBasedShape = RoundedCornerShape(CornerRadii.small),
    val medium: CornerBasedShape = RoundedCornerShape(CornerRadii.medium),
    val large: CornerBasedShape = RoundedCornerShape(CornerRadii.large),
    val extraLarge: CornerBasedShape = RoundedCornerShape(CornerRadii.extraLarge),
    val full: CornerBasedShape = CircleShape,
)

internal fun BookTrackerShapes.toMaterial() =
    Shapes(
        extraSmall = small,
        small = small,
        medium = medium,
        large = large,
        extraLarge = extraLarge,
    )
