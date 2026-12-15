package com.tecnobyte.fastrepairclient.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tecnobyte.fastrepairclient.data.local.entity.Soporte

@Dao
interface SoporteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(soporte: Soporte)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: List<Soporte>)

    @Query("SELECT * FROM soporte ORDER BY id")
    suspend fun getAll(): List<Soporte>
}
