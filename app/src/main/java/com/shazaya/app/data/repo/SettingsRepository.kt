package com.shazaya.app.data.repo

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.shazaya.app.core.Constants
import com.shazaya.app.data.prefs.SettingsDataStore
import com.shazaya.app.util.FileUtils
import com.shazaya.app.worker.CleanupWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {

    val themeMode: Flow<Int> = settingsDataStore.themeMode
    val language: Flow<String> = settingsDataStore.language
    val defaultQuality: Flow<String> = settingsDataStore.defaultQuality
    val downloadFolderUri: Flow<String> = settingsDataStore.downloadFolderUri
    val smartPaste: Flow<Boolean> = settingsDataStore.smartPaste

    suspend fun setThemeMode(mode: Int) = settingsDataStore.setThemeMode(mode)
    suspend fun setLanguage(lang: String) = settingsDataStore.setLanguage(lang)
    suspend fun setDefaultQuality(quality: String) = settingsDataStore.setDefaultQuality(quality)
    suspend fun setDownloadFolderUri(uri: String) = settingsDataStore.setDownloadFolderUri(uri)
    suspend fun setSmartPaste(enabled: Boolean) = settingsDataStore.setSmartPaste(enabled)

    fun clearCache(): Long = FileUtils.clearCache(context)

    fun schedulePeriodicCleanup() {
        val request = PeriodicWorkRequestBuilder<CleanupWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            Constants.CLEANUP_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
