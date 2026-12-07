package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria

// Implementación real sobre la instancia única de DatosDemo.
// La Pizzeria es inyectable para poder probar con datos aislados.
class PizzeriaClienteRepositorio(
    private val pizzeria: Pizzeria = DatosDemo.instancia
) : ClienteRepositorio {

    override fun listar(): List<Cliente> = pizzeria.listarClientes()

    override fun registrar(cliente: Cliente): Cliente = pizzeria.registrarCliente(cliente)
}
