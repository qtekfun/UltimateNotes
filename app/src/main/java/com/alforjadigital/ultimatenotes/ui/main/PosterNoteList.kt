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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.alforjadigital.ultimatenotes.domain.list.NoteGroup
import com.alforjadigital.ultimatenotes.domain.list.NoteSection

/** The Poster list: pinned notes as a row of big cards, the other sections as rows below. */
@Composable
internal fun PosterNoteList(
    state: MainUiState,
    actions: ListActions,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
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
        state.groups.forEach { posterSection(it, state, actions) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.posterSection(
    group: NoteGroup,
    state: MainUiState,
    actions: ListActions
) {
    // The margin goes on each item, so the cards can scroll from edge to edge.
    val margin = Modifier.padding(horizontal = LIST_MARGIN)
    stickyHeader(key = group.section.key()) {
        Box(margin) { SectionHeader(group.section) }
    }
    if (group.section == NoteSection.Pinned) {
        item(key = "pinned-cards") {
            PinnedCarousel(group.notes, state, actions)
        }
    } else {
        itemsIndexed(group.notes, key = { _, note -> note.localId }) { index, note ->
            Box(margin) {
                SwipeableNoteRow(
                    note = note,
                    display = RowDisplay(
                        section = group.section,
                        index = index,
                        count = group.notes.size,
                        showFolder = state.showFolder,
                        selecting = state.selecting,
                        selected = note.localId in state.selectedIds,
                        largeTitle = true
                    ),
                    actions = actions
                )
            }
        }
    }
}
