// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.data.settings.UiStyle

/** The visual style choice of the Appearance section. */
@Composable
internal fun StylePicker(selected: UiStyle, onStyle: (UiStyle) -> Unit) {
    Text(
        text = stringResource(R.string.settings_style),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
    Column(Modifier.selectableGroup()) {
        UiStyle.entries.forEach { style ->
            OptionRow(
                label = when (style) {
                    UiStyle.SEGMENTED -> R.string.style_segmented
                    UiStyle.MOSAIC -> R.string.style_mosaic
                    UiStyle.POSTER -> R.string.style_poster
                },
                selected = selected == style,
                onClick = { onStyle(style) }
            )
        }
    }
}
