// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.data.settings.UiStyle
import com.alforjadigital.ultimatenotes.ui.theme.LocalUiStyle

/** The bottom bar of the current style. */
@Composable
internal fun StyledBottomBar(
    state: MainUiState,
    actions: ListActions,
    onNewNote: () -> Unit,
    onSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (LocalUiStyle.current == UiStyle.POSTER) {
        PosterToolbar(state, actions, onNewNote, onSearch, onOpenDrawer, modifier)
    } else {
        FloatingSearchBar(onNewNote = onNewNote, onSearch = onSearch, modifier = modifier)
    }
}

/**
 * Menu, search and sort in a floating toolbar with the new-note button beside it, above the
 * navigation bar and the keyboard. It takes [FloatingSearchBarHeight], like the capsule.
 */
@Composable
private fun PosterToolbar(
    state: MainUiState,
    actions: ListActions,
    onNewNote: () -> Unit,
    onSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()
    HorizontalFloatingToolbar(
        expanded = true,
        floatingActionButton = {
            FloatingToolbarDefaults.VibrantFloatingActionButton(onClick = onNewNote) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.note_new))
            }
        },
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = colors
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.folders_open))
        }
        IconButton(onClick = onSearch) {
            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_field))
        }
        SortButton(state, actions)
    }
}

@Composable
private fun SortButton(state: MainUiState, actions: ListActions) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(
                painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.list_sort_by)
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            SortMenuItems(state.sortOrder, actions.onSortOrder, onPicked = { open = false })
        }
    }
}
