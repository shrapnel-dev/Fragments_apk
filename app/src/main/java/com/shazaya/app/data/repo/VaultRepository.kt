package com.shazaya.app.data.repo

import android.content.Context
import android.os.Environment
import com.shazaya.app.data.local.db.dao.VaultDao
import com.shazaya.app.data.local.db.entity.VaultEntity
import com.shazaya.app.util.FileUtils
import com.shazaya.app.util.MediaStoreHelper
import com.shazaya.app.vault.VaultCrypto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val vaultDao: VaultDao,
    private val vaultCrypto: VaultCrypto
) {

    fun observeAll(): Flow<List<VaultEntity>> = vaultDao.observeAll()

    suspend fun getById(id: Long): VaultEntity? = vaultDao.getById(id)

    suspend fun addToVault(source: File, originalName: String, mediaType: String): VaultEntity? =
        withContext(Dispatchers.IO) {
            try {
                val vaultDir = FileUtils.vaultDir(context)
                FileUtils.ensureNomedia(vaultDir)
                val encryptedName = vaultCrypto.encryptFile(source, vaultDir, originalName)
                    ?: return@withContext null
                val encryptedFile = File(vaultDir, encryptedName)
                FileUtils.deleteQuietly(source)
                MediaStoreHelper.removeFromGallery(context, source)
                val entity = VaultEntity(
                    originalName = originalName,
                    encryptedName = encryptedName,
                    mediaType = mediaType,
                    sizeBytes = encryptedFile.length()
                )
                val id = vaultDao.insert(entity)
                entity.copy(id = id)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun decryptToTemp(id: Long): File? = withContext(Dispatchers.IO) {
        try {
            val entity = vaultDao.getById(id) ?: return@withContext null
            val encryptedFile = File(FileUtils.vaultDir(context), entity.encryptedName)
            if (!encryptedFile.exists()) return@withContext null
            val tmpDir = FileUtils.tmpDir(context)
            vaultCrypto.decryptFile(encryptedFile, tmpDir, entity.originalName)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportToDownloads(id: Long): File? = withContext(Dispatchers.IO) {
        try {
            val decrypted = decryptToTemp(id) ?: return@withContext null
            val downloads = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            if (!downloads.exists()) downloads.mkdirs()
            val target = FileUtils.uniqueFileName(downloads, decrypted.name)
            decrypted.copyTo(target, overwrite = true)
            MediaStoreHelper.rescanFile(context, target)
            FileUtils.deleteQuietly(decrypted)
            target
        } catch (_: Exception) {
            null
        }
    }

    suspend fun delete(id: Long) {
        withContext(Dispatchers.IO) {
            val entity = vaultDao.getById(id) ?: return@withContext
            FileUtils.deleteQuietly(File(FileUtils.vaultDir(context), entity.encryptedName))
            vaultDao.deleteById(id)
        }
    }

    suspend fun lockNow() {
        withContext(Dispatchers.IO) {
            FileUtils.tmpDir(context).listFiles()?.forEach { FileUtils.deleteQuietly(it) }
        }
    }
}
