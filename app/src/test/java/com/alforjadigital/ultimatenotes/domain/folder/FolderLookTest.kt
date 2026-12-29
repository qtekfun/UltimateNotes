// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.domain.folder

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FolderLookTest {
    @Test
    fun `a subfolder looks like its top folder`() {
        assertEquals(FolderLook.of("Recetas"), FolderLook.of("Recetas/Postres/Tartas"))
    }

    @Test
    fun `the look of a name never changes`() {
        // Pinned on purpose: a new formula would repaint everyone's folders.
        assertEquals(FolderLook(shape = 5, tone = 0), FolderLook.of("Work"))
    }

    @Test
    fun `every look is within range, and all of them are used`() {
        val looks = (1..500).map { FolderLook.of("Folder $it") }

        assertTrue(looks.all { it.shape in 0 until FolderLook.SHAPES })
        assertTrue(looks.all { it.tone in 0 until FolderLook.TONES })
        assertEquals(FolderLook.SHAPES * FolderLook.TONES, looks.toSet().size)
    }
}
