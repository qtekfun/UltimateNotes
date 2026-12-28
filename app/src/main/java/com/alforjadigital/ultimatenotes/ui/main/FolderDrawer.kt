// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.folder.FolderNode
import com.alforjadigital.ultimatenotes.domain.folder.FolderOverview
import com.alforjadigital.ultimatenotes.domain.folder.FolderSelection
import com.alforjadigital.ultimatenotes.ui.theme.FolderBadge
import com.alforjadigital.ultimatenotes.ui.theme.ShapeBadge
import com.alforjadigital.ultimatenotes.ui.theme.UltimateNotesTheme
import com.alforjadigital.ultimatenotes.ui.theme.groupedBackground
import com.alforjadigital.ultimatenotes.ui.theme.groupedItem

private val INDENT_PER_LEVEL = 16.dp
private val GROUP_GAP = 12.dp
private val SETTINGS_HEIGHT = 56.dp

/**
 * The folder drawer (SPEC §7): All, Favorites, No folder, the category tree with counts, and
 * Settings at the bottom.
 */
@Composable
fun FolderDrawer(
    folders: FolderOverview,
    selection: FolderSelection,
    onSelect: (FolderSelection) -> Unit,
    onOpenSettings: () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.groupedBackground) {
        Text(
            text = stringResource(R.string.folders_title),
            style = MaterialTheme.typography.headlineMediumEmphasized,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
        )
        FolderList(
            folders = folders,
            selection = selection,
            onSelect = onSelect,
            modifier = Modifier.weight(1f)
        )
        FilledTonalButton(
            onClick = onOpenSettings,
            modifier = Modifier.padding(16.dp).heightIn(min = SETTINGS_HEIGHT)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Text(
                stringResource(R.string.folders_settings),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/** Three groups of joined rows: everything, the two special lists, and the folder tree. */
@Composable
private fun FolderList(
    folders: FolderOverview,
    selection: FolderSelection,
    onSelect: (FolderSelection) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        item {
            FolderItem(
                folder = FolderRow(stringResource(R.string.folder_all), folders.total) {
                    ShapeBadge(painterResource(R.drawable.ic_notes))
                },
                selected = selection == FolderSelection.All,
                onClick = { onSelect(FolderSelection.All) },
                shapes = ListItemDefaults.segmentedShapes(0, 1)
            )
        }
        item {
            FolderItem(
                folder = FolderRow(stringResource(R.string.folder_favorites), folders.favorites) {
                    ShapeBadge(rememberVectorPainter(Icons.Default.Favorite))
                },
                selected = selection == FolderSelection.Favorites,
                onClick = { onSelect(FolderSelection.Favorites) },
                shapes = ListItemDefaults.segmentedShapes(0, 2),
                modifier = Modifier.padding(top = GROUP_GAP)
            )
        }
        item {
            FolderItem(
                folder = FolderRow(stringResource(R.string.folder_none), folders.noFolder) {
                    FolderBadge("")
                },
                selected = selection == FolderSelection.NoFolder,
                onClick = { onSelect(FolderSelection.NoFolder) },
                shapes = ListItemDefaults.segmentedShapes(1, 2),
                modifier = Modifier.padding(bottom = GROUP_GAP)
            )
        }
        itemsIndexed(folders.folders, key = { _, node -> node.path }) { index, node ->
            FolderItem(
                folder = FolderRow(node.name, node.noteCount) { FolderBadge(node.path) },
                selected = selection == FolderSelection.Folder(node.path),
                onClick = { onSelect(FolderSelection.Folder(node.path)) },
                shapes = ListItemDefaults.segmentedShapes(index, folders.folders.size),
                modifier = Modifier.padding(start = INDENT_PER_LEVEL * node.depth)
            )
        }
    }
}

/** What a row of the drawer says. */
private class FolderRow(val label: String, val count: Int, val badge: @Composable () -> Unit)

@Composable
private fun FolderItem(
    folder: FolderRow,
    selected: Boolean,
    onClick: () -> Unit,
    shapes: ListItemShapes,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = shapes.copy(selectedShape = CircleShape),
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(
            containerColor = colors.groupedItem,
            selectedContainerColor = colors.primary,
            selectedContentColor = colors.onPrimary,
            selectedTrailingContentColor = colors.onPrimary
        ),
        leadingContent = folder.badge,
        trailingContent = {
            Text(folder.count.toString(), style = MaterialTheme.typography.labelLargeEmphasized)
        }
    ) {
        Text(
            folder.label,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
@Suppress("MagicNumber")
private fun FolderDrawerPreview() {
    UltimateNotesTheme {
        FolderDrawer(
            folders = FolderOverview(
                total = 9,
                favorites = 2,
                noFolder = 3,
                folders = listOf(
                    FolderNode("Home", 0, 2),
                    FolderNode("Work", 0, 4),
                    FolderNode("Work/Clients", 1, 4)
                )
            ),
            selection = FolderSelection.Folder("Work"),
            onSelect = {},
            onOpenSettings = {}
        )
    }
}
