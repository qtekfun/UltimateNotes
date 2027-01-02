package com.alforjadigital.ultimatenotes.ui.settings

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.alforjadigital.ultimatenotes.R

private const val SOURCE_URL = "https://github.com/alforjadigital/UltimateNotes"

/** Where the code of the app is. */
@Composable
internal fun SourceLink(modifier: Modifier = Modifier) {
    val browser = LocalUriHandler.current
    TextButton(
        // A phone may have no browser: then there is nothing to open.
        onClick = { runCatching { browser.openUri(SOURCE_URL) } },
        modifier = modifier
    ) { Text(stringResource(R.string.source_code)) }
}
