// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.domain.checklist

/** How many of the checklist items of a note are ticked; [total] is never 0. */
data class TaskProgress(val done: Int, val total: Int)
