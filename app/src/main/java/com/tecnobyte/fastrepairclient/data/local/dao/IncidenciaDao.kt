package com.tecnobyte.fastrepairclient.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia

@Dao
interface IncidenciaDao {
    // ========== INSERTS ==========
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incidencia: Incidencia)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: Incidencia)

    // ========== UPDATES ==========
    @Update
    suspend fun updateIncidencia(incidencia: Incidencia)

    @Query("UPDATE incidencia SET idArea = :nuevoidArea,idSoporte = :nuevoSoporte,nombreArea = :nuevoNombreArea,nombrePersona = :nuevoNombrePersona,descripcion= :nuevoDescripcion,estado = :nuevoEstado,fecha= :nuevoFecha,fechafin = :nuevaFechaFin,fechaatencion = :nuevaFechaAtencion,feedbacksoporte = :nuevoFeedback WHERE id = :id")
    suspend fun actualizarEstado(
        id: Int,
        nuevoidArea: Int,
        nuevoSoporte: Int,
        nuevoNombreArea: String?,
        nuevoNombrePersona: String?,
        nuevoDescripcion: String,
        nuevoEstado: String,
        nuevoFecha: String,
        nuevaFechaFin: String,
        nuevaFechaAtencion: String,
        nuevoFeedback: String
    )
    // ========== DELETES ==========
    @Query("DELETE FROM incidencia")
    suspend fun deleteAll()
    // ========== SELECTS ==========
    @Query("SELECT * FROM incidencia WHERE id = :id")
    suspend fun getIncidenciaById(id: Int): Incidencia?

    @Query("SELECT * FROM incidencia WHERE id = :id")
    suspend fun existsInIncidencias(id: Int): Incidencia?

    @Query("SELECT * FROM incidencia WHERE descripcion LIKE '%' || :busqueda || '%'")
    suspend fun buscarPorFiltro(busqueda: String): List<Incidencia>
    @Query("SELECT * FROM incidencia")
    suspend fun getAll(): List<Incidencia>

    // Este es el que usa incidencias EnCurso - SIN argumento
    @Query("SELECT * FROM incidencia WHERE estado = 'en espera' AND nombrePersona = :nombrePersona")
    suspend fun getEnespera(nombrePersona: String?): List<Incidencia>

    @Query("SELECT * FROM incidencia WHERE estado = 'en revision'")
    suspend fun getIncidencias(): List<Incidencia>

    @Query("SELECT * FROM incidencia WHERE estado = 'en revision' AND nombrePersona = :nombrePersona")
    suspend fun getIncidenciasporpersona(nombrePersona: String?): List<Incidencia>

    // Este es el que usa incidencias finalizadas - SIN argumento
    @Query("SELECT * FROM incidencia WHERE estado = 'finalizada'")
    suspend fun getFinalizadas(): List<Incidencia>

    @Query("SELECT * FROM incidencia WHERE estado = :estado")
    suspend fun getByEstado(estado: String): List<Incidencia>

}
