package com.shazaya.app.data.repo

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.shazaya.app.core.Constants
import com.shazaya.app.core.asAppResult
import com.shazaya.app.data.local.db.dao.DownloadDao
import com.shazaya.app.data.local.db.dao.HistoryDao
import com.shazaya.app.data.local.db.entity.DownloadEntity
import com.shazaya.app.data.local.db.entity.HistoryEntity
import com.shazaya.app.data.remote.YtDlpEngine
import com.shazaya.app.util.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val downloadDao: DownloadDao,
    private val historyDao: HistoryDao,
    private val ytDlpEngine: YtDlpEngine
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun observeAll(): Flow<List<DownloadEntity>> = downloadDao.observeAll()

    fun observeActiveCount(): Flow<Int> = downloadDao.observeActiveCount()

    suspend fun get(id: Long): DownloadEntity? = downloadDao.getById(id)

    suspend fun analyze(url: String) = ytDlpEngine.analyze(url).asAppResult()

    suspend fun enqueue(download: DownloadEntity): Long {
        val id = downloadDao.insert(download)
        scheduleWork(id, download)
        return id
    }

    private fun scheduleWork(id: Long, download: DownloadEntity) {
        val data = Data.Builder()
            .putString(Constants.KEY_INPUT_URL, download.url)
            .putString(Constants.KEY_INPUT_TITLE, download.title)
            .putString(Constants.KEY_INPUT_FORMAT, download.formatId)
            .putBoolean(Constants.KEY_INPUT_AUDIO_ONLY, download.isAudioOnly)
            .putString(Constants.KEY_INPUT_SUBTITLE, download.subtitleUrl)
            .putString(Constants.KEY_INPUT_TYPE, download.mediaType)
            .putLong(Constants.KEY_INPUT_DB_ID, id)
            .build()

        val request = OneTimeWorkRequestBuilder<com.shazaya.app.worker.DownloadWorker>()
            .setInputData(data)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .addTag(Constants.WORK_NAME_PREFIX + id)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            Constants.WORK_NAME_PREFIX + id,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun pause(id: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(Constants.WORK_NAME_PREFIX + id)
        scope.launch {
            downloadDao.updateProgress(
                id = id,
                status = DownloadEntity.STATUS_PAUSED,
                downloadedBytes = downloadDao.getById(id)?.downloadedBytes ?: 0,
                total = downloadDao.getById(id)?.totalBytes ?: 0,
                progress = downloadDao.getById(id)?.progressPercent ?: 0,
                speed = 0,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun resume(id: Long) {
        scope.launch {
            val entity = downloadDao.getById(id) ?: return@launch
            downloadDao.updateProgress(
                id = id,
                status = DownloadEntity.STATUS_PENDING,
                downloadedBytes = entity.downloadedBytes,
                total = entity.totalBytes,
                progress = entity.progressPercent,
                speed = 0,
                updatedAt = System.currentTimeMillis()
            )
            scheduleWork(id, entity)
        }
    }

    fun cancel(id: Long) {
        pause(id)
        scope.launch {
            downloadDao.updateStatusWithError(
                id,
                DownloadEntity.STATUS_CANCELLED,
                "",
                System.currentTimeMillis()
            )
        }
    }

    fun retry(id: Long) = resume(id)

    suspend fun delete(id: Long) {
        val entity = downloadDao.getById(id) ?: return
        FileUtils.deleteQuietly(File(entity.filePath))
        downloadDao.deleteById(id)
    }

    suspend fun onDownloadCompleted(
        id: Long,
        filePath: String,
        title: String,
        url: String,
        mediaType: String,
        thumbnail: String,
        sizeBytes: Long
    ) {
        downloadDao.updateStatusWithFile(
            id,
            DownloadEntity.STATUS_COMPLETED,
            filePath,
            System.currentTimeMillis()
        )
        historyDao.insert(
            HistoryEntity(
                url = url,
                title = title,
                filePath = filePath,
                thumbnail = thumbnail,
                mediaType = mediaType,
                sizeBytes = sizeBytes
            )
        )
    }

    suspend fun onDownloadFailed(id: Long, message: String) {
        downloadDao.updateStatusWithError(
            id,
            DownloadEntity.STATUS_FAILED,
            message,
            System.currentTimeMillis()
        )
    }

    suspend fun updateProgress(
        id: Long,
        downloadedBytes: Long,
        totalBytes: Long,
        speedBps: Long
    ) {
        val percent = if (totalBytes > 0) (downloadedBytes * 100 / totalBytes).toInt() else 0
        downloadDao.updateProgress(
            id = id,
            status = DownloadEntity.STATUS_RUNNING,
            downloadedBytes = downloadedBytes,
            total = totalBytes,
            progress = percent.coerceIn(0, 100),
            speed = speedBps,
            updatedAt = System.currentTimeMillis()
        )
    }

    fun downloadsDir(): File = FileUtils.downloadsDir(context)
}
