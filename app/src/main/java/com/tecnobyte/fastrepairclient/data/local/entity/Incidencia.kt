package com.tecnobyte.fastrepairclient.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "incidencia", foreignKeys = [
    ForeignKey(entity = Area::class, parentColumns = ["id"], childColumns = ["idArea"]),
    ForeignKey(entity = Soporte::class, parentColumns = ["id"], childColumns = ["idSoporte"])
])
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idFirestore: String?,// id del documento en Firestore
    val idArea: Int = 1,//Por default se asume que el área 1 adiminstrativa ya existe
    val idSoporte: Int = 0,//Por default asignamos la incidencia al primer perfil en soporte
    val nombreArea: String?,//área de la persona que levanta la incidencia
    val nombrePersona: String?,//nombre de la persona que levanta la incidencia
    val descripcion: String,
    val estado: String,
    val fecha: String,
    val fechaatencion: String,
    val fechafin: String,
    val feedbacksoporte: String //Resolución que determina el área de soporte
)
