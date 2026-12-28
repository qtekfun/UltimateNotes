// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.data.settings.UiStyle
import com.alforjadigital.ultimatenotes.ui.theme.LocalUiStyle
import com.alforjadigital.ultimatenotes.ui.theme.groupedBackground

/** The top bar of the current style; picking notes brings the same selection bar to all. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StyledTopBar(
    state: MainUiState,
    actions: ListActions,
    onOpenDrawer: () -> Unit,
    onMove: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    if (LocalUiStyle.current == UiStyle.POSTER && !state.selecting) {
        PosterTopBar(state, actions.onRefresh, scrollBehavior)
    } else {
        MainTopBar(state, actions, onOpenDrawer, onMove, scrollBehavior)
    }
}

/**
 * The folder's name as a poster headline that collapses on scroll, with the note count under it.
 * The menu and sort order live in [PosterToolbar]; only the sync button stays up here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PosterTopBar(
    state: MainUiState,
    onRefresh: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    val title = folderTitle(state.selection)
    TwoRowsTopAppBar(
        title = { expanded ->
            if (expanded) {
                PosterTitle(title, state)
            } else {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        actions = { SyncButton(state, onRefresh) },
        // The bar grows past this when two lines or a large font need more room.
        expandedHeight = TopAppBarDefaults.LargeFlexibleAppBarWithSubtitleExpandedHeight,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.groupedBackground,
            scrolledContainerColor = MaterialTheme.colorScheme.groupedBackground
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun PosterTitle(title: String, state: MainUiState) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.displayMediumEmphasized,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (state.loaded) {
            val count = state.groups.sumOf { it.notes.size }
            Text(
                pluralStringResource(R.plurals.poster_note_count, count, count),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
