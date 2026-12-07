package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.ItemPedido
import com.duoc.pizzeriaapp.modelo.Pedido

// Contrato de acceso a pedidos que consumen los ViewModels.
interface PedidoRepositorio {

    fun listar(): List<Pedido>

    // Devuelve null cuando el pedido no se pudo registrar (inventario insuficiente).
    fun registrar(cliente: Cliente, items: List<ItemPedido>, notas: String?): Pedido?

    // Devuelve false cuando la transición de estado no es válida.
    fun marcarEnviado(pedido: Pedido): Boolean
}
