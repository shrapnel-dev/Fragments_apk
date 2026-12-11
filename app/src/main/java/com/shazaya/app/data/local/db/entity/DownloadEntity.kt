package com.shazaya.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val formatId: String,
    val formatLabel: String,
    val ext: String,
    val isAudioOnly: Boolean,
    val mediaType: String,
    val destination: String,
    val filePath: String = "",
    val thumbnail: String = "",
    val subtitleUrl: String = "",
    val totalBytes: Long = 0,
    val downloadedBytes: Long = 0,
    val progressPercent: Int = 0,
    val speedBps: Long = 0,
    val status: String = STATUS_PENDING,
    val errorMessage: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_RUNNING = "running"
        const val STATUS_PAUSED = "paused"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_FAILED = "failed"
        const val STATUS_CANCELLED = "cancelled"
    }
}
