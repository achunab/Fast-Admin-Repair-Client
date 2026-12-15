package com.tecnobyte.fastrepairclient.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "soporte")
data class Soporte(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "idUsuario") val idUsuario: Int,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "perfil") val perfil: String
)
