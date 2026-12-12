package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Producto
import kotlinx.coroutines.flow.StateFlow

// Contrato de solo lectura del catálogo de productos como estado observable.
interface ProductoRepositorio {

    val productos: StateFlow<List<Producto>>
}
