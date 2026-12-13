package com.example.capucareapp

import com.example.capucareapp.data.model.Insumo
import com.example.capucareapp.data.repository.InsumoRepository
import com.example.capucareapp.ui.viewmodel.InsumoViewModel
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsumoViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val repositoryMock = mockk<InsumoRepository>()
    private lateinit var viewModel: InsumoViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repositoryMock.obtenerInventario() } returns listOf(
            Insumo("INS-01", "Guantes Nitrilo", "Caja x100", "EPP", 10, "Cajas", 5, "Estante A", "ACTIVO", null)
        )
        every { repositoryMock.obtenerHistorial() } returns emptyList()
        every { repositoryMock.insertarInsumo(any()) } just runs

        viewModel = InsumoViewModel(repositoryMock)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `registrarNuevoInsumo con datos validos guarda en repositorio y marca exito`() {
        val resultado = viewModel.registrarNuevoInsumo(
            id = "INS-02",
            nombre = "Mascarilla KN95",
            descripcion = "Filtro 5 capas",
            categoria = "EPP",
            cantidad = "50",
            unidad = "Cajas",
            minimo = "10",
            ubicacion = "Estante B",
            estado = "ACTIVO"
        )

        assertTrue(resultado)
        assertTrue(viewModel.registroState.value.guardadoExitoso)
        assertNull(viewModel.registroState.value.errorNombre)
        verify(exactly = 1) { repositoryMock.insertarInsumo(any()) }
    }

    @Test
    fun `registrarNuevoInsumo con nombre vacio o codigo duplicado falla y reporta error en StateFlow`() {
        val resultado = viewModel.registrarNuevoInsumo(
            id = "INS-01", // Duplicado
            nombre = "",    // Vacío
            descripcion = "",
            categoria = "EPP",
            cantidad = "-5", // Inválido
            unidad = "Unidades",
            minimo = "2",
            ubicacion = "Bodega",
            estado = "ACTIVO"
        )

        assertFalse(resultado)
        assertNotNull(viewModel.registroState.value.errorCodigo)
        assertNotNull(viewModel.registroState.value.errorNombre)
        assertNotNull(viewModel.registroState.value.errorCantidad)
        verify(exactly = 0) { repositoryMock.insertarInsumo(any()) }
    }

    @Test
    fun `registrarMovimiento rechaza salida cuando supera el stock disponible`() {

        val resultado = viewModel.registrarMovimiento(
            insumoId = "INS-01",
            tipo = "SALIDA",
            cantidad = 25,
            motivo = "Consumo urgencia",
            perfilResponsable = "Enfermería"
        )

        assertFalse(resultado)
        verify(exactly = 0) { repositoryMock.registrarMovimiento(any()) }
    }
}
