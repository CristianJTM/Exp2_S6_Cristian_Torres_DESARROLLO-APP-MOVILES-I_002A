package com.duoc.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.repositorio.ProductoRepositorio
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

// Lista de productos para la pantalla de solo lectura.
// Se mantiene sincronizada con el flujo del repositorio.
class ConsultaViewModel(
    productoRepositorio: ProductoRepositorio
) : ViewModel() {

    private val _productos = MutableLiveData(productoRepositorio.productos.value)
    val productos: LiveData<List<Producto>> = _productos

    init {
        viewModelScope.launch {
            productoRepositorio.productos.collect { _productos.value = it }
        }
    }
}
