// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatenotes.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qtekfun.ultimatenotes.R
import com.qtekfun.ultimatenotes.domain.folder.FolderLook

private val BADGE_SIZE = 40.dp
private const val ICON_FRACTION = 0.5f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val FOLDER_SHAPES = listOf(
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Flower,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.Sunny,
    MaterialShapes.Cookie4Sided
)

/** The badge of a folder, in the shape and color of its [FolderLook]; a plain one for none. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FolderBadge(category: String, modifier: Modifier = Modifier, size: Dp = BADGE_SIZE) {
    if (category.isEmpty()) {
        ShapeBadge(painterResource(R.drawable.ic_notes), modifier, size = size)
        return
    }
    val look = FolderLook.of(category)
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (look.tone) {
        0 -> colors.primaryContainer to colors.onPrimaryContainer
        1 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    ShapeBadge(
        painterResource(R.drawable.ic_folder),
        modifier,
        shape = FOLDER_SHAPES[look.shape].toShape(),
        container = container,
        content = content,
        size = size
    )
}

/** An icon on a shape. Decorative: the text beside it says the same. */
@Composable
fun ShapeBadge(
    icon: Painter,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    content: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = BADGE_SIZE
) {
    Box(modifier.size(size).background(container, shape), contentAlignment = Alignment.Center) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(size * ICON_FRACTION),
            tint = content
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FolderBadgePreview() {
    UltimateNotesTheme { FolderBadge("Work") }
}
