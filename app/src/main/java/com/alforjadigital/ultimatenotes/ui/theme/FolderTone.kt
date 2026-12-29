// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.alforjadigital.ultimatenotes.domain.folder.FolderLook

/** The colors of a folder: [content] is readable on [container], and the other way round. */
data class FolderTone(val container: Color, val content: Color)

/** The colors of [category] in this scheme; neutral ones for a note without a folder. */
fun ColorScheme.folderTone(category: String): FolderTone = when {
    category.isEmpty() -> FolderTone(surfaceContainerHighest, onSurface)

    else -> when (FolderLook.of(category).tone) {
        0 -> FolderTone(primaryContainer, onPrimaryContainer)
        1 -> FolderTone(secondaryContainer, onSecondaryContainer)
        else -> FolderTone(tertiaryContainer, onTertiaryContainer)
    }
}
