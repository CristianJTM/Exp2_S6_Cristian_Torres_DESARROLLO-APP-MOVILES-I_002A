package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria

// Implementación real sobre la instancia única de DatosDemo.
class PizzeriaPedidoRepositorio(
    private val pizzeria: Pizzeria = DatosDemo.instancia
) : PedidoRepositorio {

    override fun listar(): List<Pedido> = pizzeria.listarPedidos()

    override fun registrar(cliente: Cliente, items: List<ItemPedido>, notas: String?): Pedido? =
        pizzeria.registrarPedido(cliente, items, notas)

    override fun marcarEnviado(pedido: Pedido): Boolean = pizzeria.marcarEnviado(pedido)
}
