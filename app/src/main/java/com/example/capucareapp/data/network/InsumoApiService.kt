package com.example.capucareapp.data.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface InsumoApiService {

    @GET("api/insumos")
    suspend fun listarInsumos(): List<InsumoDto>

    @GET("api/insumos/codigo/{codigo}")
    suspend fun obtenerPorCodigo(
        @Path("codigo") codigo: String
    ): Response<InsumoDto>

    @POST("api/insumos")
    suspend fun crearInsumo(
        @Body insumo: InsumoDto
    ): Response<InsumoDto>

    @PUT("api/insumos/codigo/{codigo}")
    suspend fun actualizarInsumo(
        @Path("codigo") codigo: String,
        @Body insumo: InsumoDto
    ): Response<InsumoDto>

    @DELETE("api/insumos/codigo/{codigo}")
    suspend fun eliminarInsumo(
        @Path("codigo") codigo: String
    ): Response<Void>
}

