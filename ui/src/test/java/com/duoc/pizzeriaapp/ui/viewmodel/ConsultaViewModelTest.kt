package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.duoc.pizzeriaapp.modelo.Bebida
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ConsultaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `publica el catalogo del repositorio`() {
        val productos = listOf(Bebida("Cola", 1990.0), Bebida("Agua", 990.0))
        val viewModel = ConsultaViewModel(ProductoRepositorioFake(productos))

        assertEquals(productos, viewModel.productos.value)
    }

    @Test
    fun `refleja las nuevas emisiones del repositorio`() {
        val repositorio = ProductoRepositorioFake(listOf(Bebida("Cola", 1990.0)))
        val viewModel = ConsultaViewModel(repositorio)

        repositorio.publicar(listOf(Bebida("Agua", 990.0)))

        assertEquals(1, viewModel.productos.value?.size)
        assertEquals("Agua", viewModel.productos.value?.first()?.nombre)
    }
}
