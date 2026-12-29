<!--
SPDX-FileCopyrightText: 2026 UltimateNotes contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Changelog

All notable changes are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions follow [Semantic Versioning](https://semver.org).

## [Unreleased]

## [0.1.0-rc.10] - 2026-12-29

### Changed
- New package name: `com.alforjadigital.ultimatenotes`. Android sees a new app: it installs next to the old one and does not take its data.

## [0.1.0-rc.9] - 2026-12-27

### Security
- The app only opens a secure web page when you sign in to Nextcloud, whatever the server asks for.
- The app password is sent only to the exact address of your server, port included.

## [0.1.0-rc.8] - 2026-12-26

### Changed
- The name under the icon follows the phone's language: Notas in Spanish.

## [0.1.0-rc.7] - 2026-12-26

### Changed
- The icon on the home screen now says Notes. The app keeps its full name, UltimateNotes, in the system settings and inside the app.

## [0.1.0-rc.6] - 2026-12-25

### Changed
- New app icon: a yellow sticky note with a scribble. The sync notification now shows it in one color instead of a plain shape.

### Fixed
- Building the same source twice now always gives the same release APK. This is why 0.1.0-rc.5 was tagged but never published.

## [0.1.0-rc.4] - 2026-12-24

A new look, in three styles to choose from.

### Added
- A second style, Mosaic: notes as cards in two or more columns, in the color of their folder and with the progress of their checklists. Pick it in Settings › Appearance › Style; it is kept in the encrypted backup too.
- A third style, Poster: the folder name in very large type, pinned notes as a row of big cards, and menu, search and sort in a bar at the bottom.

### Changed
- New look, based on Material 3 Expressive: notes and folders in joined rows, a badge with its own shape and color for each folder, a floating formatting bar with icons, larger titles and springier motion. In this style, Segmented, everything stays where it was.
- With wallpaper colors turned off, the app is blue throughout instead of blue on Material's purple.

## [0.1.0-rc.3] - 2026-10-20

Sync right away once the local network is allowed.

### Fixed
- After you allowed local network access, or after a run of failed syncs, opening the app or pulling to refresh could do nothing for a long while (up to hours), because the app waited for the retry delay of the failed syncs. Now it syncs at once.

## [0.1.0-rc.2] - 2026-10-19

Reach a server on your local network on Android 17.

### Fixed
- On Android 17 the app could not reach a server on your local network (for example a home server reached through split DNS), and every sync timed out. Now, only when your server is on the local network, the app explains why it needs the "Nearby devices" permission and asks for it.

## [0.1.0-rc.1] - 2026-10-04

First release candidate. A pre-release: not offered on F-Droid.

### Added

- Sign in with Nextcloud's Login Flow v2; the app password is encrypted with the Android Keystore.
- Offline-first sync with Nextcloud Notes (API v1): local database, operation queue with retries and backoff, ETags, periodic sync and pull to refresh. Conflicts never lose text: when both devices change the text (or title) of a note, the other version is kept as a copy; changes to different fields (text, title, folder, favorite) are merged without a copy.
- Open links from the editor: an "Open link" button in the formatting bar when the caret is in a link, and a tap opens links in read-only notes. Only `https`, `http`, `mailto` and `tel` links are opened.
- Notes list grouped by date with previews, favorites on top, folders and subfolders.
- WYSIWYG Markdown editor with a separate title field, formatting bar, autosave, undo and redo; unsupported syntax is kept untouched.
- Interactive checklists.
- Offline full-text search over titles and bodies.
- Home screen widget with recent and favorite notes.
- Biometric lock.
- Export a note as Markdown or PDF.
- Encrypted backup and restore of settings and account.
- Settings: theme (light, dark, pure black, dynamic colors), sort order, sync interval and network, language.
- English and Spanish.
- E2E tests against a real Nextcloud in Docker (`./gradlew e2eTest`) and an optional CI workflow.
- F-Droid metadata: fastlane texts and changelogs in English and Spanish, and the recipe for fdroiddata.
- Project scaffold: Kotlin, Jetpack Compose, Material 3, Hilt, detekt, ktlint, Kover, Android Lint and a CI that uploads the debug APK.
