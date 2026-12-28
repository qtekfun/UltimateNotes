// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Every role is set: the ones left out would fall back to Material's purple. */
internal val LightColors = lightColorScheme(
    primary = Blue40,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7E3FF),
    onPrimaryContainer = Color(0xFF001B3E),
    inversePrimary = Blue80,
    secondary = Color(0xFF565E71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDAE2F9),
    onSecondaryContainer = Color(0xFF131C2B),
    tertiary = Orange40,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC6),
    onTertiaryContainer = Color(0xFF321200),
    error = Red40,
    background = Color(0xFFF9F9FF),
    onBackground = Color(0xFF191B22),
    surface = Color(0xFFF9F9FF),
    onSurface = Color(0xFF191B22),
    surfaceVariant = Color(0xFFDEE2F2),
    onSurfaceVariant = Color(0xFF424753),
    surfaceTint = Blue40,
    inverseSurface = Color(0xFF2E3037),
    inverseOnSurface = Color(0xFFEFF0FA),
    outline = Color(0xFF727784),
    outlineVariant = Color(0xFFC2C6D5),
    surfaceDim = Color(0xFFD8D9E3),
    surfaceBright = Color(0xFFF9F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FD),
    surfaceContainer = Color(0xFFECEDF7),
    surfaceContainerHigh = Color(0xFFE7E8F1),
    surfaceContainerHighest = Color(0xFFE1E2EB)
)

/** The dark counterpart of [LightColors]. */
internal val DarkColors = darkColorScheme(
    primary = Blue80,
    onPrimary = Color(0xFF00315F),
    primaryContainer = Color(0xFF00468A),
    onPrimaryContainer = Color(0xFFD7E3FF),
    inversePrimary = Blue40,
    secondary = Color(0xFFBEC6DC),
    onSecondary = Color(0xFF283041),
    secondaryContainer = Color(0xFF3E4759),
    onSecondaryContainer = Color(0xFFDAE2F9),
    tertiary = Orange80,
    onTertiary = Color(0xFF522300),
    tertiaryContainer = Color(0xFF753400),
    onTertiaryContainer = Color(0xFFFFDCC6),
    error = Red80,
    background = Color(0xFF11131A),
    onBackground = Color(0xFFE1E2EB),
    surface = Color(0xFF11131A),
    onSurface = Color(0xFFE1E2EB),
    surfaceVariant = Color(0xFF424753),
    onSurfaceVariant = Color(0xFFC2C6D5),
    surfaceTint = Blue80,
    inverseSurface = Color(0xFFE1E2EB),
    inverseOnSurface = Color(0xFF2E3037),
    outline = Color(0xFF8C909F),
    outlineVariant = Color(0xFF424753),
    surfaceDim = Color(0xFF11131A),
    surfaceBright = Color(0xFF373940),
    surfaceContainerLowest = Color(0xFF0B0E14),
    surfaceContainerLow = Color(0xFF191B22),
    surfaceContainer = Color(0xFF1D2026),
    surfaceContainerHigh = Color(0xFF272A31),
    surfaceContainerHighest = Color(0xFF32353C)
)
