package com.shazaya.app.util

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import java.io.File

object MediaStoreHelper {

    fun hideFromMediaStore(context: Context, file: File) {
        try {
            FileUtils.ensureNomedia(file.parentFile ?: return)
        } catch (_: Exception) {
        }
        removeMediaStoreEntry(context, file)
    }

    fun removeFromGallery(context: Context, file: File) {
        removeMediaStoreEntry(context, file)
    }

    private fun removeMediaStoreEntry(context: Context, file: File) {
        try {
            val contentResolver = context.contentResolver
            val collections = listOf(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Files.getContentUri("external")
            )
            collections.forEach { collection ->
                try {
                    val cursor = contentResolver.query(
                        collection,
                        arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DATA),
                        null,
                        null,
                        null
                    )
                    cursor?.use { c ->
                        val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                        val pathIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
                        while (c.moveToNext()) {
                            if (c.getString(pathIdx) == file.absolutePath) {
                                contentResolver.delete(
                                    ContentUris.withAppendedId(collection, c.getLong(idIdx)),
                                    null,
                                    null
                                )
                                break
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            }
        } catch (_: Exception) {
        }
    }

    fun rescanFile(context: Context, file: File) {
        try {
            val paths = arrayOf(file.absolutePath)
            MediaStore.scanFile(context.contentResolver, paths)
        } catch (_: Exception) {
        }
    }

    fun findMediaUri(context: Context, file: File): Uri? {
        try {
            val collection = MediaStore.Files.getContentUri("external")
            val cursor = context.contentResolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DATA} = ?",
                arrayOf(file.absolutePath),
                null
            )
            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val id = c.getLong(0)
                    return ContentUris.withAppendedId(collection, id)
                }
            }
        } catch (_: Exception) {
        }
        return null
    }
}
