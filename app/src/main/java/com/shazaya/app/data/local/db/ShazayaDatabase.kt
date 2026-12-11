package com.shazaya.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.shazaya.app.data.local.db.dao.DownloadDao
import com.shazaya.app.data.local.db.dao.HistoryDao
import com.shazaya.app.data.local.db.dao.PlaylistDao
import com.shazaya.app.data.local.db.dao.VaultDao
import com.shazaya.app.data.local.db.entity.DownloadEntity
import com.shazaya.app.data.local.db.entity.HistoryEntity
import com.shazaya.app.data.local.db.entity.PlaylistEntity
import com.shazaya.app.data.local.db.entity.VaultEntity

@Database(
    entities = [
        DownloadEntity::class,
        HistoryEntity::class,
        VaultEntity::class,
        PlaylistEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShazayaDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun historyDao(): HistoryDao
    abstract fun vaultDao(): VaultDao
    abstract fun playlistDao(): PlaylistDao
}
