package com.shazaya.app.vault

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultCrypto @Inject constructor(@ApplicationContext private val context: Context) {

    private fun masterKey(): MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private fun encryptedFileFor(file: File): EncryptedFile = EncryptedFile.Builder(
        context,
        file,
        masterKey(),
        EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
    ).build()

    fun encryptFile(source: File, vaultDir: File, originalName: String): String? = try {
        val targetName = "enc_${System.currentTimeMillis()}_${originalName.sanitize()}"
        val target = File(vaultDir, targetName)
        val encryptedFile = encryptedFileFor(target)
        source.inputStream().use { input ->
            encryptedFile.openFileOutput().use { output ->
                input.copyTo(output)
            }
        }
        targetName
    } catch (_: Exception) {
        null
    }

    fun decryptFile(encryptedFile: File, outputDir: File, originalName: String): File? = try {
        if (!outputDir.exists()) outputDir.mkdirs()
        val output = File(outputDir, originalName.sanitize())
        val encryptedFileHandle = encryptedFileFor(encryptedFile)
        encryptedFileHandle.openFileInput().use { input ->
            output.outputStream().use { output2 ->
                input.copyTo(output2)
            }
        }
        output
    } catch (_: Exception) {
        null
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun randomSalt(): String {
        val bytes = ByteArray(16)
        java.security.SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun String.sanitize(): String =
        replace(Regex("[\\\\/:*?\"<>|]"), "_").take(120)
}
