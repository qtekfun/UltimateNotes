// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.editor

import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatenotes.R
import com.alforjadigital.ultimatenotes.domain.markdown.BlockKind
import com.alforjadigital.ultimatenotes.domain.markdown.FormatAction
import com.alforjadigital.ultimatenotes.domain.markdown.InlineStyle
import com.alforjadigital.ultimatenotes.ui.theme.UltimateNotesTheme

/** One button of the bar, named by [description]; [Letter] and [Symbol] say how it is drawn. */
private sealed interface FormatButton {
    val description: Int
    val action: FormatAction

    /** A letter drawn in the style it applies. */
    class Letter(
        val label: String,
        val style: TextStyle,
        override val description: Int,
        override val action: FormatAction
    ) : FormatButton

    class Symbol(
        @param:DrawableRes val icon: Int,
        override val description: Int,
        override val action: FormatAction
    ) : FormatButton
}

private val BUTTONS = listOf(
    FormatButton.Letter(
        "B",
        TextStyle(fontWeight = FontWeight.Bold),
        R.string.format_bold,
        FormatAction.Inline(InlineStyle.Bold)
    ),
    FormatButton.Letter(
        "I",
        TextStyle(fontStyle = FontStyle.Italic),
        R.string.format_italic,
        FormatAction.Inline(InlineStyle.Italic)
    ),
    FormatButton.Letter(
        "S",
        TextStyle(textDecoration = TextDecoration.LineThrough),
        R.string.format_strike,
        FormatAction.Inline(InlineStyle.Strike)
    ),
    FormatButton.Letter(
        "H",
        TextStyle(fontWeight = FontWeight.Bold),
        R.string.format_heading,
        FormatAction.Heading
    ),
    FormatButton.Symbol(
        R.drawable.ic_format_bulleted,
        R.string.format_bullet,
        FormatAction.Block(BlockKind.Bullet)
    ),
    FormatButton.Symbol(
        R.drawable.ic_format_numbered,
        R.string.format_numbered,
        FormatAction.Block(BlockKind.Numbered)
    ),
    FormatButton.Symbol(
        R.drawable.ic_format_checklist,
        R.string.format_checklist,
        FormatAction.Block(BlockKind.Checklist)
    ),
    FormatButton.Symbol(
        R.drawable.ic_format_quote,
        R.string.format_quote,
        FormatAction.Block(BlockKind.Quote)
    ),
    FormatButton.Symbol(R.drawable.ic_format_link, R.string.format_link, FormatAction.Link),
    FormatButton.Symbol(
        R.drawable.ic_format_code,
        R.string.format_code,
        FormatAction.Inline(InlineStyle.Code)
    )
)

/**
 * The floating formatting bar above the keyboard: 48 dp touch targets in a row that scrolls
 * sideways when the screen (or the font) is too big for all of them. Each button has a spoken
 * description.
 */
@Composable
fun FormattingBar(
    onAction: (FormatAction) -> Unit,
    modifier: Modifier = Modifier,
    onOpenLink: (() -> Unit)? = null
) {
    val description = stringResource(R.string.format_toolbar)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier.semantics { contentDescription = description },
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()
        ) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenLink != null) OpenLinkButton(onOpenLink)
                BUTTONS.forEach { button -> FormatIconButton(button) { onAction(button.action) } }
            }
        }
    }
}

@Composable
private fun OpenLinkButton(onClick: () -> Unit) {
    val description = stringResource(R.string.format_open_link)
    Button(
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = description }
    ) { Text(description) }
}

@Composable
private fun FormatIconButton(button: FormatButton, onClick: () -> Unit) {
    val description = stringResource(button.description)
    IconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        modifier = Modifier.semantics { contentDescription = description }
    ) {
        when (button) {
            is FormatButton.Letter -> Text(
                button.label,
                style = MaterialTheme.typography.titleMedium.merge(button.style)
            )

            is FormatButton.Symbol -> Icon(painterResource(button.icon), contentDescription = null)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormattingBarPreview() {
    UltimateNotesTheme { FormattingBar(onAction = {}) }
}

@Preview(showBackground = true)
@Composable
private fun FormattingBarOpenLinkPreview() {
    UltimateNotesTheme { FormattingBar(onAction = {}, onOpenLink = {}) }
}
