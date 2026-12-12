package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.duoc.pizzeriaapp.modelo.Bebida
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PedidosViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun cliente(nombre: String = "Ana"): Cliente =
        Cliente(nombre, "+56 9 5555 1111", "ana@demo.com", "Centro")

    private fun pedido(id: Int, estado: EstadoPedido = EstadoPedido.EN_PREPARACION): Pedido =
        Pedido(
            id = id,
            cliente = Cliente("Cliente$id", "+56 9 5555 1111", "c$id@demo.com", "Centro"),
            itemsIniciales = listOf(ItemPedido(Bebida("Cola", 1000.0), 1)),
            estado = estado
        )

    @Test
    fun `agrupa activos y enviados`() {
        val repositorio = PedidoRepositorioFake(
            listOf(
                pedido(1),
                pedido(2, EstadoPedido.ENVIADO),
                pedido(3, EstadoPedido.LISTO)
            )
        )
        val viewModel = PedidosViewModel(repositorio)

        assertEquals(listOf(1, 3), viewModel.pedidosActivos.value?.map { it.id })
        assertEquals(listOf(2), viewModel.pedidosEnviados.value?.map { it.id })
    }

    @Test
    fun `marcar enviado mueve el pedido al historial`() {
        val pedido = pedido(1)
        val viewModel = PedidosViewModel(PedidoRepositorioFake(listOf(pedido)))

        viewModel.marcarEnviado(pedido)

        assertTrue(viewModel.pedidosActivos.value.isNullOrEmpty())
        assertEquals(1, viewModel.pedidosEnviados.value?.size)
        assertEquals(EstadoPedido.ENVIADO, viewModel.pedidosEnviados.value?.first()?.estado)
        assertEquals("Pedido #1 marcado como enviado.", viewModel.mensaje.value)
    }

    @Test
    fun `marcar enviado rechaza transicion invalida`() {
        val pedido = pedido(1, EstadoPedido.ENVIADO)
        val viewModel = PedidosViewModel(PedidoRepositorioFake(listOf(pedido)))

        viewModel.marcarEnviado(pedido)

        assertEquals("No se puede marcar como enviado el pedido #1.", viewModel.mensaje.value)
        assertEquals(1, viewModel.pedidosEnviados.value?.size)
    }

    @Test
    fun `los pedidos registrados se publican sin refresco manual`() {
        val repositorio = PedidoRepositorioFake()
        val viewModel = PedidosViewModel(repositorio)

        repositorio.registrar(
            cliente(),
            listOf(ItemPedido(Bebida("Cola", 1000.0), 1)),
            null
        )

        assertEquals(1, viewModel.pedidosActivos.value?.size)
        assertTrue(viewModel.pedidosEnviados.value.isNullOrEmpty())
    }

    @Test
    fun `puede marcar enviado solo desde preparacion o en camino`() {
        val viewModel = PedidosViewModel(PedidoRepositorioFake())

        assertTrue(viewModel.puedeMarcarEnviado(pedido(1, EstadoPedido.EN_PREPARACION)))
        assertTrue(viewModel.puedeMarcarEnviado(pedido(2, EstadoPedido.EN_CAMINO)))
        assertFalse(viewModel.puedeMarcarEnviado(pedido(3, EstadoPedido.LISTO)))
        assertFalse(viewModel.puedeMarcarEnviado(pedido(4, EstadoPedido.ENVIADO)))
    }

    @Test
    fun `alEntrar limpia el mensaje anterior`() {
        val pedido = pedido(1)
        val viewModel = PedidosViewModel(PedidoRepositorioFake(listOf(pedido)))
        viewModel.marcarEnviado(pedido)

        viewModel.alEntrar()

        assertNull(viewModel.mensaje.value)
    }
}
