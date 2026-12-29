// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.data.settings.UiStyle
import com.alforjadigital.ultimatenotes.domain.folder.FolderSelection
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import com.alforjadigital.ultimatenotes.ui.theme.LocalUiStyle

internal val LIST_MARGIN = 16.dp

/** Folders are named where notes of several of them mix. */
internal val MainUiState.showFolder: Boolean
    get() = selection == FolderSelection.All || selection == FolderSelection.Favorites

/** The note list in the style picked in Settings, with pull to refresh and multi-select. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteList(
    state: MainUiState,
    actions: ListActions,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = actions.onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        when (LocalUiStyle.current) {
            UiStyle.SEGMENTED -> SegmentedNoteList(state, actions, contentPadding)
            UiStyle.MOSAIC -> NoteMosaic(state, actions, contentPadding)
            UiStyle.POSTER -> PosterNoteList(state, actions, contentPadding)
        }
    }
}

/** Dated sections of joined rows, with sticky headers and swipe actions. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SegmentedNoteList(
    state: MainUiState,
    actions: ListActions,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = LIST_MARGIN),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        if (state.groups.isEmpty()) {
            item {
                Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    if (state.loaded) EmptyState(state.selection)
                }
            }
        }
        state.groups.forEach { group ->
            stickyHeader(key = group.section.key()) { SectionHeader(group.section) }
            itemsIndexed(group.notes, key = { _, note -> note.localId }) { index, note ->
                SwipeableNoteRow(
                    note = note,
                    display = RowDisplay(
                        section = group.section,
                        index = index,
                        count = group.notes.size,
                        showFolder = state.showFolder,
                        selecting = state.selecting,
                        selected = note.localId in state.selectedIds
                    ),
                    actions = actions
                )
            }
        }
    }
}

@Composable
internal fun SwipeableNoteRow(note: NoteListItem, display: RowDisplay, actions: ListActions) {
    val shapes = ListItemDefaults.segmentedShapes(display.index, display.count)
    SwipeableNote(note, actions, enabled = !display.selecting, shape = shapes.shape) {
        NoteRow(note, display, shapes, actions)
    }
}
