package com.sauerwein.booktracker.ui.feature.account.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sauerwein.booktracker.core.auth.models.Account
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.CaptionText
import com.sauerwein.booktracker.ui.designsystem.component.ContentCard
import com.sauerwein.booktracker.ui.designsystem.component.IconSet
import com.sauerwein.booktracker.ui.designsystem.component.InitialsAvatar
import com.sauerwein.booktracker.ui.designsystem.component.ListDivider
import com.sauerwein.booktracker.ui.designsystem.component.ListGroup
import com.sauerwein.booktracker.ui.designsystem.component.ListRow
import com.sauerwein.booktracker.ui.designsystem.component.ListRowTone
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.TextTone
import com.sauerwein.booktracker.ui.designsystem.component.TitleText
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.account.resources.Res
import com.sauerwein.booktracker.ui.feature.account.resources.account_about
import com.sauerwein.booktracker.ui.feature.account.resources.account_developer
import com.sauerwein.booktracker.ui.feature.account.resources.account_sign_out
import com.sauerwein.booktracker.ui.feature.account.resources.account_title
import com.sauerwein.booktracker.ui.feature.account.resources.account_version
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AccountScreen(
    state: AccountState,
    onEvent: (AccountEvent) -> Unit,
) {
    ScreenScaffold(
        topBar = { ScreenTopBar(title = stringResource(Res.string.account_title)) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.section),
        ) {
            state.account?.let { account ->
                ContentCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(Spacing.m),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InitialsAvatar(initials = account.initials)
                        // An email in the title font breaks at its dots, so without a name it stays body text on one line
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                            val name = account.name
                            if (name != null) {
                                TitleText(text = name)
                                BodyText(text = account.email, tone = TextTone.MUTED, maxLines = 1)
                            } else {
                                BodyText(text = account.email, maxLines = 1)
                            }
                        }
                    }
                }
            }

            ListGroup {
                ListRow(
                    title = stringResource(Res.string.account_about),
                    icon = IconSet.Info,
                    onClick = { onEvent(AccountEvent.AboutClicked) },
                )
                if (state.showDeveloper) {
                    ListDivider()
                    ListRow(
                        title = stringResource(Res.string.account_developer),
                        icon = IconSet.Developer,
                        onClick = { onEvent(AccountEvent.DeveloperClicked) },
                    )
                }
            }

            ListGroup {
                ListRow(
                    title = stringResource(Res.string.account_sign_out),
                    icon = IconSet.SignOut,
                    tone = ListRowTone.PRIMARY,
                    onClick = if (state.signingOut) null else ({ onEvent(AccountEvent.SignOutClicked) }),
                )
            }

            CaptionText(
                text = stringResource(Res.string.account_version, state.version),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val previewState =
    AccountState(account = Account(name = "Jamie Reader", email = "jamie@example.com"), version = "1.0.0")

@ThemePreviews
@Composable
private fun AccountScreenPreview() = ScreenPreview { AccountScreen(previewState, onEvent = {}) }

@ThemePreviews
@Composable
private fun AccountScreenWithoutNamePreview() =
    ScreenPreview { AccountScreen(previewState.copy(account = Account(name = null, email = "jamie.reader@example.com")), onEvent = {}) }

@ThemePreviews
@Composable
private fun AccountScreenDevBuildPreview() = ScreenPreview { AccountScreen(previewState.copy(showDeveloper = true), onEvent = {}) }

@ThemePreviews
@Composable
private fun AccountScreenSigningOutPreview() = ScreenPreview { AccountScreen(previewState.copy(signingOut = true), onEvent = {}) }
