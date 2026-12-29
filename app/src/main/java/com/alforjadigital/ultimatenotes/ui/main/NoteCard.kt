// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.checklist.TaskProgress
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import com.alforjadigital.ultimatenotes.ui.theme.FolderBadge
import com.alforjadigital.ultimatenotes.ui.theme.FolderTone
import com.alforjadigital.ultimatenotes.ui.theme.ShapeBadge
import com.alforjadigital.ultimatenotes.ui.theme.folderTone

private val CARD_CORNER = 28.dp
private val SELECTED_CORNER = 12.dp
private val CARD_PADDING = 16.dp
private val BADGE_SIZE = 32.dp
private val BADGE_RING = 4.dp
private const val TITLE_LINES = 3
private const val PREVIEW_LINES = 6
private const val TRACK_ALPHA = 0.24f

/**
 * A note as a card in its folder's color. A selected one takes the primary color, squarer
 * corners and a check. Heights follow the content, so large fonts fit.
 */
@Composable
internal fun NoteCard(
    note: NoteListItem,
    display: RowDisplay,
    actions: ListActions,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val tone = if (display.selected) {
        FolderTone(colors.primary, colors.onPrimary)
    } else {
        colors.folderTone(note.category)
    }
    val toggle = { actions.onToggleSelected(note.localId) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (display.selected) SELECTED_CORNER else CARD_CORNER),
        color = tone.container,
        contentColor = tone.content
    ) {
        Column(
            modifier = Modifier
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
                .padding(CARD_PADDING),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardContent(note, display)
        }
    }
}

@Composable
private fun CardContent(note: NoteListItem, display: RowDisplay) {
    CardHeader(note, display)
    Text(
        text = note.title.ifEmpty { stringResource(R.string.note_untitled) },
        style = MaterialTheme.typography.titleMediumEmphasized,
        maxLines = TITLE_LINES,
        overflow = TextOverflow.Ellipsis
    )
    Text(
        text = note.preview.ifEmpty { stringResource(R.string.note_no_preview) },
        style = MaterialTheme.typography.bodyMedium,
        maxLines = PREVIEW_LINES,
        overflow = TextOverflow.Ellipsis
    )
    note.tasks?.let { CardProgress(it) }
    Text(
        text = formatNoteDate(note, display.section),
        style = MaterialTheme.typography.labelMediumEmphasized
    )
}

/** The check or folder badge, the folder name and the favorite mark; nothing if none apply. */
@Composable
private fun CardHeader(note: NoteListItem, display: RowDisplay) {
    val favorite = note.favorite && !display.selecting
    if (!display.selected && !display.showFolder && !favorite) return
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (display.selected) {
            ShapeBadge(
                rememberVectorPainter(Icons.Default.Check),
                container = colors.onPrimary,
                content = colors.primary,
                size = BADGE_SIZE + BADGE_RING * 2
            )
        } else if (display.showFolder) {
            // The badge has the card's own tone: a ring of surface keeps its shape visible.
            FolderBadge(
                note.category,
                modifier = Modifier.background(colors.surface, CircleShape).padding(BADGE_RING),
                size = BADGE_SIZE
            )
        }
        Box(Modifier.weight(1f)) {
            if (display.showFolder && note.category.isNotEmpty()) {
                Text(
                    text = note.category,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (favorite) FavoriteMark(tint = LocalContentColor.current)
    }
}

/** A still wave and "done/total", read out as one sentence. */
@Composable
internal fun CardProgress(tasks: TaskProgress) {
    val spoken = pluralStringResource(
        R.plurals.task_progress_spoken,
        tasks.total,
        tasks.done,
        tasks.total
    )
    val color = LocalContentColor.current
    Column(
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LinearWavyProgressIndicator(
            progress = { tasks.done.toFloat() / tasks.total },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = color.copy(alpha = TRACK_ALPHA),
            // Not moving: many cards waving at once would distract and drain the battery.
            waveSpeed = 0.dp
        )
        Text(
            text = stringResource(R.string.task_progress, tasks.done, tasks.total),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
