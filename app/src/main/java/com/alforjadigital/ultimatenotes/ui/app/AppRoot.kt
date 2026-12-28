// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.ui.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatenotes.domain.widget.LaunchRequest
import com.alforjadigital.ultimatenotes.ui.editor.EditorScreen
import com.alforjadigital.ultimatenotes.ui.editor.NEW_NOTE_ID
import com.alforjadigital.ultimatenotes.ui.localnet.LocalNetwork
import com.alforjadigital.ultimatenotes.ui.localnet.LocalNetworkAccess
import com.alforjadigital.ultimatenotes.ui.login.LoginScreen
import com.alforjadigital.ultimatenotes.ui.login.LoginViewModel
import com.alforjadigital.ultimatenotes.ui.main.MainScreen
import com.alforjadigital.ultimatenotes.ui.main.MainViewModel
import com.alforjadigital.ultimatenotes.ui.settings.SettingsScreen
import com.alforjadigital.ultimatenotes.ui.theme.UltimateNotesTheme

/** Themed app root: startup routing between login, the main screen and settings. */
@Composable
fun AppRoot(
    launchRequest: LaunchRequest? = null,
    onLaunchHandled: () -> Unit = {},
    viewModel: AppViewModel = viewModel()
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    // Reset when the account changes (login <-> signed in), but not while the session is still
    // being read: after process death `destination` starts at LOADING, and keying on it would
    // throw away the saved editor and settings state.
    val signedOut = destination == AppDestination.LOGIN
    var inSettings by rememberSaveable(signedOut) { mutableStateOf(false) }
    var openNote by rememberSaveable(signedOut) { mutableStateOf<Long?>(null) }
    var newNoteCategory by rememberSaveable(signedOut) { mutableStateOf("") }
    // A widget tap: once signed in, go to that note (or a new one) and forget the request.
    LaunchedEffect(launchRequest, destination) {
        if (launchRequest != null && destination == AppDestination.MAIN) {
            inSettings = false
            when (launchRequest) {
                is LaunchRequest.OpenNote -> openNote = launchRequest.localId

                LaunchRequest.NewNote -> {
                    newNoteCategory = ""
                    openNote = NEW_NOTE_ID
                }
            }
            onLaunchHandled()
        } else if (launchRequest != null && destination == AppDestination.LOGIN) {
            onLaunchHandled()
        }
    }
    UltimateNotesTheme(theme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (destination) {
                // The session is read in a blink; a blank themed screen avoids a login flash.
                AppDestination.LOADING -> Box(Modifier.fillMaxSize())

                AppDestination.LOGIN -> LoginScreen()

                AppDestination.MAIN -> if (inSettings) {
                    BackHandler { inSettings = false }
                    SettingsScreen(onBack = { inSettings = false })
                } else {
                    // Shared with the list, so a note deleted from the editor gets the list's undo.
                    val main: MainViewModel = viewModel()
                    val note = openNote
                    if (note != null) {
                        EditorScreen(
                            noteId = note,
                            newNoteCategory = newNoteCategory,
                            onClose = { openNote = null },
                            onDeleted = main::delete
                        )
                    } else {
                        MainScreen(
                            onOpenSettings = { inSettings = true },
                            onOpenNote = { openNote = it },
                            onNewNote = { category ->
                                newNoteCategory = category
                                openNote = NEW_NOTE_ID
                            },
                            viewModel = main
                        )
                    }
                }
            }
            LocalNetworkCheck(destination, viewModel)
        }
    }
}

/**
 * Asks for the local network permission when the server is on the local network (Android 17
 * blocks it otherwise): the account's server, or, while signing in, the one being polled.
 */
@Composable
private fun LocalNetworkCheck(
    destination: AppDestination,
    app: AppViewModel,
    login: LoginViewModel = viewModel()
) {
    val accountHost by app.serverHost.collectAsStateWithLifecycle()
    val loginState by login.state.collectAsStateWithLifecycle()
    val host = when (destination) {
        AppDestination.LOADING -> null
        AppDestination.MAIN -> accountHost
        AppDestination.LOGIN -> loginState.step?.let { LocalNetwork.hostOf(loginState.server) }
    }
    LocalNetworkAccess(viewModel(), host)
}
