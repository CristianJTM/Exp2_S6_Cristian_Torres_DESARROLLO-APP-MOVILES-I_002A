package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Implementación de solo lectura sobre el catálogo de la fuente única.
// El catálogo es estático: el flujo publica la lista una vez.
class PizzeriaProductoRepositorio(
    private val pizzeria: Pizzeria = DatosDemo.instancia
) : ProductoRepositorio {

    private val _productos = MutableStateFlow(pizzeria.productos.toList())
    override val productos: StateFlow<List<Producto>> = _productos.asStateFlow()
}
