package com.example.capucareapp.data.network
import com.google.gson.annotations.SerializedName

data class InsumoDto(
    val id: Long? = null,
    val codigo: String,
    val nombre: String,
    val descripcion: String,
    val categoria: String,
    val cantidad: Int,
    val unidad: String,
    val minimo: Int,
    val ubicacion: String,
    val estado: String,
    @SerializedName("imagenUrl")
    val imagenUrl: String? = null
)


