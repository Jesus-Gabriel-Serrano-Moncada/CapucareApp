package com.example.capucareapp.data.network

data class MovimientoDto(
    val idMovimiento: Long? = null,
    val insumoId: Long,
    val codigoInsumo: String = "",
    val nombreInsumo: String = "",
    val fecha: String,
    val tipo: String,
    val cantidad: Int,
    val motivo: String,
    val perfilResponsable: String
)
