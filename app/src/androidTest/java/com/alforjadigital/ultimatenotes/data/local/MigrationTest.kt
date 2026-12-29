// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Runs on a device (`connectedDebugAndroidTest`); `check` only compiles it. The exported schemas in
 * app/schemas are packaged as test assets. Every new database version must add a test that creates
 * the previous version, inserts a note, migrates and checks the note survived.
 */
class MigrationTest {
    // The file survives the run (the helper does not delete it), so a second run on the same
    // device found it and refused to create the schema: start from nothing, and leave nothing.
    private val file = InstrumentationRegistry.getInstrumentation().targetContext
        .getDatabasePath("migration-test.db")

    @Before
    @After
    fun deleteTheDatabaseFiles() {
        listOf("", "-wal", "-shm", "-journal").forEach { File(file.path + it).delete() }
    }

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = InstrumentationRegistry.getInstrumentation(),
        file = file,
        driver = BundledSQLiteDriver(),
        databaseClass = UltimateNotesDatabase::class
    )

    @Test
    fun latestSchemaIsCreatedAndValidatedAgainstTheEntities() = runBlocking {
        helper.createDatabase(UltimateNotesDatabase.VERSION).close()

        helper.runMigrationsAndValidate(
            UltimateNotesDatabase.VERSION,
            UltimateNotesDatabase.MIGRATIONS.toList()
        ).use { connection ->
            val count = connection.prepare("SELECT COUNT(*) FROM note").use {
                it.step()
                it.getLong(0)
            }
            assertEquals(0L, count)
        }
    }

    @Test
    fun version1To2KeepsTheNotesAndMakesSearchIgnoreAccents() = runBlocking {
        helper.createDatabase(1).use { connection ->
            connection.execSQL(
                "INSERT INTO note(etag, readonly, modified, title, category, content, favorite, " +
                    "syncState) VALUES ('', 0, 0, 'Café', '', 'solo', 0, 'SYNCED')"
            )
        }

        helper.runMigrationsAndValidate(2, UltimateNotesDatabase.MIGRATIONS.toList()).use {
            val notes = it.prepare("SELECT COUNT(*) FROM note").use { statement ->
                statement.step()
                statement.getLong(0)
            }
            val found = it.prepare("SELECT COUNT(*) FROM note_fts WHERE note_fts MATCH 'cafe'")
                .use { statement ->
                    statement.step()
                    statement.getLong(0)
                }
            assertEquals(1L, notes)
            assertEquals(1L, found)
        }
    }

    @Test
    fun version2To3SeedsTheMergeBaseOfSyncedNotesOnly() = runBlocking {
        helper.createDatabase(2).use { connection ->
            connection.execSQL(
                "INSERT INTO note(etag, readonly, modified, title, category, content, favorite, " +
                    "syncState, lastSyncedEtag) VALUES ('e', 0, 0, 'Synced', 'Work', 'text', 1, " +
                    "'SYNCED', 'e')"
            )
            connection.execSQL(
                "INSERT INTO note(etag, readonly, modified, title, category, content, favorite, " +
                    "syncState, lastSyncedEtag) VALUES ('e', 0, 0, 'Edited', '', 'text', 0, " +
                    "'DIRTY', 'e')"
            )
        }

        helper.runMigrationsAndValidate(3, UltimateNotesDatabase.MIGRATIONS.toList()).use {
            val bases = it.prepare(
                "SELECT baseTitle, baseCategory, baseFavorite, baseContentHash IS NULL " +
                    "FROM note ORDER BY localId"
            ).use { statement ->
                buildList {
                    while (statement.step()) {
                        add(
                            listOf(
                                if (statement.isNull(0)) null else statement.getText(0),
                                if (statement.isNull(1)) null else statement.getText(1),
                                if (statement.isNull(2)) null else statement.getLong(2),
                                statement.getLong(3)
                            )
                        )
                    }
                }
            }
            assertEquals(
                listOf(listOf("Synced", "Work", 1L, 0L), listOf(null, null, null, 1L)),
                bases
            )
        }
    }
}
