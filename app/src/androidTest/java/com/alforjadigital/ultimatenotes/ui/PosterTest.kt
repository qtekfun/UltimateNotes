// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui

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
import com.alforjadigital.ultimatenotes.domain.list.NoteSortOrder
import com.alforjadigital.ultimatenotes.ui.main.ListActions
import com.alforjadigital.ultimatenotes.ui.main.MainContent
import com.alforjadigital.ultimatenotes.ui.main.MainUiState
import com.alforjadigital.ultimatenotes.ui.theme.ThemeOptions
import com.alforjadigital.ultimatenotes.ui.theme.UltimateNotesTheme
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Compiled by `check`, run on a device: the Poster style's cards and bottom toolbar. */
class PosterTest {
    @get:Rule
    val compose = createComposeRule()

    private val plan = NoteListItem(
        1,
        "Plan",
        "first steps",
        "Work",
        true,
        Instant.now(),
        TaskProgress(1, 3)
    )
    private val shopping = NoteListItem(2, "Shopping", "milk eggs", "", false, Instant.now())

    private val state = MainUiState(
        selection = FolderSelection.All,
        groups = listOf(
            NoteGroup(NoteSection.Pinned, listOf(plan)),
            NoteGroup(NoteSection.Today, listOf(shopping))
        ),
        loaded = true
    )

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun text(id: Int) = context.getString(id)

    private fun show(actions: ListActions = ListActions(), onSearch: () -> Unit = {}) =
        compose.setContent {
            UltimateNotesTheme(ThemeOptions(style = UiStyle.POSTER)) {
                MainContent(state, {}, {}, {}, actions = actions, onSearch = onSearch)
            }
        }

    @Test
    fun thePinnedCardShowsItsProgressAndOpensOnTap() {
        var opened = 0L
        show(ListActions(onOpenNote = { opened = it }))
        val progress =
            context.resources.getQuantityString(R.plurals.task_progress_spoken, 3, 1, 3)

        compose.onNodeWithContentDescription(progress, substring = true).assertIsDisplayed()
        compose.onNodeWithText("Plan").performClick()

        assertEquals(1L, opened)
    }

    @Test
    fun longPressOnACardStartsSelection() {
        var picked = 0L
        show(ListActions(onToggleSelected = { picked = it }))

        compose.onNodeWithText("Plan").performTouchInput { longClick() }

        assertEquals(1L, picked)
    }

    @Test
    fun theToolbarOpensTheFolders() {
        show()

        compose.onNodeWithContentDescription(text(R.string.folders_open)).performClick()

        compose.onNodeWithText(text(R.string.folders_title)).assertIsDisplayed()
    }

    @Test
    fun theToolbarSearches() {
        var searched = false
        show(onSearch = { searched = true })

        compose.onNodeWithContentDescription(text(R.string.search_field)).performClick()

        assertEquals(true, searched)
    }

    @Test
    fun theToolbarChangesTheSortOrder() {
        var picked: NoteSortOrder? = null
        show(ListActions(onSortOrder = { picked = it }))

        compose.onNodeWithContentDescription(text(R.string.list_sort_by)).performClick()
        compose.onNodeWithText(text(R.string.sort_title)).performClick()

        assertEquals(NoteSortOrder.TITLE, picked)
    }
}
