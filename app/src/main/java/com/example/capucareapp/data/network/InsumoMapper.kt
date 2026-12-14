package com.example.capucareapp.data.network

import com.example.capucareapp.data.model.Insumo

fun InsumoDto.toLocal(): Insumo {
    return Insumo(
        id = codigo,
        nombre = nombre,
        descripcion = descripcion,
        categoria = categoria,
        cantidad = cantidad,
        unidad = unidad,
        minimo = minimo,
        ubicacion = ubicacion,
        estado = estado,
        imagenUrl = imagenUrl
    )
}

fun Insumo.toDto(): InsumoDto {
    return InsumoDto(
        codigo = id,
        nombre = nombre,
        descripcion = descripcion,
        categoria = categoria,
        cantidad = cantidad,
        unidad = unidad,
        minimo = minimo,
        ubicacion = ubicacion,
        estado = estado,
        imagenUrl = imagenUrl
    )
}

