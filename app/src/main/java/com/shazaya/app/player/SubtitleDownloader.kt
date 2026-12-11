package com.shazaya.app.player

import android.content.Context
import com.shazaya.app.util.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubtitleDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {

    suspend fun download(url: String, name: String, ext: String): File? =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder().url(url).build()
                val response = okHttpClient.newCall(request).execute()
                if (!response.isSuccessful) return@withContext null
                val dir = FileUtils.tmpDir(context)
                if (!dir.exists()) dir.mkdirs()
                val target = File(dir, name.sanitizeName() + "." + ext)
                response.body?.byteStream()?.use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                target
            } catch (_: Exception) {
                null
            }
        }

    private fun String.sanitizeName(): String =
        replace(Regex("[\\\\/:*?\"<>|]"), "_").take(100)
}
