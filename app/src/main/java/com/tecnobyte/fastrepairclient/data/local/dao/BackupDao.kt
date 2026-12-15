package com.tecnobyte.fastrepairclient.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tecnobyte.fastrepairclient.data.local.entity.Backup

@Dao
interface BackupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: List<Backup>)

    @Delete
    suspend fun deleteBackup(backup: Backup)

    @Query("DELETE FROM backup")
    suspend fun deleteAll()

    @Query("SELECT * FROM backup")
    suspend fun getAllBackup(): List<Backup>
}