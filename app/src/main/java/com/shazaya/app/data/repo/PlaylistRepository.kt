package com.shazaya.app.data.repo

import com.shazaya.app.data.local.db.dao.PlaylistDao
import com.shazaya.app.data.local.db.entity.PlaylistEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao
) {

    fun observeAll(): Flow<List<PlaylistEntity>> = playlistDao.observeAll()

    suspend fun getById(id: Long): PlaylistEntity? = playlistDao.getById(id)

    suspend fun create(name: String, itemsJson: String = "[]"): Long =
        playlistDao.insert(PlaylistEntity(name = name, itemsJson = itemsJson))

    suspend fun delete(id: Long) = playlistDao.deleteById(id)
}
