package com.sauerwein.booktracker.ui.designsystem.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sauerwein.booktracker.ui.designsystem.preview.ScreenPreview
import com.sauerwein.booktracker.ui.designsystem.preview.ThemePreviews
import com.sauerwein.booktracker.ui.designsystem.theme.BookTrackerTheme

/** Reloads [content] when the user pulls it down. Works only if [content] scrolls, even if it is short. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = BookTrackerTheme.colors.surface,
                color = BookTrackerTheme.colors.primary,
            )
        },
    ) { content() }
}

@Composable
private fun PreviewList() {
    LazyColumn(Modifier.fillMaxSize()) {
        items(count = 3) { BookRow("Book $it", author = "Author", coverUrl = null, onClick = {}) }
    }
}

@ThemePreviews
@Composable
private fun PullToRefreshIdlePreview() = ScreenPreview { PullToRefresh(isRefreshing = false, onRefresh = {}) { PreviewList() } }

@ThemePreviews
@Composable
private fun PullToRefreshRefreshingPreview() = ScreenPreview { PullToRefresh(isRefreshing = true, onRefresh = {}) { PreviewList() } }
