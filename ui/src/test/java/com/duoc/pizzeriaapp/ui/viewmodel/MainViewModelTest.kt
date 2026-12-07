package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.duoc.pizzeriaapp.modelo.Bebida
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun cliente(nombre: String): Cliente =
        Cliente(nombre, "+56 9 5555 1111", "$nombre@demo.com", "Centro")

    private fun pedido(id: Int): Pedido = Pedido(
        id = id,
        cliente = cliente("Cliente$id"),
        itemsIniciales = listOf(ItemPedido(Bebida("Cola", 1000.0), 1))
    )

    @Test
    fun `publica totales y ultimo cliente al iniciar`() {
        val clientes = ClienteRepositorioFake(listOf(cliente("Ana"), cliente("Bruno")))
        val pedidos = PedidoRepositorioFake(listOf(pedido(1), pedido(2), pedido(3)))

        val viewModel = MainViewModel(clientes, pedidos)

        assertEquals(2, viewModel.totalClientes.value)
        assertEquals(3, viewModel.totalPedidos.value)
        assertEquals("Bruno", viewModel.nombreUltimoCliente.value)
    }

    @Test
    fun `actualizar refleja clientes y pedidos nuevos`() {
        val clientes = ClienteRepositorioFake(listOf(cliente("Ana")))
        val pedidos = PedidoRepositorioFake()
        val viewModel = MainViewModel(clientes, pedidos)

        clientes.registrar(cliente("Bruno"))
        pedidos.registrar(cliente("Ana"), listOf(ItemPedido(Bebida("Cola", 1000.0), 1)), null)
        viewModel.actualizar()

        assertEquals(2, viewModel.totalClientes.value)
        assertEquals(1, viewModel.totalPedidos.value)
        assertEquals("Bruno", viewModel.nombreUltimoCliente.value)
    }

    @Test
    fun `sin clientes publica el texto por defecto`() {
        val viewModel = MainViewModel(ClienteRepositorioFake(), PedidoRepositorioFake())

        assertEquals(0, viewModel.totalClientes.value)
        assertEquals(0, viewModel.totalPedidos.value)
        assertEquals("Sin clientes", viewModel.nombreUltimoCliente.value)
    }
}
