package com.shazaya.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.shazaya.app.data.local.db.entity.VaultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VaultEntity): Long

    @Query("SELECT * FROM vault ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<VaultEntity>>

    @Query("SELECT * FROM vault WHERE id = :id")
    suspend fun getById(id: Long): VaultEntity?

    @Query("DELETE FROM vault WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM vault")
    suspend fun clearAll()
}
