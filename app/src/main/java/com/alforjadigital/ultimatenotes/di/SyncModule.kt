// SPDX-FileCopyrightText: 2026 UltimateNotes contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatenotes.di

import android.content.Context
import androidx.work.WorkManager
import com.alforjadigital.ultimatenotes.data.local.UltimateNotesDatabase
import com.alforjadigital.ultimatenotes.data.local.dao.NoteSyncWriteDao
import com.alforjadigital.ultimatenotes.domain.sync.SyncTrigger
import com.alforjadigital.ultimatenotes.sync.queue.BackoffPolicy
import com.alforjadigital.ultimatenotes.sync.queue.SyncCheckpointStore
import com.alforjadigital.ultimatenotes.sync.store.SharedPreferencesCheckpointStore
import com.alforjadigital.ultimatenotes.sync.store.SharedPreferencesSyncStatusStore
import com.alforjadigital.ultimatenotes.sync.work.SyncEngineProvider
import com.alforjadigital.ultimatenotes.sync.work.SyncRunner
import com.alforjadigital.ultimatenotes.sync.work.SyncScheduler
import com.alforjadigital.ultimatenotes.sync.work.SyncSource
import com.alforjadigital.ultimatenotes.sync.work.SyncStatusStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

/** Wiring of the sync engine, its stores and the WorkManager workers (T08). */
@Module
@InstallIn(SingletonComponent::class)
object SyncModule {
    private const val CHECKPOINT_PREFERENCES = "sync_checkpoint"
    private const val STATUS_PREFERENCES = "sync_status"

    @Provides
    fun noteSyncWriteDao(database: UltimateNotesDatabase): NoteSyncWriteDao =
        database.noteSyncWriteDao()

    @Provides
    @Singleton
    fun checkpointStore(@ApplicationContext context: Context): SyncCheckpointStore =
        SharedPreferencesCheckpointStore(
            context.getSharedPreferences(CHECKPOINT_PREFERENCES, Context.MODE_PRIVATE)
        )

    @Provides
    @Singleton
    fun statusStore(@ApplicationContext context: Context): SyncStatusStore =
        SharedPreferencesSyncStatusStore(
            context.getSharedPreferences(STATUS_PREFERENCES, Context.MODE_PRIVATE)
        )

    @Provides
    fun backoffPolicy(): BackoffPolicy = BackoffPolicy()

    @Provides
    fun syncSource(provider: SyncEngineProvider): SyncSource = provider

    @Provides
    fun syncRunner(
        source: SyncSource,
        status: SyncStatusStore,
        clock: Clock,
        backoff: BackoffPolicy
    ): SyncRunner = SyncRunner(source, status, clock, backoff)

    @Provides
    @Singleton
    fun workManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)

    /** The real trigger the list's pull-to-refresh uses (replaces the T10 no-op). */
    @Provides
    fun syncTrigger(scheduler: SyncScheduler): SyncTrigger = scheduler
}
