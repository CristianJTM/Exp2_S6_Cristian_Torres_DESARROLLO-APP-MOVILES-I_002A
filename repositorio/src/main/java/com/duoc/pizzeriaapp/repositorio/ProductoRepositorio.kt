package com.duoc.pizzeriaapp.repositorio

import com.duoc.pizzeriaapp.modelo.Producto

// Contrato de solo lectura del catálogo de productos.
interface ProductoRepositorio {

    fun listar(): List<Producto>
}
