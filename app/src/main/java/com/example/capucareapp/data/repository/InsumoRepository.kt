package com.example.capucareapp.data.repository

import android.util.Log
import com.example.capucareapp.data.local.InsumoDao
import com.example.capucareapp.data.model.Insumo
import com.example.capucareapp.data.model.Movimiento
import com.example.capucareapp.data.network.RetrofitClient
import com.example.capucareapp.data.network.MovimientoDto
import com.example.capucareapp.data.network.toDto
import com.example.capucareapp.data.network.toLocal
import java.time.Instant

class InsumoRepository(
    private val insumoDao: InsumoDao
) {

    private val api = RetrofitClient.api
    private val movimientoApi = RetrofitClient.movimientoApi

    fun insertarInsumo(insumo: Insumo) {
        insumoDao.insertarInsumo(insumo)
    }

    fun obtenerInventario(): List<Insumo> {
        return insumoDao.obtenerTodosLosInsumos()
    }

    fun obtenerHistorial(): List<Movimiento> {
        return insumoDao.obtenerTodosLosMovimientos()
    }

    fun registrarMovimiento(movimiento: Movimiento): Boolean {
        return insumoDao.aplicarMovimiento(movimiento)
    }

    suspend fun sincronizarInsumos(): Boolean {
        return try {
            val respuesta = api.listarInsumos()

            respuesta.forEach { insumoDto ->
                insumoDao.insertarInsumo(insumoDto.toLocal())
            }

            Log.d(
                "CAPUCARE_API",
                "Insumos sincronizados: ${respuesta.size}"
            )

            true

        } catch (e: Exception) {
            Log.e("CAPUCARE_API", "Error al sincronizar insumos", e)
            false
        }
    }

    suspend fun enviarInsumo(insumo: Insumo): Boolean {
        return try {
            Log.d("CAPUCARE_API", "Enviando insumo: ${insumo.id}")

            val respuesta = api.crearInsumo(insumo.toDto())

            if (respuesta.isSuccessful) {
                val insumoGuardado = respuesta.body()

                if (insumoGuardado != null) {
                    insumoDao.insertarInsumo(insumoGuardado.toLocal())
                }

                Log.d(
                    "CAPUCARE_API",
                    "Insumo enviado correctamente: ${insumo.id}"
                )

                true

            } else {
                Log.e(
                    "CAPUCARE_API",
                    "Error HTTP: ${respuesta.code()} - ${respuesta.errorBody()?.string()}"
                )

                false
            }

        } catch (e: Exception) {
            Log.e("CAPUCARE_API", "Error al enviar insumo", e)
            false
        }
    }

    suspend fun eliminarInsumo(codigo: String): Boolean {
        return try {
            val respuesta = api.eliminarInsumo(codigo)

            when {
                respuesta.isSuccessful -> {
                    insumoDao.eliminarInsumo(codigo)

                    Log.d(
                        "CAPUCARE_API",
                        "Insumo eliminado del backend y localmente: $codigo"
                    )

                    true
                }

                respuesta.code() == 404 -> {
                    insumoDao.eliminarInsumo(codigo)

                    Log.d(
                        "CAPUCARE_API",
                        "Insumo local eliminado (no existía en backend): $codigo"
                    )

                    true
                }

                else -> {
                    Log.e(
                        "CAPUCARE_API",
                        "Error al eliminar insumo. HTTP: ${respuesta.code()}"
                    )

                    false
                }
            }

        } catch (e: Exception) {
            Log.e("CAPUCARE_API", "Error al eliminar insumo", e)
            false
        }
    }

    suspend fun enviarMovimiento(movimiento: Movimiento): Boolean {
        return try {

            Log.d(
                "CAPUCARE_API",
                "Buscando insumo para movimiento: ${movimiento.insumoId}"
            )

            val respuestaInsumo =
                api.obtenerPorCodigo(movimiento.insumoId)

            if (!respuestaInsumo.isSuccessful) {
                Log.e(
                    "CAPUCARE_API",
                    "No se pudo encontrar el insumo. HTTP: ${respuestaInsumo.code()}"
                )
                return false
            }

            val insumoBackend = respuestaInsumo.body()

            if (insumoBackend == null || insumoBackend.id == null) {
                Log.e(
                    "CAPUCARE_API",
                    "El insumo no tiene un ID válido en el backend"
                )
                return false
            }

            val movimientoDto = MovimientoDto(
                insumoId = insumoBackend.id,
                codigoInsumo = insumoBackend.codigo,
                nombreInsumo = insumoBackend.nombre,
                fecha = Instant.ofEpochMilli(movimiento.fecha).toString(),
                tipo = movimiento.tipo.trim().uppercase(),
                cantidad = movimiento.cantidad,
                motivo = movimiento.motivo,
                perfilResponsable = movimiento.perfilResponsable
            )

            val respuestaMovimiento =
                movimientoApi.registrarMovimiento(movimientoDto)

            if (respuestaMovimiento.isSuccessful) {

                Log.d(
                    "CAPUCARE_API",
                    "Movimiento sincronizado correctamente: ${movimiento.insumoId}"
                )

                true

            } else {

                Log.e(
                    "CAPUCARE_API",
                    "Error al enviar movimiento. HTTP: ${respuestaMovimiento.code()} - " +
                            respuestaMovimiento.errorBody()?.string()
                )

                false
            }

        } catch (e: Exception) {
            Log.e("CAPUCARE_API", "Error al sincronizar movimiento", e)
            false
        }
    }
}
