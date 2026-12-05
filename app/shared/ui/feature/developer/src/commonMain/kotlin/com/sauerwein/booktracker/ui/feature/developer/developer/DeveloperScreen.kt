package com.sauerwein.booktracker.ui.feature.developer.developer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.core.server.Server
import com.sauerwein.booktracker.ui.designsystem.component.BodyText
import com.sauerwein.booktracker.ui.designsystem.component.ConfirmDialog
import com.sauerwein.booktracker.ui.designsystem.component.ListDivider
import com.sauerwein.booktracker.ui.designsystem.component.ListGroup
import com.sauerwein.booktracker.ui.designsystem.component.ListRow
import com.sauerwein.booktracker.ui.designsystem.component.OverlineText
import com.sauerwein.booktracker.ui.designsystem.component.ScreenScaffold
import com.sauerwein.booktracker.ui.designsystem.component.ScreenTopBar
import com.sauerwein.booktracker.ui.designsystem.component.TextTone
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.Spacing
import com.sauerwein.booktracker.ui.feature.developer.resources.Res
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_body
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_cancel
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_confirm
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_confirm_text
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_confirm_title
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_in_use
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_server
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_server_dev
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_server_prod
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_switching
import com.sauerwein.booktracker.ui.feature.developer.resources.developer_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DeveloperScreen(
    state: DeveloperState,
    onEvent: (DeveloperEvent) -> Unit,
) {
    ScreenScaffold(
        topBar = {
            ScreenTopBar(
                title = stringResource(Res.string.developer_title),
                onBack = { onEvent(DeveloperEvent.BackClicked) },
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            OverlineText(text = stringResource(Res.string.developer_server))

            ListGroup {
                Server.entries.forEachIndexed { index, server ->
                    if (index > 0) ListDivider()

                    val current = server == state.current
                    ListRow(
                        title =
                            when (server) {
                                Server.DEV -> stringResource(Res.string.developer_server_dev)
                                Server.PROD -> stringResource(Res.string.developer_server_prod)
                            },
                        value = if (current) stringResource(Res.string.developer_in_use) else null,
                        onClick = if (current) null else ({ onEvent(DeveloperEvent.ServerClicked(server)) }),
                    )
                }
            }

            BodyText(text = stringResource(Res.string.developer_body), tone = TextTone.MUTED)
        }
    }

    if (state.pending != null) {
        ConfirmDialog(
            title = stringResource(Res.string.developer_confirm_title),
            text = stringResource(Res.string.developer_confirm_text),
            confirmLabel = stringResource(Res.string.developer_confirm),
            onConfirm = { onEvent(DeveloperEvent.SwitchConfirmed) },
            dismissLabel = stringResource(Res.string.developer_cancel),
            onDismiss = { onEvent(DeveloperEvent.SwitchDismissed) },
            confirmLoading = state.switching,
            confirmLoadingLabel = stringResource(Res.string.developer_switching),
        )
    }
}

@ThemePreviews
@Composable
private fun DeveloperScreenPreview() = ScreenPreview { DeveloperScreen(DeveloperState(current = Server.DEV), onEvent = {}) }

@ThemePreviews
@Composable
private fun DeveloperScreenConfirmPreview() =
    ScreenPreview { DeveloperScreen(DeveloperState(current = Server.DEV, pending = Server.PROD), onEvent = {}) }

@ThemePreviews
@Composable
private fun DeveloperScreenSwitchingPreview() =
    ScreenPreview { DeveloperScreen(DeveloperState(current = Server.DEV, pending = Server.PROD, switching = true), onEvent = {}) }
