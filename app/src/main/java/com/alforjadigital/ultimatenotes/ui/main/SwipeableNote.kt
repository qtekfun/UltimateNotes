// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import kotlinx.coroutines.launch

/** Swipe right to favorite, left to delete; off while [enabled] is false (picking notes). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SwipeableNote(
    note: NoteListItem,
    actions: ListActions,
    enabled: Boolean,
    shape: Shape,
    content: @Composable () -> Unit
) {
    val dismiss = rememberSwipeToDismissBoxState()
    val scope = rememberCoroutineScope()
    SwipeToDismissBox(
        state = dismiss,
        enableDismissFromStartToEnd = enabled,
        enableDismissFromEndToStart = enabled,
        backgroundContent = {
            SwipeBackground(dismiss.dismissDirection, note.favorite, shape)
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
        content()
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
