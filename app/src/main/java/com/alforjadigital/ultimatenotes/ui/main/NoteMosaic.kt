// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// A little under 160dp, so a 360dp wide phone still fits two columns with its margins.
private val CARD_MIN_WIDTH = 156.dp
private val CARD_GAP = 8.dp
private val EMPTY_PADDING = 96.dp

/** Dated sections of cards in as many columns as fit; headers span them all. */
@Composable
internal fun NoteMosaic(state: MainUiState, actions: ListActions, contentPadding: PaddingValues) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(CARD_MIN_WIDTH),
        modifier = Modifier.fillMaxSize().padding(horizontal = LIST_MARGIN),
        contentPadding = contentPadding,
        verticalItemSpacing = CARD_GAP,
        horizontalArrangement = Arrangement.spacedBy(CARD_GAP)
    ) {
        if (state.groups.isEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine) {
                Box(
                    Modifier.fillMaxWidth().padding(vertical = EMPTY_PADDING),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.loaded) EmptyState(state.selection, swipe = false)
                }
            }
        }
        state.groups.forEach { group ->
            item(key = group.section.key(), span = StaggeredGridItemSpan.FullLine) {
                SectionHeader(group.section)
            }
            itemsIndexed(group.notes, key = { _, note -> note.localId }) { index, note ->
                NoteCard(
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
