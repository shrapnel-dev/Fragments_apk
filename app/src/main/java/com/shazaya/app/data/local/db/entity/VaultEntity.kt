package com.shazaya.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault")
data class VaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalName: String,
    val encryptedName: String,
    val mediaType: String,
    val sizeBytes: Long = 0,
    val addedAt: Long = System.currentTimeMillis()
)
