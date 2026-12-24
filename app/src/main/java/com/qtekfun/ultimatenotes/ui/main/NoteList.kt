// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatenotes.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.qtekfun.ultimatenotes.R
import com.qtekfun.ultimatenotes.domain.folder.FolderSelection
import com.qtekfun.ultimatenotes.domain.list.NoteListItem
import com.qtekfun.ultimatenotes.domain.list.NoteSection
import com.qtekfun.ultimatenotes.ui.theme.groupedBackground
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

private val LIST_MARGIN = 16.dp

/** The note list: dated sections of joined rows, pull to refresh, swipe and multi-select. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
            val showFolder = state.selection == FolderSelection.All ||
                state.selection == FolderSelection.Favorites
            state.groups.forEach { group ->
                stickyHeader(key = group.section.key()) { SectionHeader(group.section) }
                itemsIndexed(group.notes, key = { _, note -> note.localId }) { index, note ->
                    SwipeableNoteRow(
                        note = note,
                        display = RowDisplay(
                            section = group.section,
                            index = index,
                            count = group.notes.size,
                            showFolder = showFolder,
                            selecting = state.selecting,
                            selected = note.localId in state.selectedIds
                        ),
                        actions = actions
                    )
                }
            }
        }
    }
}

private fun NoteSection.key(): String = when (this) {
    is NoteSection.Month -> "month-$month"
    else -> this::class.simpleName.orEmpty()
}

@Composable
private fun EmptyState(selection: FolderSelection) {
    val (title, hint) = when (selection) {
        FolderSelection.Favorites ->
            R.string.list_empty_favorites to R.string.list_empty_favorites_hint

        FolderSelection.All, FolderSelection.NoFolder ->
            R.string.main_empty to R.string.list_empty_hint

        is FolderSelection.Folder -> R.string.list_empty_folder to R.string.list_empty_hint
    }
    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            stringResource(hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeader(section: NoteSection) {
    Text(
        text = sectionTitle(section),
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.groupedBackground)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            .semantics { heading() }
    )
}

@Composable
private fun sectionTitle(section: NoteSection): String = when (section) {
    NoteSection.Pinned -> stringResource(R.string.section_pinned)

    NoteSection.Today -> stringResource(R.string.section_today)

    NoteSection.Yesterday -> stringResource(R.string.section_yesterday)

    NoteSection.Previous7Days -> stringResource(R.string.section_previous_7_days)

    NoteSection.Previous30Days -> stringResource(R.string.section_previous_30_days)

    NoteSection.Alphabetical -> stringResource(R.string.section_notes)

    is NoteSection.Month -> {
        val locale = LocalLocale.current.platformLocale
        val pattern = if (section.includesYear) "LLLL yyyy" else "LLLL"
        remember(section, locale) {
            DateTimeFormatter.ofPattern(pattern, locale).format(section.month)
                .replaceFirstChar { it.titlecase(locale) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableNoteRow(note: NoteListItem, display: RowDisplay, actions: ListActions) {
    val dismiss = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    val shapes = ListItemDefaults.segmentedShapes(display.index, display.count)
    SwipeToDismissBox(
        state = dismiss,
        enableDismissFromStartToEnd = !display.selecting,
        enableDismissFromEndToStart = !display.selecting,
        backgroundContent = {
            SwipeBackground(dismiss.dismissDirection, note.favorite, shapes.shape)
        },
        onDismiss = { direction ->
            when (direction) {
                // Favoriting snaps the row back; deleting lets it leave (it is hidden next).
                SwipeToDismissBoxValue.StartToEnd -> {
                    actions.onToggleFavorite(note)
                    scope.launch { dismiss.reset() }
                }

                SwipeToDismissBoxValue.EndToStart -> actions.onDelete(note)

                SwipeToDismissBoxValue.Settled -> Unit
            }
        }
    ) {
        NoteRow(note, display, shapes, actions)
    }
}

@Composable
private fun SwipeBackground(direction: SwipeToDismissBoxValue, favorite: Boolean, shape: Shape) {
    val delete = direction == SwipeToDismissBoxValue.EndToStart
    val color = when (direction) {
        SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
        SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
        SwipeToDismissBoxValue.Settled -> Color.Transparent
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(color, shape)
            .padding(horizontal = 24.dp),
        contentAlignment = if (delete) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        if (direction != SwipeToDismissBoxValue.Settled) {
            Icon(
                imageVector = when {
                    delete -> Icons.Default.Delete
                    favorite -> Icons.Default.FavoriteBorder
                    else -> Icons.Default.Favorite
                },
                contentDescription = null
            )
        }
    }
}
