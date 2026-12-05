package com.sauerwein.booktracker.ui.feature.welcome.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.ButtonSize
import com.sauerwein.booktracker.ui.designsystem.component.DisplayText
import com.sauerwein.booktracker.ui.designsystem.component.IllustrationSize
import com.sauerwein.booktracker.ui.designsystem.component.LeafSprig
import com.sauerwein.booktracker.ui.designsystem.component.PrimaryButton
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.SecondaryButton
import com.sauerwein.booktracker.ui.designsystem.component.SpotIllustration
import com.sauerwein.booktracker.ui.designsystem.component.TertiaryButton
import com.sauerwein.booktracker.ui.designsystem.component.TextTone
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.welcome.resources.Res
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_create_account
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_creating_account
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_developer
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_sign_in
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_signing_in
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_tagline
import com.sauerwein.booktracker.ui.feature.welcome.resources.welcome_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WelcomeScreen(
    state: WelcomeState,
    onEvent: (WelcomeEvent) -> Unit,
) {
    ScreenScaffold { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            LeafSprig(modifier = Modifier.align(Alignment.TopStart), mirrored = true)
            LeafSprig(modifier = Modifier.align(Alignment.BottomEnd), rotation = 160f)

            // At least as tall as the screen, so the content stays centered and still scrolls on small screens
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(Spacing.screen),
                verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SpotIllustration(size = IllustrationSize.LARGE)
                DisplayText(text = stringResource(Res.string.welcome_title), textAlign = TextAlign.Center)
                BodyText(text = stringResource(Res.string.welcome_tagline), tone = TextTone.MUTED, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(Spacing.xl))

                PrimaryButton(
                    text = stringResource(Res.string.welcome_sign_in),
                    onClick = { onEvent(WelcomeEvent.SignInClicked) },
                    enabled = !state.busy,
                    loading = state.signingIn,
                    loadingLabel = stringResource(Res.string.welcome_signing_in),
                    modifier = Modifier.fillMaxWidth(),
                )
                SecondaryButton(
                    text = stringResource(Res.string.welcome_create_account),
                    onClick = { onEvent(WelcomeEvent.CreateAccountClicked) },
                    size = ButtonSize.MEDIUM,
                    enabled = !state.busy,
                    loading = state.creatingAccount,
                    loadingLabel = stringResource(Res.string.welcome_creating_account),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.showDeveloper) {
                    TertiaryButton(
                        text = stringResource(Res.string.welcome_developer),
                        onClick = { onEvent(WelcomeEvent.DeveloperClicked) },
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun WelcomeScreenPreview() = ScreenPreview { WelcomeScreen(WelcomeState(), onEvent = {}) }

@ThemePreviews
@Composable
private fun WelcomeScreenSigningInPreview() = ScreenPreview { WelcomeScreen(WelcomeState(signingIn = true), onEvent = {}) }

@ThemePreviews
@Composable
private fun WelcomeScreenCreatingAccountPreview() = ScreenPreview { WelcomeScreen(WelcomeState(creatingAccount = true), onEvent = {}) }

@ThemePreviews
@Composable
private fun WelcomeScreenDevBuildPreview() = ScreenPreview { WelcomeScreen(WelcomeState(showDeveloper = true), onEvent = {}) }
