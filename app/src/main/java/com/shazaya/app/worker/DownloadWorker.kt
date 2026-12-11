package com.shazaya.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.shazaya.app.R
import com.shazaya.app.core.Constants
import com.shazaya.app.data.repo.DownloadRepository
import com.shazaya.app.service.ShazayaDownloadService
import com.shazaya.app.util.FileUtils
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val downloadRepository: DownloadRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dbId = inputData.getLong(Constants.KEY_INPUT_DB_ID, -1)
        val url = inputData.getString(Constants.KEY_INPUT_URL) ?: return Result.failure()
        val title = inputData.getString(Constants.KEY_INPUT_TITLE) ?: "download"
        val formatId = inputData.getString(Constants.KEY_INPUT_FORMAT) ?: "best"
        val audioOnly = inputData.getBoolean(Constants.KEY_INPUT_AUDIO_ONLY, false)
        val mediaType = inputData.getString(Constants.KEY_INPUT_TYPE) ?: "video"

        setForeground(createForegroundInfo(title))

        val dbEntity = downloadRepository.get(dbId) ?: return Result.failure()
        val dir = downloadRepository.downloadsDir()
        val template = File(dir, "%(title)s.%(ext)s").absolutePath

        var lastReported = 0L
        return try {
            withContext(Dispatchers.IO) {
                val request = YoutubeDLRequest(url).apply {
                    if (audioOnly) {
                        addOption("-x")
                        addOption("--audio-format", "mp3")
                    } else {
                        addOption("-f", formatId)
                    }
                    addOption("--no-mtime")
                    addOption("--no-playlist")
                    addOption("-o", template)
                }
                YoutubeDL.getInstance().execute(request) { progress, _ ->
                    val now = System.currentTimeMillis()
                    if (now - lastReported > 1000) {
                        lastReported = now
                        val percent = progress.toInt().coerceIn(0, 100)
                        val total = dbEntity.totalBytes.takeIf { it > 0 }
                            ?: estimateTotal(dbEntity, percent)
                        downloadRepository.updateProgress(
                            id = dbId,
                            downloadedBytes = total * percent / 100,
                            totalBytes = total,
                            speedBps = 0
                        )
                    }
                }
            }

            val outputFile = findNewestFile(dir)
            if (outputFile == null || !outputFile.exists()) {
                downloadRepository.onDownloadFailed(
                    dbId,
                    applicationContext.getString(R.string.error_generic)
                )
                return Result.failure()
            }

            downloadRepository.onDownloadCompleted(
                id = dbId,
                filePath = outputFile.absolutePath,
                title = dbEntity.title.ifBlank { title },
                url = url,
                mediaType = mediaType,
                thumbnail = dbEntity.thumbnail,
                sizeBytes = FileUtils.sizeOf(outputFile)
            )
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < Constants.MAX_RETRIES && !isStopped) {
                Result.retry()
            } else {
                downloadRepository.onDownloadFailed(dbId, e.message ?: "error")
                Result.failure()
            }
        }
    }

    private fun estimateTotal(entity: com.shazaya.app.data.local.db.entity.DownloadEntity, percent: Int): Long {
        val downloaded = entity.downloadedBytes
        return if (percent > 0 && downloaded > 0) downloaded * 100 / percent else 0
    }

    private fun findNewestFile(dir: File): File? =
        dir.listFiles()?.filter { it.isFile }?.maxByOrNull { it.lastModified() }

    private fun createForegroundInfo(title: String): ForegroundInfo =
        ShazayaDownloadService.foregroundInfo(applicationContext, title)
}
