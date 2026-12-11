package com.shazaya.app.di

import android.content.Context
import androidx.room.Room
import com.shazaya.app.core.Constants
import com.shazaya.app.data.local.db.ShazayaDatabase
import com.shazaya.app.data.local.db.dao.DownloadDao
import com.shazaya.app.data.local.db.dao.HistoryDao
import com.shazaya.app.data.local.db.dao.PlaylistDao
import com.shazaya.app.data.local.db.dao.VaultDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShazayaDatabase =
        Room.databaseBuilder(context, ShazayaDatabase::class.java, Constants.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideDownloadDao(db: ShazayaDatabase): DownloadDao = db.downloadDao()

    @Provides
    fun provideHistoryDao(db: ShazayaDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideVaultDao(db: ShazayaDatabase): VaultDao = db.vaultDao()

    @Provides
    fun providePlaylistDao(db: ShazayaDatabase): PlaylistDao = db.playlistDao()
}
