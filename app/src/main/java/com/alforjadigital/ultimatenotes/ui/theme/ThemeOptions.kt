// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.theme

import com.alforjadigital.ultimatenotes.data.settings.ThemeMode
import com.alforjadigital.ultimatenotes.data.settings.UiStyle

/** What the user picks in Settings; the defaults follow the system. */
data class ThemeOptions(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val amoled: Boolean = false,
    val dynamicColor: Boolean = true,
    val style: UiStyle = UiStyle.SEGMENTED
)
