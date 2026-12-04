package com.sauerwein.booktracker.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.PrimaryButton
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing

@Composable
fun PlaceholderScreen(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopBar(title = title, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BodyText(body, textAlign = TextAlign.Center)
            if (actionLabel != null) PrimaryButton(actionLabel, onAction)
        }
    }
}

@ThemePreviews
@Composable
private fun PlaceholderScreenWithActionPreview() =
    ScreenPreview { PlaceholderScreen("My books", "Your books show up here.", actionLabel = "Open a sample book") }

@ThemePreviews
@Composable
private fun PlaceholderScreenWithBackPreview() =
    ScreenPreview { PlaceholderScreen("About", "BookTracker keeps track of your books.", onBack = {}) }
