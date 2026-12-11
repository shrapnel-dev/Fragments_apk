package com.shazaya.app.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale

fun Context.copyToClipboard(text: String, label: String = "url") {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun String?.isValidUrl(): Boolean {
    if (this.isNullOrBlank()) return false
    return try {
        val uri = Uri.parse(this)
        (uri.scheme == "http" || uri.scheme == "https" || uri.scheme == "magnet") &&
            (uri.host != null || uri.scheme == "magnet")
    } catch (_: Exception) {
        false
    }
}

fun File.shareAsUri(context: Context): Uri = FileProvider.getUriForFile(
    context,
    "${context.packageName}.fileprovider",
    this
)

fun String.sanitizeFileName(): String = this
    .replace(Regex("[\\\\/:*?\"<>|]"), "_")
    .trim()
    .take(120)
    .ifBlank { "file_${System.currentTimeMillis()}" }

fun String.extensionOrEmpty(): String =
    substringAfterLast('.', "").lowercase(Locale.ROOT)

fun Long?.orZero(): Long = this ?: 0L

fun <T> Result<T>.asAppResult(): AppResult<T> = fold(
    onSuccess = { AppResult.Success(it) },
    onFailure = { AppResult.Error(it.message ?: "unknown_error", it) }
)
