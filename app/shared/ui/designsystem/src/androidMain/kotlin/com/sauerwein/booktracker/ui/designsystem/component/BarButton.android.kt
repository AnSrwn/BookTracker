package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.runtime.Composable

@Composable
internal actual fun BarButton(
    icon: IconToken,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    loading: Boolean,
) = IconActionButton(icon, label, onClick, enabled = enabled, loading = loading)
