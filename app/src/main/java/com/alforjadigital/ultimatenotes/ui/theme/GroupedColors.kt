// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private const val LIGHT = 0.5f

private val ColorScheme.isLight: Boolean get() = background.luminance() > LIGHT

/** Behind grouped lists: a step darker than [groupedItem], or the plain background in the dark. */
val ColorScheme.groupedBackground: Color get() = if (isLight) surfaceContainer else surface

/** The rows of a grouped list, always lighter than [groupedBackground] (also in pure black). */
val ColorScheme.groupedItem: Color get() = if (isLight) surfaceContainerLowest else surfaceContainer
