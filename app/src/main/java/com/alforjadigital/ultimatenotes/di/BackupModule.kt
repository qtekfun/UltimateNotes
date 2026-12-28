// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.di

import com.alforjadigital.ultimatenotes.data.backup.PassphraseBackupCipher
import com.alforjadigital.ultimatenotes.domain.backup.BackupCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object BackupModule {
    @Provides
    fun backupCipher(): BackupCipher = PassphraseBackupCipher()
}
