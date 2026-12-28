// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import com.alforjadigital.ultimatenotes.domain.list.NoteSection
import com.alforjadigital.ultimatenotes.ui.theme.FolderBadge
import com.alforjadigital.ultimatenotes.ui.theme.groupedItem
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val ROW_MIN_HEIGHT = 72.dp
private val ICON_SIZE = 20.dp

/** How a row is shown: where it sits and whether the list is in multi-select mode. */
internal data class RowDisplay(
    val section: NoteSection,
    val index: Int,
    val count: Int,
    val showFolder: Boolean,
    val selecting: Boolean,
    val selected: Boolean,
    val largeTitle: Boolean = false
)

@Composable
internal fun NoteRow(
    note: NoteListItem,
    display: RowDisplay,
    shapes: ListItemShapes,
    actions: ListActions
) {
    val colors = MaterialTheme.colorScheme
    val toggle = { actions.onToggleSelected(note.localId) }
    SegmentedListItem(
        onClick = { if (display.selecting) toggle() else actions.onOpenNote(note.localId) },
        onLongClick = toggle,
        shapes = shapes,
        modifier = Modifier
            .heightIn(min = ROW_MIN_HEIGHT)
            .semantics(
                mergeDescendants = true,
                properties = noteSemantics(note, display.selected, actions)
            ),
        colors = ListItemDefaults.segmentedColors(
            containerColor = if (display.selected) colors.secondaryContainer else colors.groupedItem
        ),
        leadingContent = leadingContent(note, display),
        trailingContent = if (note.favorite && !display.selecting) {
            { FavoriteMark() }
        } else {
            null
        },
        supportingContent = { NoteRowDetails(note, display) }
    ) {
        Text(
            text = note.title.ifEmpty { stringResource(R.string.note_untitled) },
            style = if (display.largeTitle) {
                MaterialTheme.typography.titleLargeEmphasized
            } else {
                MaterialTheme.typography.titleMediumEmphasized
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Selection state and the favorite and delete actions, the same in every style. */
@Composable
internal fun noteSemantics(
    note: NoteListItem,
    isSelected: Boolean,
    actions: ListActions
): SemanticsPropertyReceiver.() -> Unit {
    val favoriteLabel =
        stringResource(if (note.favorite) R.string.note_unfavorite else R.string.note_favorite)
    val deleteLabel = stringResource(R.string.note_delete)
    return {
        selected = isSelected
        customActions = listOf(
            CustomAccessibilityAction(favoriteLabel) {
                actions.onToggleFavorite(note)
                true
            },
            CustomAccessibilityAction(deleteLabel) {
                actions.onDelete(note)
                true
            }
        )
    }
}

/** The checkbox while picking, else the folder's badge where notes of several folders mix. */
private fun leadingContent(note: NoteListItem, display: RowDisplay): (@Composable () -> Unit)? =
    when {
        display.selecting -> {
            { Checkbox(checked = display.selected, onCheckedChange = null) }
        }

        display.showFolder -> {
            { FolderBadge(note.category) }
        }

        else -> null
    }

@Composable
internal fun FavoriteMark(tint: Color = MaterialTheme.colorScheme.primary) {
    Icon(
        Icons.Default.Favorite,
        contentDescription = stringResource(R.string.note_is_favorite),
        modifier = Modifier.size(ICON_SIZE),
        tint = tint
    )
}

/** A one or two line preview, then the date and the folder when it is not obvious. */
@Composable
private fun NoteRowDetails(note: NoteListItem, display: RowDisplay) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = note.preview.ifEmpty { stringResource(R.string.note_no_preview) },
            style = MaterialTheme.typography.bodyMedium,
            color = muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = formatNoteDate(note, display.section),
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = muted
            )
            if (display.showFolder && note.category.isNotEmpty()) {
                Text(
                    text = note.category,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Time for notes of today, the short date otherwise, in the device's language and zone. */
@Composable
internal fun formatNoteDate(note: NoteListItem, section: NoteSection): String {
    val locale = LocalLocale.current.platformLocale
    val zone = ZoneId.systemDefault()
    return remember(note.modified, section == NoteSection.Today, locale, zone) {
        val style = if (section == NoteSection.Today) {
            DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        } else {
            DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
        }
        style.withLocale(locale).withZone(zone).format(note.modified)
    }
}
