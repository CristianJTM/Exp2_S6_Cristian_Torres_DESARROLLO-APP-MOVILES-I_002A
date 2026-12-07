package com.duoc.pizzeriaapp.ui.viewmodel

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.EstadoPedido
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.repositorio.ClienteRepositorio
import com.duoc.pizzeriaapp.repositorio.PedidoRepositorio
import com.duoc.pizzeriaapp.repositorio.ProductoRepositorio

// Fakes en memoria para probar los ViewModels sin la fuente real de :datos.
class ClienteRepositorioFake(
    iniciales: List<Cliente> = emptyList()
) : ClienteRepositorio {

    private val clientes: MutableList<Cliente> = iniciales.toMutableList()

    override fun listar(): List<Cliente> = clientes.toList()

    override fun registrar(cliente: Cliente): Cliente {
        val existente = clientes.find { it == cliente }
        if (existente != null) {
            return existente
        }
        clientes.add(cliente)
        return cliente
    }
}

class ProductoRepositorioFake(
    private val productos: List<Producto> = emptyList()
) : ProductoRepositorio {

    override fun listar(): List<Producto> = productos
}

class PedidoRepositorioFake(
    iniciales: List<Pedido> = emptyList()
) : PedidoRepositorio {

    private val pedidos: MutableList<Pedido> = iniciales.toMutableList()
    private var siguienteId: Int = (iniciales.maxOfOrNull { it.id } ?: 0) + 1

    // Permite simular el caso de inventario insuficiente.
    var inventarioInsuficiente: Boolean = false

    override fun listar(): List<Pedido> = pedidos.toList()

    override fun registrar(cliente: Cliente, items: List<ItemPedido>, notas: String?): Pedido? {
        if (inventarioInsuficiente || items.isEmpty()) {
            return null
        }
        val pedido = Pedido(
            id = siguienteId++,
            cliente = cliente,
            itemsIniciales = items,
            notas = notas
        )
        pedidos.add(pedido)
        return pedido
    }

    override fun marcarEnviado(pedido: Pedido): Boolean =
        pedido.cambiarEstado(EstadoPedido.ENVIADO)
}
