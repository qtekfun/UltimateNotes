// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.folder.FolderSelection
import com.alforjadigital.ultimatenotes.domain.list.NoteSection
import com.alforjadigital.ultimatenotes.ui.theme.groupedBackground
import java.time.format.DateTimeFormatter

internal fun NoteSection.key(): String = when (this) {
    is NoteSection.Month -> "month-$month"
    else -> this::class.simpleName.orEmpty()
}

/** What to say when nothing is listed; [swipe] is whether the style has swipe gestures. */
@Composable
internal fun EmptyState(selection: FolderSelection, swipe: Boolean = true) {
    val favoritesHint =
        if (swipe) R.string.list_empty_favorites_hint else R.string.list_empty_favorites_hint_hold
    val (title, hint) = when (selection) {
        FolderSelection.Favorites ->
            R.string.list_empty_favorites to favoritesHint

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
internal fun SectionHeader(section: NoteSection) {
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
internal fun sectionTitle(section: NoteSection): String = when (section) {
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
