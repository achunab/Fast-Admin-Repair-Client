package com.tecnobyte.fastrepairclient.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tecnobyte.fastrepairclient.data.local.entity.Area

@Dao
interface AreaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(area: Area)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: List<Area>)

    @Query("SELECT * FROM area ORDER BY id")
    suspend fun getAll(): List<Area>

    @Query("SELECT * FROM area WHERE nombre = :nombre")
    suspend fun getByNombre(nombre: String): List<Area>
}
