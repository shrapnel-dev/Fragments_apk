package com.shazaya.app.data.repo

import android.content.Context
import androidx.annotation.StringRes
import com.shazaya.app.R
import com.shazaya.app.data.local.db.dao.HistoryDao
import com.shazaya.app.data.local.db.entity.HistoryEntity
import com.shazaya.app.util.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val historyDao: HistoryDao
) {

    fun observeAll(): Flow<List<HistoryEntity>> = historyDao.observeAll()

    fun search(query: String, type: String): Flow<List<HistoryEntity>> =
        historyDao.search(query, type)

    suspend fun get(id: Long): HistoryEntity? = historyDao.getById(id)

    suspend fun delete(id: Long) {
        val item = historyDao.getById(id) ?: return
        FileUtils.deleteQuietly(File(item.filePath))
        historyDao.deleteById(id)
    }

    suspend fun deleteOnlyEntry(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAll() {
        historyDao.clearAll()
    }

    @StringRes
    fun typeLabel(type: String): Int = when (type) {
        "video" -> R.string.video
        "audio" -> R.string.audio
        "image" -> R.string.image
        "document" -> R.string.document
        else -> R.string.other
    }

    fun fileOf(item: HistoryEntity): File = File(item.filePath)
}
