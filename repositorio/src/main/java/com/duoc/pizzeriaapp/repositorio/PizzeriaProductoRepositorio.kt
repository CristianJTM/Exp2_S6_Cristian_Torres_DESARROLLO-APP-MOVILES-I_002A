package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria

// Implementación de solo lectura sobre el catálogo de la fuente única.
class PizzeriaProductoRepositorio(
    private val pizzeria: Pizzeria = DatosDemo.instancia
) : ProductoRepositorio {

    override fun listar(): List<Producto> = pizzeria.productos.toList()
}
