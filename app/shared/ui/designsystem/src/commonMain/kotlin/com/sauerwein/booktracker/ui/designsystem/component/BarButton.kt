package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.runtime.Composable

/**
 * An icon button in [ScreenTopBar]. On iOS 26+ it is a native Liquid Glass button, because
 * Compose cannot draw glass (ADR-001); elsewhere it is an [IconActionButton].
 */
@Composable
internal expect fun BarButton(
    icon: IconToken,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    loading: Boolean,
)
