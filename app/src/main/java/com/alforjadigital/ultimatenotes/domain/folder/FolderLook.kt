// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.domain.folder

/**
 * How a folder is told apart at a glance: a [shape] and a [tone], both plain indices the UI maps
 * to its own. The server stores no icon or color for a folder, so they are worked out from its
 * name: always the same for the same name, on every device, with nothing to save.
 */
data class FolderLook(val shape: Int, val tone: Int) {
    companion object {
        const val SHAPES = 6
        const val TONES = 3

        /** The look of [category]; subfolders share the one of their top folder. */
        fun of(category: String): FolderLook {
            val hash = Math.floorMod(category.substringBefore('/').hashCode(), SHAPES * TONES)
            return FolderLook(shape = hash % SHAPES, tone = hash / SHAPES)
        }
    }
}
