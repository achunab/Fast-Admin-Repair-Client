package com.tecnobyte.fastrepairclient.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "area")
data class Area(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "nombre") val nombre: String
)
