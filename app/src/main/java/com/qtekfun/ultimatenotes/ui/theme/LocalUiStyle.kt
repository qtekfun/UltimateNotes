// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatenotes.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.qtekfun.ultimatenotes.data.settings.UiStyle

/** The style picked in Settings; [UltimateNotesTheme] provides it. */
val LocalUiStyle = staticCompositionLocalOf { UiStyle.SEGMENTED }
