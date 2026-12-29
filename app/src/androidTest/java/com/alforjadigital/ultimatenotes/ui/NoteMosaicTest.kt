// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.platform.app.InstrumentationRegistry
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.data.settings.UiStyle
import com.alforjadigital.ultimatenotes.domain.checklist.TaskProgress
import com.alforjadigital.ultimatenotes.domain.folder.FolderSelection
import com.alforjadigital.ultimatenotes.domain.list.NoteGroup
import com.alforjadigital.ultimatenotes.domain.list.NoteListItem
import com.alforjadigital.ultimatenotes.domain.list.NoteSection
import com.alforjadigital.ultimatenotes.ui.main.ListActions
import com.alforjadigital.ultimatenotes.ui.main.MainContent
import com.alforjadigital.ultimatenotes.ui.main.MainUiState
import com.alforjadigital.ultimatenotes.ui.theme.ThemeOptions
import com.alforjadigital.ultimatenotes.ui.theme.UltimateNotesTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Compiled by `check`, run on a device: cards, long press, checklist progress and actions. */
class NoteMosaicTest {
    @get:Rule
    val compose = createComposeRule()

    private val shopping = NoteListItem(
        localId = 2,
        title = "Shopping",
        preview = "milk eggs",
        category = "",
        favorite = false,
        modified = Instant.now(),
        tasks = TaskProgress(done = 1, total = 3)
    )

    private val state = MainUiState(
        selection = FolderSelection.All,
        groups = listOf(NoteGroup(NoteSection.Today, listOf(shopping))),
        loaded = true
    )

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun show(actions: ListActions = ListActions()) = compose.setContent {
        UltimateNotesTheme(ThemeOptions(style = UiStyle.MOSAIC)) {
            MainContent(state, {}, {}, {}, actions = actions)
        }
    }

    @Test
    fun aCardIsShownAndOpensOnTap() {
        var opened = 0L
        show(ListActions(onOpenNote = { opened = it }))

        compose.onNodeWithText("Shopping").assertIsDisplayed()
        compose.onNodeWithText("Shopping").performClick()

        assertEquals(2L, opened)
    }

    @Test
    fun longPressStartsSelection() {
        var picked = 0L
        show(ListActions(onToggleSelected = { picked = it }))

        compose.onNodeWithText("Shopping").performTouchInput { longClick() }

        assertEquals(2L, picked)
    }

    @Test
    fun checklistProgressIsShown() {
        show()

        val spoken =
            context.resources.getQuantityString(R.plurals.task_progress_spoken, 3, 1, 3)
        compose.onNodeWithContentDescription(spoken).assertIsDisplayed()
    }

    @Test
    fun theFavoriteCustomActionMarksTheNote() {
        var favorite: NoteListItem? = null
        show(ListActions(onToggleFavorite = { favorite = it }))

        val label = context.getString(R.string.note_favorite)
        val actions = compose.onNodeWithText("Shopping")
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        compose.runOnUiThread { actions.first { it.label == label }.action() }

        assertEquals(shopping, favorite)
    }
}
