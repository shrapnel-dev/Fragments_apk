package com.shazaya.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val filePath: String,
    val thumbnail: String = "",
    val mediaType: String,
    val sizeBytes: Long = 0,
    val completedAt: Long = System.currentTimeMillis()
)
