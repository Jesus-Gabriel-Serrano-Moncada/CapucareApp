package com.example.capucareapp.data.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface MovimientoApiService {

    @GET("api/movimientos")
    suspend fun listarMovimientos(): List<MovimientoDto>

    @POST("api/movimientos")
    suspend fun registrarMovimiento(
        @Body movimiento: MovimientoDto
    ): Response<MovimientoDto>
}
