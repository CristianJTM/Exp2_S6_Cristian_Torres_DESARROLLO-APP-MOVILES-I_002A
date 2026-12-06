package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.servicio.DatosDemo
import com.duoc.pizzeriaapp.servicio.Pizzeria

// Lista de productos para la pantalla de solo lectura.
class ProductosViewModel : ViewModel() {

    private val pizzeria: Pizzeria = DatosDemo.instancia

    private val _productos = MutableLiveData<List<Producto>>(emptyList())
    val productos: LiveData<List<Producto>> = _productos

    init {
        actualizar()
    }

    // Relee el catalogo al entrar a la pantalla.
    fun actualizar() {
        _productos.value = pizzeria.productos
    }
}
