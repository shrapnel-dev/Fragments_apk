package com.shazaya.app.util

import android.content.Context
import java.io.File

object FileUtils {

    fun downloadsDir(context: Context): File {
        val dir = File(context.getExternalFilesDir(null), "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun tmpDir(context: Context): File {
        val dir = File(context.cacheDir, "tmp")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun vaultDir(context: Context): File {
        val dir = File(context.filesDir, "vault")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun ensureNomedia(dir: File) {
        val nomedia = File(dir, ".nomedia")
        if (!nomedia.exists()) nomedia.createNewFile()
    }

    fun deleteQuietly(file: File?) {
        try {
            file?.delete()
        } catch (_: Exception) {
        }
    }

    fun deleteRecursive(file: File?) {
        try {
            if (file == null) return
            if (file.isDirectory) {
                file.listFiles()?.forEach { deleteRecursive(it) }
            }
            file.delete()
        } catch (_: Exception) {
        }
    }

    fun clearCache(context: Context): Long {
        var deleted = 0L
        val dirs = listOf(context.cacheDir, tmpDir(context))
        dirs.forEach { dir ->
            dir.listFiles()?.forEach {
                deleted += it.length()
                deleteRecursive(it)
            }
        }
        return deleted
    }

    fun sizeOf(file: File?): Long = try {
        file?.length() ?: 0
    } catch (_: Exception) {
        0
    }

    fun uniqueFileName(dir: File, name: String): File {
        val candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val base = name.substringBeforeLast('.')
        val ext = name.substringAfterLast('.', "")
        var index = 1
        var next = File(dir, "$base ($index).$ext")
        while (next.exists()) {
            index++
            next = File(dir, "$base ($index).$ext")
        }
        return next
    }
}
