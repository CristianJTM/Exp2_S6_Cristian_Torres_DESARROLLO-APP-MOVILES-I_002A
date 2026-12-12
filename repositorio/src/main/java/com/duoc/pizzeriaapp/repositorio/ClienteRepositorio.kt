package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Cliente
import kotlinx.coroutines.flow.StateFlow

// Contrato de acceso a clientes. Publica la lista como estado observable
// para que los ViewModels se actualicen sin llamadas explícitas.
interface ClienteRepositorio {

    val clientes: StateFlow<List<Cliente>>

    // Devuelve el cliente registrado o el existente si ya estaba en la fuente.
    fun registrar(cliente: Cliente): Cliente
}
