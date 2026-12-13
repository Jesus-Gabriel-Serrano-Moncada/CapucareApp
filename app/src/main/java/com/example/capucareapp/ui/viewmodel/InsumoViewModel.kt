package com.example.capucareapp.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capucareapp.data.model.Insumo
import com.example.capucareapp.data.model.Movimiento
import com.example.capucareapp.data.repository.InsumoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val errorCodigo: String? = null,
    val errorNombre: String? = null,
    val errorCantidad: String? = null,
    val errorMinimo: String? = null,
    val errorGeneral: String? = null,
    val guardadoExitoso: Boolean = false
)

class InsumoViewModel(private val repository: InsumoRepository) : ViewModel() {

    val listaInsumos = mutableStateListOf<Insumo>()
    val listaMovimientos = mutableStateListOf<Movimiento>()

    private val _registroState = MutableStateFlow(RegistroUiState())
    val registroState: StateFlow<RegistroUiState> = _registroState.asStateFlow()

    init {
        cargarInventario()
        cargarHistorial()
    }

    fun cargarInventario() {
        viewModelScope.launch {
            listaInsumos.clear()
            listaInsumos.addAll(repository.obtenerInventario())
        }
    }

    fun cargarHistorial() {
        viewModelScope.launch {
            listaMovimientos.clear()
            listaMovimientos.addAll(repository.obtenerHistorial())
        }
    }

    fun limpiarEstadoRegistro() {
        _registroState.value = RegistroUiState()
    }

    fun registrarNuevoInsumo(
        id: String,
        nombre: String,
        descripcion: String,
        categoria: String,
        cantidad: String,
        unidad: String,
        minimo: String,
        ubicacion: String,
        estado: String,
        imagenUrl: String? = null
    ): Boolean {
        val idLimpio = id.trim()
        val nombreLimpio = nombre.trim()
        val cantNum = cantidad.toIntOrNull()
        val minNum = minimo.toIntOrNull()

        val errCodigo = when {
            idLimpio.isBlank() -> "El código del insumo es obligatorio"
            listaInsumos.any { it.id.equals(idLimpio, ignoreCase = true) } -> "Este código ya existe en el inventario"
            else -> null
        }

        val errNombre = if (nombreLimpio.isBlank()) "El nombre del insumo es obligatorio" else null
        val errCantidad = if (cantNum == null || cantNum < 0) "Ingrese una cantidad válida (0 o mayor)" else null
        val errMinimo = if (minNum == null || minNum < 0) "Ingrese un stock mínimo válido" else null

        if (errCodigo != null || errNombre != null || errCantidad != null || errMinimo != null) {
            _registroState.update {
                RegistroUiState(
                    errorCodigo = errCodigo,
                    errorNombre = errNombre,
                    errorCantidad = errCantidad,
                    errorMinimo = errMinimo,
                    guardadoExitoso = false
                )
            }
            return false
        }

        val insumo = Insumo(
            id = idLimpio,
            nombre = nombreLimpio,
            descripcion = descripcion.trim().ifBlank { "Sin descripción" },
            categoria = categoria.trim().ifBlank { "General" },
            cantidad = cantNum!!,
            unidad = unidad.trim().ifBlank { "Unidades" },
            minimo = minNum!!,
            ubicacion = ubicacion.trim().ifBlank { "Bodega Central" },
            estado = estado,
            imagenUrl = imagenUrl?.trim()?.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            repository.insertarInsumo(insumo)
            cargarInventario()
            _registroState.value = RegistroUiState(guardadoExitoso = true)
        }
        return true
    }

    fun registrarMovimiento(
        insumoId: String,
        tipo: String,
        cantidad: Int,
        motivo: String,
        perfilResponsable: String
    ): Boolean {
        if (cantidad <= 0) return false

        val insumoActual = listaInsumos.find { it.id == insumoId } ?: return false
        if (tipo.uppercase() == "SALIDA" && cantidad > insumoActual.cantidad) {
            return false
        }

        val movimiento = Movimiento(
            insumoId = insumoId,
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo.trim().ifBlank { "Ajuste de inventario" },
            perfilResponsable = perfilResponsable
        )

        val registrado = repository.registrarMovimiento(movimiento)
        if (registrado) {
            cargarInventario()
            cargarHistorial()
        }
        return registrado
    }
}