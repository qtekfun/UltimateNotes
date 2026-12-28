// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import com.alforjadigital.ultimatenotes.domain.list.NoteSection
import com.alforjadigital.ultimatenotes.ui.theme.folderTone

private val CARD_WIDTH = 240.dp
private val CARD_MIN_HEIGHT = 160.dp
private val SELECTED_BORDER = 3.dp
private const val PREVIEW_LINES = 3

/** The pinned notes as big cards in the color of their folder, side by side. */
@Composable
internal fun PinnedCarousel(notes: List<NoteListItem>, state: MainUiState, actions: ListActions) {
    // A LazyRow rather than a Material carousel: those need a fixed height, which cuts large text.
    LazyRow(
        contentPadding = PaddingValues(horizontal = LIST_MARGIN),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(notes, key = { _, note -> note.localId }) { index, note ->
            PinnedCard(
                note = note,
                display = RowDisplay(
                    section = NoteSection.Pinned,
                    index = index,
                    count = notes.size,
                    showFolder = state.showFolder,
                    selecting = state.selecting,
                    selected = note.localId in state.selectedIds
                ),
                actions = actions
            )
        }
    }
}

@Composable
private fun PinnedCard(note: NoteListItem, display: RowDisplay, actions: ListActions) {
    val colors = MaterialTheme.colorScheme
    val tone = colors.folderTone(note.category)
    val toggle = { actions.onToggleSelected(note.localId) }
    Surface(
        modifier = Modifier.width(CARD_WIDTH),
        shape = MaterialTheme.shapes.extraLarge,
        color = tone.container,
        contentColor = tone.content,
        border = if (display.selected) BorderStroke(SELECTED_BORDER, colors.primary) else null
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = CARD_MIN_HEIGHT)
                .combinedClickable(
                    role = Role.Button,
                    onLongClick = toggle,
                    onClick = {
                        if (display.selecting) toggle() else actions.onOpenNote(note.localId)
                    }
                )
                .semantics(
                    mergeDescendants = true,
                    properties = noteSemantics(note, display.selected, actions)
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PinnedHeader(note, display)
            Text(
                text = note.preview.ifEmpty { stringResource(R.string.note_no_preview) },
                style = MaterialTheme.typography.bodyMedium,
                minLines = PREVIEW_LINES,
                maxLines = PREVIEW_LINES,
                overflow = TextOverflow.Ellipsis
            )
            note.tasks?.let { CardProgress(it) }
            PinnedFooter(note, display)
        }
    }
}

/** The title, with the checkbox while picking or else the favorite mark. */
@Composable
private fun PinnedHeader(note: NoteListItem, display: RowDisplay) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = note.title.ifEmpty { stringResource(R.string.note_untitled) },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmallEmphasized,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (display.selecting) {
            Checkbox(checked = display.selected, onCheckedChange = null)
        } else if (note.favorite) {
            FavoriteMark(tint = LocalContentColor.current)
        }
    }
}

@Composable
private fun PinnedFooter(note: NoteListItem, display: RowDisplay) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = formatNoteDate(note, display.section),
            style = MaterialTheme.typography.labelMediumEmphasized
        )
        if (display.showFolder && note.category.isNotEmpty()) {
            Text(
                text = note.category,
                style = MaterialTheme.typography.labelMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
