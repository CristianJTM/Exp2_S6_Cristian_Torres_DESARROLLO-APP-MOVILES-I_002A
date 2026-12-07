package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Cliente

// Contrato de acceso a clientes que consumen los ViewModels.
interface ClienteRepositorio {

    fun listar(): List<Cliente>

    // Devuelve el cliente registrado o el existente si ya estaba en la fuente.
    fun registrar(cliente: Cliente): Cliente
}
