package com.tecnobyte.fastrepairclient.data.remote

import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("incidencias")
    suspend fun enviarIncidencia(@Body incidencia: Incidencia): Response<Void>
}
