package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.duoc.pizzeriaapp.modelo.Cliente
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ClientesViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `publica y refresca la lista de clientes desde el flujo`() {
        val cliente = Cliente("Ana", "+56 9 5555 1111", "ana@demo.com", "Centro")
        val repositorio = ClienteRepositorioFake(listOf(cliente))
        val viewModel = ClientesViewModel(repositorio)
        assertEquals(1, viewModel.clientes.value?.size)

        repositorio.registrar(
            Cliente("Bruno", "+56 9 5555 2222", "bruno@demo.com", "Norte")
        )

        assertEquals(2, viewModel.clientes.value?.size)
        assertEquals("Bruno", viewModel.clientes.value?.last()?.nombre)
    }
}
