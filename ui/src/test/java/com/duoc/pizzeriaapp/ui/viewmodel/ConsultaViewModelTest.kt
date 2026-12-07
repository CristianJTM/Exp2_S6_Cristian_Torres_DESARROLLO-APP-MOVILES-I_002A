package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.duoc.pizzeriaapp.modelo.Bebida
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ConsultaViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun `publica el catalogo del repositorio`() {
        val productos = listOf(Bebida("Cola", 1990.0), Bebida("Agua", 990.0))
        val viewModel = ConsultaViewModel(ProductoRepositorioFake(productos))

        assertEquals(productos, viewModel.productos.value)
    }

    @Test
    fun `actualizar relee el catalogo`() {
        val productos = listOf(Bebida("Cola", 1990.0))
        val repositorio = ProductoRepositorioFake(productos)
        val viewModel = ConsultaViewModel(repositorio)

        viewModel.actualizar()

        assertEquals(1, viewModel.productos.value?.size)
    }
}
