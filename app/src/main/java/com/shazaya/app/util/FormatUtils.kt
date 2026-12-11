package com.shazaya.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {

    fun formatSize(bytes: Long): String = when {
        bytes <= 0 -> "0 B"
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        bytes < 1024L * 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024))
        else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024 * 1024))
    }

    fun formatDuration(seconds: Long): String {
        if (seconds <= 0) return "0:00"
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%d:%02d", m, s)
    }

    fun formatSpeed(bytesPerSecond: Long): String = "${formatSize(bytesPerSecond)}/s"

    fun formatEta(remainingBytes: Long, bytesPerSecond: Long): String {
        if (bytesPerSecond <= 0 || remainingBytes <= 0) return "--:--"
        val seconds = remainingBytes / bytesPerSecond
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%02d:%02d", m, s)
    }

    fun formatDate(epochMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
        return formatter.format(Date(epochMillis))
    }

    fun estimateSizeForResolution(height: Int, durationSeconds: Long): Long {
        if (durationSeconds <= 0) return 0
        val bitrateKbps = when {
            height >= 2160 -> 16000.0
            height >= 1440 -> 10000.0
            height >= 1080 -> 5000.0
            height >= 720 -> 2500.0
            height >= 480 -> 1200.0
            else -> 600.0
        }
        return ((bitrateKbps * 1000.0 / 8.0) * durationSeconds).toLong()
    }
}
